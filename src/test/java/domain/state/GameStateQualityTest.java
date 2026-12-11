package domain.state;

import domain.Board;
import domain.GameClock;
import domain.Location;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.*;

class GameStateQualityTest {
    @ParameterizedTest
    @CsvSource({"3, 3, false", "1, 0, false", "6, 0, true"})
    void getLegalDestinations_UnavailableSource_ReturnsIndependentList(int row, int col,
            boolean terminal) {
        GameState state = new GameState("Alice", "Bob");
        Board board = new Board(true);
        Location source = new Location(row, col);
        if (terminal) {
            state.setStatus(Status.COMPLETE);
        }

        List<Location> destinations = state.getLegalDestinations(board, source);
        assertTrue(destinations.isEmpty());
        destinations.add(new Location(4, 0));

        assertTrue(state.getLegalDestinations(board, source).isEmpty());
        assertTrue(state.getMoveHistory().isEmpty());
        assertEquals(WHITE, state.getActiveColor());
    }

    @Test
    void setStatus_InProgress_DoesNotPauseClock() {
        AtomicLong time = new AtomicLong();
        GameClock clock = new GameClock(1, time::get);
        GameState state = new GameState("Alice", "Bob", clock);
        clock.start();

        state.setStatus(Status.IN_PROGRESS);
        time.set(2_000_000_000L);

        assertEquals(58L, clock.getRemainingSeconds(WHITE));
        assertEquals(Status.IN_PROGRESS, state.getStatus());
    }
}
