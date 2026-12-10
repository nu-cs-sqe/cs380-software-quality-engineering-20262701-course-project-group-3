package domain.state;

import domain.Board;
import domain.GameClock;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.easymock.EasyMock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongSupplier;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.*;

class ResignationClockTest {
    private static final long START = 123L;
    private static final long SECOND = 1_000_000_000L;

    @ParameterizedTest
    @CsvSource({"WHITE, WHITE", "WHITE, BLACK", "BLACK, WHITE", "BLACK, BLACK"})
    void resign_PositiveDeadline_FreezesWithoutResampling(PieceColor active, PieceColor resigner) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        expectSetupAndDeadline(source, active, 1);
        EasyMock.replay(source);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        playSetup(board, state, clock, active);

        MoveResult result = resignWithoutChangingPosition(state, board, resigner);
        assertEquals(MoveResult.Status.RESIGNED, result.getStatus());
        assertEquals(Status.RESIGNATION, state.getStatus());
        assertEquals(Optional.of(opposite(resigner)), state.getWinner());
        assertEquals(Optional.of(resigner), state.getResignedColor());
        assertTerminal(state, board, resigner, Status.RESIGNATION);
        long otherSeconds = active == WHITE ? 57L : 58L;
        assertBalances(clock, active, 1L, otherSeconds);
        // No further sample is allowed during resignation or terminal queries.
        EasyMock.verify(source);

        // Test-only restart establishes ownership and the exact final nanosecond.
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(START + 90 * SECOND).times(2);
        EasyMock.expect(source.getAsLong()).andReturn(START + 90 * SECOND + 1);
        EasyMock.replay(source);
        clock.start();
        assertBalances(clock, active, 1L, otherSeconds);
        assertBalances(clock, active, 0L, otherSeconds);
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, WHITE, 0", "WHITE, BLACK, -1", "BLACK, BLACK, 0", "BLACK, WHITE, -1",
        "WHITE, WHITE, -1", "WHITE, BLACK, 0", "BLACK, BLACK, -1", "BLACK, WHITE, 0",
        "WHITE, WHITE, -2", "WHITE, BLACK, -2", "BLACK, WHITE, -2", "BLACK, BLACK, -2"})
    void resign_DeadlineBoundary_EnforcesTimeoutPrecedence(PieceColor active, PieceColor resigner,
                                                           int remaining) {
        boolean untimed = remaining == -2;
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        if (!untimed) {
            expectSetupAndDeadline(source, active, remaining);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(untimed ? 0 : 1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        playSetup(board, state, clock, active);

        MoveResult result = resignWithoutChangingPosition(state, board, resigner);
        if (untimed) {
            assertEquals(MoveResult.Status.RESIGNED, result.getStatus());
            assertEquals(Optional.of(resigner), state.getResignedColor());
            assertEquals(Optional.of(opposite(resigner)), state.getWinner());
            assertTerminal(state, board, resigner, Status.RESIGNATION);
            assertBalances(clock, active, -1L, -1L);
        } else {
            assertEquals(MoveResult.Status.TIMED_OUT, result.getStatus());
            assertTrue(state.getResignedColor().isEmpty());
            assertEquals(Optional.of(opposite(active)), state.getWinner());
            assertTerminal(state, board, resigner, Status.TIMEOUT);
            assertBalances(clock, active, 0L, active == WHITE ? 57L : 58L);
        }
        EasyMock.verify(source);
    }

    private static void expectSetupAndDeadline(LongSupplier source, PieceColor active, int remaining) {
        EasyMock.expect(source.getAsLong()).andReturn(START);
        EasyMock.expect(source.getAsLong()).andReturn(START + 2 * SECOND).times(2);
        if (active == WHITE) {
            EasyMock.expect(source.getAsLong()).andReturn(START + 5 * SECOND).times(2);
        }
        long deadline = START + (active == WHITE ? 63 : 62) * SECOND;
        EasyMock.expect(source.getAsLong()).andReturn(deadline - remaining);
    }

    private static void playSetup(Board board, GameState state, GameClock clock, PieceColor active) {
        clock.start();
        assertEquals(MoveResult.Status.SUCCESS,
                state.makeMove(board, new Location(6, 4), new Location(4, 4)).getStatus());
        if (active == WHITE) {
            assertEquals(MoveResult.Status.SUCCESS,
                    state.makeMove(board, new Location(1, 4), new Location(3, 4)).getStatus());
        }
        assertEquals(active, state.getActiveColor());
    }

    private static MoveResult resignWithoutChangingPosition(GameState state, Board board,
                                                             PieceColor resigner) {
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        Map<PieceType, Integer> white = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> black = state.getPiecesCapturedByBlackPlayer();
        int halfmove = state.getHalfmoveClock();
        int fullmove = state.getFullmoveNumber();
        Optional<Location> target = state.getEnPassantTarget();
        PieceColor active = state.getActiveColor();
        MoveResult result = state.resign(board, resigner);
        Piece[][] after = board.getSnapshot();
        for (int row = 0; row < before.length; row++) {
            assertArrayEquals(before[row], after[row]);
        }
        assertEquals(history, state.getMoveHistory());
        assertEquals(white, state.getPiecesCapturedByWhitePlayer());
        assertEquals(black, state.getPiecesCapturedByBlackPlayer());
        assertEquals(halfmove, state.getHalfmoveClock());
        assertEquals(fullmove, state.getFullmoveNumber());
        assertEquals(target, state.getEnPassantTarget());
        assertEquals(active, state.getActiveColor());
        assertTrue(state.hasCastlingRight(WHITE, true));
        assertTrue(state.hasCastlingRight(WHITE, false));
        assertTrue(state.hasCastlingRight(BLACK, true));
        assertTrue(state.hasCastlingRight(BLACK, false));
        assertTrue(result.getMove().isEmpty());
        return result;
    }

    private static void assertTerminal(GameState state, Board board, PieceColor resigner,
                                       Status expected) {
        Optional<PieceColor> winner = state.getWinner();
        Optional<PieceColor> resigned = state.getResignedColor();
        assertTrue(state.isGameOver());
        assertFalse(state.checkTimeout(board));
        assertEquals(MoveResult.Status.ALREADY_OVER, state.resign(board, resigner).getStatus());
        assertEquals(MoveResult.Status.ALREADY_OVER,
                state.resign(board, opposite(resigner)).getStatus());
        assertEquals(MoveResult.Status.GAME_OVER,
                state.makeMove(board, new Location(6, 0), new Location(5, 0)).getStatus());
        assertEquals(expected, state.getStatus());
        assertEquals(winner, state.getWinner());
        assertEquals(resigned, state.getResignedColor());
    }

    private static void assertBalances(GameClock clock, PieceColor active, long activeSeconds,
                                       long otherSeconds) {
        assertEquals(activeSeconds, clock.getRemainingSeconds(active));
        assertEquals(otherSeconds, clock.getRemainingSeconds(opposite(active)));
    }

    private static PieceColor opposite(PieceColor color) {
        return color == WHITE ? BLACK : WHITE;
    }
}
