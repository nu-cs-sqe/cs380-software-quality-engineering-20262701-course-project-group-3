package ui;

import domain.state.Status;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class GameStateListenerTest {

    @Test
    void onGameStatusChanged_DefaultImplementation_DoesNothing() {
        GameStateListener listener = new GameStateListener() { };

        assertDoesNotThrow(() -> listener.onGameStatusChanged(Status.COMPLETE));
    }

    @Test
    void onTurnChanged_DefaultImplementation_DoesNothing() {
        GameStateListener listener = new GameStateListener() { };

        assertDoesNotThrow(() -> listener.onTurnChanged("player name"));
    }

    @Test
    void onMoveMade_DefaultImplementation_DoesNothing() {
        GameStateListener listener = new GameStateListener() { };

        assertDoesNotThrow(() -> listener.onMoveMade(List.of(), Map.of(), Map.of()));
    }
}