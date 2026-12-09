package ui;

import domain.Board;
import domain.state.GameState;
import domain.Location;
import domain.piece.Piece;
import domain.state.Status;

import java.util.ArrayList;
import java.util.List;

public class BoardController {
    private final Board board;
    private final GameState gameState;

    private final List<GameStateListener> listeners = new ArrayList<>();

    private Location selectedLocation;

    public BoardController(Board board, GameState gameState) {
        this.board = board;
        this.gameState = gameState;
    }

    public void addListener(GameStateListener listener) {
        listeners.add(listener);

        // sync state changes for each added listener
        // fine for now because each listener should only be added once when the game initialized
        listener.onTurnChanged(gameState.getActivePlayerName());
        listener.onGameStatusChanged(gameState.getStatus());
    }

    private void fireTurnChanged() {
        for (GameStateListener listener : listeners) {
            listener.onTurnChanged(gameState.getActivePlayerName());
        }
    }

    public void handleSquareClick(Location location) {
        // TODO
        System.out.println(
                "TEST: Square clicked at " + location.getRow() + ", " + location.getCol());

        Status gameStatus = gameState.getStatus();
        if (gameStatus != Status.IN_PROGRESS) {
            return;
        }

        selectedLocation = location;
    }

    public Location getSelectedLocation() {
        return selectedLocation;
    }

    public void clearSelectedLocation() {
        selectedLocation = null;
    }

    public Piece[][] getBoardSnapshot() {
        return this.board.getSnapshot();
    }
}
