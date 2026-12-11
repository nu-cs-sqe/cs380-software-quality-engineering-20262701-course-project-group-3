package ui;

import domain.Board;
import domain.Location;
import domain.state.GameState;
import domain.state.Status;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.Test;

import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.*;

class ControllerQualityTest {
    @Test
    void handleSquareClick_StaleSource_DoesNotApplyMove() {
        Board board = new Board(true);
        GameState state = new GameState("Alice", "Bob");
        BoardController controller = new BoardController(board, state);
        Location source = new Location(6, 0);
        Location destination = new Location(4, 0);
        controller.handleSquareClick(source);
        assertTrue(controller.getLegalDestinations().contains(destination));
        board.setPiece(source, null);

        controller.handleSquareClick(destination);

        assertTrue(board.getPiece(destination).isEmpty());
        assertTrue(state.getMoveHistory().isEmpty());
        assertEquals(WHITE, state.getActiveColor());
    }

    @Test
    void deactivate_RegisteredListener_ReleasesReferences() throws ReflectiveOperationException {
        GameState state = new GameState("Alice", "Bob");
        BoardController controller = new BoardController(new Board(true), state);
        GameStateListener listener = new GameStateListener() { };
        controller.addListener(listener);
        Field listenersField = BoardController.class.getDeclaredField("listeners");
        listenersField.setAccessible(true);
        assertEquals(List.of(listener), listenersField.get(controller));

        controller.deactivate();
        controller.handleSquareClick(new Location(6, 0));

        assertEquals(List.of(), listenersField.get(controller));
        assertTrue(controller.getSelectedLocation().isEmpty());
    }

    @Test
    void onGameStatusChanged_DefaultListener_AllowsResignation() {
        GameState state = new GameState("Alice", "Bob");
        BoardController controller = new BoardController(new Board(true), state);
        controller.addListener(new GameStateListener() { });

        controller.resign();

        assertEquals(Status.RESIGNATION, state.getStatus());
    }

    @Test
    void getLegalDestinations_SelectionChanges_ReturnsImmutableSnapshot() {
        GameState state = new GameState("Alice", "Bob");
        BoardController controller = new BoardController(new Board(true), state);
        Location source = new Location(6, 0);
        List<Location> initial = controller.getLegalDestinations();
        controller.handleSquareClick(source);
        List<Location> destinations = controller.getLegalDestinations();
        List<Location> expected = List.of(new Location(5, 0), new Location(4, 0));

        assertThrows(UnsupportedOperationException.class, destinations::clear);

        assertTrue(initial.isEmpty());
        assertEquals(expected, controller.getLegalDestinations());
        controller.handleSquareClick(source);
        assertTrue(controller.getLegalDestinations().isEmpty());
        assertEquals(expected, destinations);
    }
}
