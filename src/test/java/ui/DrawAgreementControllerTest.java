package ui;

import domain.Board;
import domain.GameClock;
import domain.Location;
import domain.piece.PieceColor;
import domain.state.CheckFixtures;
import domain.state.GameState;
import domain.state.Status;
import org.easymock.EasyMock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.concurrent.atomic.AtomicLong;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.*;

class DrawAgreementControllerTest {
    private static final long START = 123L;
    private static final long SECOND = 1_000_000_000L;

    @ParameterizedTest
    @CsvSource({"WHITE, -2", "BLACK, -2", "WHITE, 1", "BLACK, 1",
        "WHITE, 0", "BLACK, 0", "WHITE, -1", "BLACK, -1"})
    void offerDraw_ConfirmedLiveOffer_PublishesOneTerminalStatus(PieceColor active, int remaining) {
        boolean timed = remaining != -2;
        boolean accepted = !timed || remaining > 0;
        Status expected = accepted ? Status.DRAW_AGREEMENT : Status.TIMEOUT;
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        if (timed) {
            EasyMock.expect(source.getAsLong()).andReturn(START).times(2);
            EasyMock.expect(source.getAsLong()).andReturn(START + 60 * SECOND - remaining);
        }
        EasyMock.replay(source);
        Board board = new Board(true);
        GameClock clock = new GameClock(timed ? 1 : 0, source);
        GameState state = new GameState("Alice", "Bob", clock);
        if (active == BLACK) {
            CheckFixtures.play(board, state, "e2e4");
        }
        clock.start();
        BoardController controller = new BoardController(board, state, Optional::empty);
        Location selected = square(active == WHITE ? "a2" : "a7");
        controller.handleSquareClick(selected);
        assertEquals(Optional.of(selected), controller.getSelectedLocation());
        assertFalse(controller.getLegalDestinations().isEmpty());
        List<?> history = state.getMoveHistory();

        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        listener.onTurnChanged(active == WHITE ? "Alice" : "Bob");
        listener.onGameStatusChanged(Status.IN_PROGRESS);
        listener.onGameStatusChanged(expected);
        EasyMock.replay(listener);
        controller.addListener(listener);
        assertEquals(accepted, controller.offerDraw(offerer -> {
            assertEquals(active, offerer);
            assertEquals(Status.IN_PROGRESS, state.getStatus());
            return true;
        }));
        assertEquals(expected, state.getStatus());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        assertEquals(history, state.getMoveHistory());
        assertEquals(accepted ? Optional.empty() : Optional.of(active == WHITE ? BLACK : WHITE),
                controller.getWinner());
        assertFalse(controller.offerDraw(offerer -> {
            fail("Terminal game must not open a second confirmation");
            return true;
        }));
        assertFalse(controller.checkTimeout());
        assertEquals(timed ? (accepted ? 1L : 0L) : -1L, clock.getRemainingSeconds(active));
        EasyMock.verify(listener, source);
    }

    @ParameterizedTest
    @CsvSource({"DECLINE", "NESTED", "MOVE", "TWO_MOVES", "TIMEOUT_ACCEPT",
        "TIMEOUT_DECLINE", "TERMINAL", "THROW"})
    void offerDraw_RejectedOrStaleOffer_PreservesCurrentResult(String scenario) {
        AtomicLong time = new AtomicLong(START);
        Board board = new Board(true);
        GameClock clock = new GameClock(1, time::get);
        GameState state = new GameState("Alice", "Bob", clock);
        clock.start();
        BoardController controller = new BoardController(board, state, Optional::empty);
        Location selected = square("e2");
        controller.handleSquareClick(selected);
        List<Location> destinations = List.copyOf(controller.getLegalDestinations());
        List<Status> statuses = new ArrayList<>();
        controller.addListener(new GameStateListener() {
            @Override
            public void onGameStatusChanged(Status status) {
                statuses.add(status);
            }
        });
        if (scenario.equals("TERMINAL")) {
            controller.resign();
        }
        if (scenario.equals("THROW")) {
            assertThrows(IllegalStateException.class, () -> controller.offerDraw(color -> {
                throw new IllegalStateException("Dialog failed");
            }));
        } else {
            assertFalse(controller.offerDraw(color -> {
                assertEquals(WHITE, color);
                switch (scenario) {
                    case "DECLINE":
                        time.addAndGet(SECOND);
                        return false;
                    case "NESTED":
                        assertFalse(controller.offerDraw(nested -> {
                            fail("Recursive offer must not open a dialog");
                            return true;
                        }));
                        return false;
                    case "MOVE":
                    case "TWO_MOVES":
                        controller.handleSquareClick(square("e4"));
                        if (scenario.equals("TWO_MOVES")) {
                            controller.handleSquareClick(square("e7"));
                            controller.handleSquareClick(square("e5"));
                        }
                        return true;
                    case "TIMEOUT_ACCEPT":
                    case "TIMEOUT_DECLINE":
                        time.addAndGet(60 * SECOND);
                        assertTrue(controller.checkTimeout());
                        return scenario.equals("TIMEOUT_ACCEPT");
                    default:
                        fail("Terminal offer must not open a dialog");
                        return true;
                }
            }));
        }
        if (scenario.startsWith("TIMEOUT") || scenario.equals("TERMINAL")) {
            Status expected = scenario.equals("TERMINAL") ? Status.RESIGNATION : Status.TIMEOUT;
            assertEquals(List.of(Status.IN_PROGRESS, expected), statuses);
            assertEquals(expected, state.getStatus());
            assertEquals(Optional.of(BLACK), state.getWinner());
            assertTrue(controller.getSelectedLocation().isEmpty());
            assertFalse(controller.offerDraw(color -> {
                fail("Terminal retry must not open a dialog");
                return true;
            }));
            assertEquals(2, statuses.size());
        } else {
            assertEquals(List.of(Status.IN_PROGRESS), statuses);
            assertEquals(Status.IN_PROGRESS, state.getStatus());
            if (scenario.equals("MOVE") || scenario.equals("TWO_MOVES")) {
                assertEquals(scenario.equals("MOVE") ? 1 : 2, state.getMoveHistory().size());
                assertEquals(scenario.equals("MOVE") ? BLACK : WHITE, state.getActiveColor());
            } else {
                assertEquals(Optional.of(selected), controller.getSelectedLocation());
                assertEquals(destinations, controller.getLegalDestinations());
                assertTrue(state.getMoveHistory().isEmpty());
            }
            long before = clock.getRemainingSeconds(state.getActiveColor());
            time.addAndGet(SECOND);
            assertEquals(before - 1, clock.getRemainingSeconds(state.getActiveColor()));
            assertTrue(controller.offerDraw(color -> true));
            assertEquals(List.of(Status.IN_PROGRESS, Status.DRAW_AGREEMENT), statuses);
        }
    }
}
