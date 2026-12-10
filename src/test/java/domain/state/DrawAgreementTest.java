package domain.state;

import domain.Board;
import domain.GameClock;
import domain.Location;
import domain.piece.PieceColor;
import domain.piece.Piece;
import domain.piece.PieceType;
import org.easymock.EasyMock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.LongSupplier;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.*;

class DrawAgreementTest {
    private static final long START = 123L;
    private static final long SECOND = 1_000_000_000L;

    @ParameterizedTest
    @CsvSource({"WHITE, false", "WHITE, true", "BLACK, false", "BLACK, true"})
    void agreeDraw_LiveNonRunningClock_EndsWithoutSampling(PieceColor active, boolean timed) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        if (timed) {
            EasyMock.expect(source.getAsLong()).andReturn(START);
            EasyMock.expect(source.getAsLong()).andReturn(START + 2 * SECOND);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(timed ? 1 : 0, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        clock.start();
        clock.pause();
        CheckFixtures.play(board, state, "e2e4 d7d5 e4d5");
        if (active == WHITE) {
            CheckFixtures.play(board, state, "g8f6");
        }
        assertEquals(active, state.getActiveColor());
        List<Object> before = position(state, board);
        assertThrows(NullPointerException.class, () -> state.agreeDraw(null));
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertEquals(before, position(state, board));
        assertTrue(state.agreeDraw(board));
        assertEquals(Status.DRAW_AGREEMENT, state.getStatus());
        assertTrue(state.isGameOver());
        assertTrue(state.getWinner().isEmpty());
        assertTrue(state.getResignedColor().isEmpty());
        assertEquals(before, position(state, board));
        assertEquals(timed ? 58L : -1L, clock.getRemainingSeconds(WHITE));
        assertEquals(timed ? 60L : -1L, clock.getRemainingSeconds(BLACK));
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE", "BLACK"})
    void agreeDraw_PositiveDeadline_FreezesWithoutResampling(PieceColor active) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        expectDeadline(source, active, 1);
        EasyMock.replay(source);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        playTimedSetup(state, board, clock, active);
        List<Object> before = position(state, board);
        assertTrue(state.agreeDraw(board));
        assertEquals(Status.DRAW_AGREEMENT, state.getStatus());
        assertTrue(state.getWinner().isEmpty());
        assertEquals(before, position(state, board));
        long otherSeconds = active == WHITE ? 57L : 58L;
        assertEquals(1L, clock.getRemainingSeconds(active));
        assertEquals(otherSeconds, clock.getRemainingSeconds(opposite(active)));
        assertFalse(state.agreeDraw(board));
        EasyMock.verify(source);

        // Test-only restart proves exact remaining nanoseconds and unchanged ownership.
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(START + 90 * SECOND).times(2);
        EasyMock.expect(source.getAsLong()).andReturn(START + 90 * SECOND + 1);
        EasyMock.replay(source);
        clock.start();
        assertEquals(1L, clock.getRemainingSeconds(active));
        assertEquals(otherSeconds, clock.getRemainingSeconds(opposite(active)));
        assertEquals(0L, clock.getRemainingSeconds(active));
        assertEquals(otherSeconds, clock.getRemainingSeconds(opposite(active)));
        EasyMock.verify(source);
    }

    private static void expectDeadline(LongSupplier source, PieceColor active, int remaining) {
        EasyMock.expect(source.getAsLong()).andReturn(START);
        EasyMock.expect(source.getAsLong()).andReturn(START + 2 * SECOND).times(2);
        if (active == WHITE) {
            EasyMock.expect(source.getAsLong()).andReturn(START + 5 * SECOND).times(2);
        }
        long deadline = START + (active == WHITE ? 63 : 62) * SECOND;
        EasyMock.expect(source.getAsLong()).andReturn(deadline - remaining);
    }

    private static void playTimedSetup(GameState state, Board board, GameClock clock,
                                       PieceColor active) {
        clock.start();
        CheckFixtures.play(board, state, "e2e4");
        if (active == WHITE) {
            CheckFixtures.play(board, state, "e7e5");
        }
        assertEquals(active, state.getActiveColor());
    }

    private static PieceColor opposite(PieceColor color) {
        return color == WHITE ? BLACK : WHITE;
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 0, true, false", "WHITE, -1, true, false",
        "BLACK, 0, true, false", "BLACK, -1, true, false",
        "WHITE, 0, false, false", "WHITE, -1, false, false",
        "BLACK, 0, false, false", "BLACK, -1, false, false",
        "WHITE, 0, true, true", "BLACK, 0, false, true",
        "WHITE, -1, false, true", "BLACK, -1, true, true"})
    void agreeDraw_ExpiredDeadline_PreservesTimeoutPrecedence(PieceColor active, int remaining,
                                                              boolean canMate, boolean paused) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        expectDeadline(source, active, remaining);
        EasyMock.replay(source);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        playTimedSetup(state, board, clock, active);
        if (!canMate) {
            // Defensive material fixture: leave the nonflagging king only.
            removeNonKingMaterial(board, opposite(active));
        }
        if (paused) {
            clock.pause();
        }
        List<Object> before = position(state, board);
        assertFalse(state.agreeDraw(board));
        assertEquals(Status.TIMEOUT, state.getStatus());
        assertTrue(state.isGameOver());
        assertEquals(canMate ? Optional.of(opposite(active)) : Optional.empty(), state.getWinner());
        assertTrue(state.getResignedColor().isEmpty());
        assertEquals(before, position(state, board));
        assertEquals(0L, clock.getRemainingSeconds(active));
        assertEquals(active == WHITE ? 57L : 58L, clock.getRemainingSeconds(opposite(active)));
        assertFalse(state.agreeDraw(board));
        EasyMock.verify(source);
    }

    private static void removeNonKingMaterial(Board board, PieceColor color) {
        Piece[][] pieces = board.getSnapshot();
        for (int row = 0; row < pieces.length; row++) {
            for (int col = 0; col < pieces[row].length; col++) {
                Piece piece = pieces[row][col];
                if (piece != null && piece.getColor() == color && piece.getType() != PieceType.KING) {
                    board.setPiece(new Location(row, col), null);
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = "IN_PROGRESS", mode = EnumSource.Mode.EXCLUDE)
    void agreeDraw_TerminalActions_PreserveOriginalResult(Status terminal) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        boolean timed = terminal == Status.TIMEOUT;
        if (timed) {
            EasyMock.expect(source.getAsLong()).andReturn(START);
            EasyMock.expect(source.getAsLong()).andReturn(START + 60 * SECOND);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(timed ? 1 : 0, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        establishTerminal(state, board, clock, terminal);
        assertEquals(terminal, state.getStatus());
        assertTrue(state.isGameOver());
        Optional<PieceColor> winner = state.getWinner();
        Optional<PieceColor> resigned = state.getResignedColor();
        List<Object> before = position(state, board);
        long whiteSeconds = clock.getRemainingSeconds(WHITE);
        long blackSeconds = clock.getRemainingSeconds(BLACK);

        assertFalse(state.agreeDraw(board));
        assertFalse(state.checkTimeout(board));
        assertFalse(state.canClaimFiftyMoveDraw());
        assertFalse(state.claimFiftyMoveDraw(board));
        assertEquals(MoveResult.Status.ALREADY_OVER, state.resign(board, WHITE).getStatus());
        assertEquals(MoveResult.Status.GAME_OVER,
                state.makeMove(board, square("a2"), square("a3")).getStatus());
        state.evaluatePosition(board);
        assertTrue(state.getLegalDestinations(board, square("a2")).isEmpty());
        assertTrue(state.getCheckedKingLocation(board).isEmpty());
        assertEquals(terminal, state.getStatus());
        assertEquals(winner, state.getWinner());
        assertEquals(resigned, state.getResignedColor());
        assertEquals(before, position(state, board));
        assertEquals(whiteSeconds, clock.getRemainingSeconds(WHITE));
        assertEquals(blackSeconds, clock.getRemainingSeconds(BLACK));
        EasyMock.verify(source);
    }

    private static void establishTerminal(GameState state, Board board, GameClock clock,
                                          Status terminal) {
        switch (terminal) {
            case CHECKMATE:
                CheckFixtures.play(board, state, "f2f3 e7e5 g2g4 d8h4");
                assertEquals(Optional.of(BLACK), state.getWinner());
                break;
            case TIMEOUT:
                clock.start();
                assertTrue(state.checkTimeout(board));
                assertEquals(Optional.of(BLACK), state.getWinner());
                break;
            case RESIGNATION:
                assertEquals(MoveResult.Status.RESIGNED, state.resign(board, BLACK).getStatus());
                assertEquals(Optional.of(WHITE), state.getWinner());
                break;
            case FIFTY_MOVE_DRAW:
                MoveCountFixtures.advanceTo(board, state, 100);
                assertTrue(state.claimFiftyMoveDraw(board));
                break;
            case SEVENTY_FIVE_MOVE_DRAW:
                MoveCountFixtures.advanceTo(board, state, 150);
                break;
            case DRAW_AGREEMENT:
                CheckFixtures.play(board, state, "e2e4 d7d5 e4d5");
                assertTrue(state.agreeDraw(board));
                assertTrue(state.getWinner().isEmpty());
                break;
            default:
                // Defensive terminal-state fixtures: exercise the guard for every enum value.
                state.setStatus(terminal);
                break;
        }
    }

    private static List<Object> position(GameState state, Board board) {
        return List.of(Arrays.deepToString(board.getSnapshot()), state.getActiveColor(),
                state.getActivePlayerName(), state.getMoveHistory(),
                state.getPiecesCapturedByWhitePlayer(), state.getPiecesCapturedByBlackPlayer(),
                state.getHalfmoveClock(), state.getFullmoveNumber(), state.getEnPassantTarget(),
                state.hasCastlingRight(WHITE, true), state.hasCastlingRight(WHITE, false),
                state.hasCastlingRight(BLACK, true), state.hasCastlingRight(BLACK, false));
    }
}
