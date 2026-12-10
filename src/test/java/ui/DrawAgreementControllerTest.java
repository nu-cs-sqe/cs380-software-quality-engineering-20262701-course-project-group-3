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

import java.util.List;
import java.util.Optional;
import java.util.function.LongSupplier;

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
}
