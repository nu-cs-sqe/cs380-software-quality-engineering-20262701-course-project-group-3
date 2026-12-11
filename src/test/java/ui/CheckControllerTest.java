package ui;

import domain.Board;
import domain.Location;
import domain.piece.Piece;
import domain.state.CheckFixtures;
import domain.state.GameState;
import domain.state.Move;
import domain.state.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.*;

class CheckControllerTest {
    @ParameterizedTest
    @CsvSource({"true", "false"})
    void getCheckedKingLocation_DelegatesCurrentState_WithoutSideEffects(boolean whiteChecked) {
        Board board = new Board(true);
        GameState state = new GameState("White", "Black");
        BoardController controller = new BoardController(board, state);
        assertEquals(Optional.empty(), controller.getCheckedKingLocation());
        play(controller, state, CheckFixtures.checkingMoves(whiteChecked));
        Location king = square(whiteChecked ? "e1" : "e8");
        controller.handleSquareClick(king);
        Piece[][] snapshot = controller.getBoardSnapshot();
        List<Location> destinations = List.copyOf(controller.getLegalDestinations());
        List<Move> history = state.getMoveHistory();
        assertEquals(Optional.of(king), controller.getCheckedKingLocation());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(destinations.isEmpty());
        assertEquals(destinations, controller.getLegalDestinations());
        assertTrue(Arrays.deepEquals(snapshot, controller.getBoardSnapshot()));
        assertEquals(history, state.getMoveHistory());
        controller.handleSquareClick(square(whiteChecked ? "a2" : "a7"));
        controller.handleSquareClick(square(whiteChecked ? "a3" : "a6"));
        assertEquals(history, state.getMoveHistory());
        assertEquals(Optional.of(king), controller.getCheckedKingLocation());
        play(controller, state, CheckFixtures.response(whiteChecked));
        assertEquals(Optional.empty(), controller.getCheckedKingLocation());
        assertEquals(Status.IN_PROGRESS, state.getStatus());
    }

    static void play(BoardController controller, GameState state, String moves) {
        for (String move : moves.split(" ")) {
            int before = state.getMoveHistory().size();
            controller.handleSquareClick(square(move.substring(0, 2)));
            Location to = square(move.substring(2));
            assertTrue(controller.getLegalDestinations().contains(to), move);
            controller.handleSquareClick(to);
            assertEquals(before + 1, state.getMoveHistory().size(), move);
        }
    }
}
