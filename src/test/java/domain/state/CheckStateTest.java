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

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongSupplier;

import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.*;

class CheckStateTest {
    @ParameterizedTest
    @CsvSource({"SAFE, IN_PROGRESS", "MISSING, IN_PROGRESS", "WHITE, IN_PROGRESS",
        "BLACK, IN_PROGRESS", "WHITE, CHECKMATE", "BLACK, STALEMATE", "WHITE, TIMEOUT",
        "BLACK, COMPLETE", "WHITE, INSUFFICIENT_MATERIAL", "BLACK, FIFTY_MOVE_DRAW",
        "WHITE, SEVENTY_FIVE_MOVE_DRAW"})
    void getCheckedKingLocation_LiveAndTerminal_ReturnsOnlyActiveKing(String scenario, Status status) {
        boolean checked = scenario.equals("WHITE") || scenario.equals("BLACK");
        boolean whiteChecked = scenario.equals("WHITE");
        Board board = new Board(true);
        LongSupplier time = EasyMock.strictMock(LongSupplier.class);
        // Setup moves run with the clock paused; only start and an intentional terminal pause read.
        EasyMock.expect(time.getAsLong()).andReturn(123L).times(status == Status.IN_PROGRESS ? 1 : 2);
        EasyMock.replay(time);
        GameClock clock = new GameClock(1, time);
        GameState state = new GameState("White", "Black", clock);
        if (checked) {
            CheckFixtures.play(board, state, CheckFixtures.checkingMoves(whiteChecked));
        } else if (scenario.equals("MISSING")) {
            board.setPiece(square("e1"), null);
        }
        clock.start();
        if (status != Status.IN_PROGRESS) {
            state.setStatus(status);
        }
        Optional<Location> expected = checked && status == Status.IN_PROGRESS
                ? Optional.of(square(whiteChecked ? "e1" : "e8")) : Optional.empty();
        assertPureQuery(board, state, expected);
        EasyMock.verify(time);
        if (checked && status == Status.IN_PROGRESS) {
            // A rejected move samples only at entry; the legal response samples twice.
            EasyMock.reset(time);
            EasyMock.expect(time.getAsLong()).andReturn(123L).times(3);
            EasyMock.replay(time);
            String rejected = whiteChecked ? "a2a3" : "a7a6";
            assertEquals(MoveResult.Status.ILLEGAL_MOVE, state.makeMove(board,
                    square(rejected.substring(0, 2)), square(rejected.substring(2))).getStatus());
            assertPureQuery(board, state, expected);
            CheckFixtures.play(board, state, CheckFixtures.response(whiteChecked));
            assertPureQuery(board, state, Optional.empty());
            assertEquals(Status.IN_PROGRESS, state.getStatus());
            EasyMock.verify(time);
        }
    }

    private static void assertPureQuery(Board board, GameState state, Optional<Location> expected) {
        Piece[][] snapshot = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        Map<PieceType, Integer> white = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> black = state.getPiecesCapturedByBlackPlayer();
        Status status = state.getStatus();
        Optional<PieceColor> winner = state.getWinner();
        String player = state.getActivePlayerName();
        int halfmove = state.getHalfmoveClock();
        int fullmove = state.getFullmoveNumber();
        Optional<Location> ep = state.getEnPassantTarget();
        assertEquals(expected, state.getCheckedKingLocation(board));
        assertEquals(expected, state.getCheckedKingLocation(board));
        assertTrue(Arrays.deepEquals(snapshot, board.getSnapshot()));
        assertEquals(history, state.getMoveHistory());
        assertEquals(white, state.getPiecesCapturedByWhitePlayer());
        assertEquals(black, state.getPiecesCapturedByBlackPlayer());
        assertEquals(status, state.getStatus());
        assertEquals(winner, state.getWinner());
        assertEquals(player, state.getActivePlayerName());
        assertEquals(halfmove, state.getHalfmoveClock());
        assertEquals(fullmove, state.getFullmoveNumber());
        assertEquals(ep, state.getEnPassantTarget());
    }
}
