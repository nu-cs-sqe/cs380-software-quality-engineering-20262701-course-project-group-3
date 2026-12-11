package ui;

import domain.Board;
import domain.state.GameState;
import domain.Location;
import domain.piece.Piece;
import domain.piece.Pawn;
import domain.piece.PieceType;
import domain.piece.PieceColor;
import domain.state.Move;
import domain.state.MoveResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

public class BoardController {
    private final Board board;
    private final GameState gameState;
    private final PromotionChooser promotionChooser;

    private final List<GameStateListener> listeners = new ArrayList<>();

    private boolean active = true;
    private boolean drawConfirmationOpen;
    private Location selectedLocation;
    private List<Location> legalDestinations = new ArrayList<>();

    public BoardController(Board board, GameState gameState) {
        this(board, gameState, new PromotionDialogView());
    }

    public BoardController(
            Board board, GameState gameState,
            PromotionChooser promotionChooser) {

        this.board = board;
        this.gameState = gameState;
        this.promotionChooser =
                Objects.requireNonNull(promotionChooser);
    }

    public void addListener(GameStateListener listener) {
        if (!active) {
            return;
        }
        listeners.add(listener);

        // sync state changes for each added listener
        // fine for now because each listener should only be added once when the game initialized
        listener.onTurnChanged(gameState.getActivePlayerName());
        listener.onGameStatusChanged(gameState.getStatus());
    }

    /** Permanently retires this controller and releases its session listeners. */
    void deactivate() {
        active = false;
        clearSelection();
        listeners.clear();
    }

    private void fireTurnChanged() {
        for (GameStateListener listener : listeners) {
            listener.onTurnChanged(gameState.getActivePlayerName());
        }
    }

    private void fireMoveMade() {
        for (GameStateListener listener : listeners) {
            listener.onMoveMade(gameState.getMoveHistory(),
                                gameState.getPiecesCapturedByWhitePlayer(),
                                gameState.getPiecesCapturedByBlackPlayer());
        }
    }

    /** Polls the domain clock and publishes a new timeout result exactly once. */
    public boolean checkTimeout() {
        if (!active || !gameState.checkTimeout(board)) {
            return false;
        }
        clearSelection();
        fireGameStatusChanged();
        return true;
    }

    public boolean canClaimFiftyMoveDraw() {
        return active && gameState.canClaimFiftyMoveDraw();
    }

    public boolean claimFiftyMoveDraw() {
        if (!active || gameState.isGameOver()) {
            return false;
        }
        boolean accepted = gameState.claimFiftyMoveDraw(board);
        if (gameState.isGameOver()) {
            clearSelection();
            fireGameStatusChanged();
        }
        return accepted;
    }

    /** Requests consent from the opponent of the supplied offering color. */
    public boolean offerDraw(Predicate<PieceColor> confirmation) {
        if (!active || gameState.isGameOver() || drawConfirmationOpen) {
            return false;
        }
        int moveCount = gameState.getMoveHistory().size();
        drawConfirmationOpen = true;
        boolean confirmed;
        try {
            confirmed = confirmation.test(gameState.getActiveColor());
        } finally {
            drawConfirmationOpen = false;
        }
        if (!active || !confirmed || gameState.isGameOver()
                || gameState.getMoveHistory().size() != moveCount) {
            return false;
        }
        boolean accepted = gameState.agreeDraw(board);
        clearSelection();
        fireGameStatusChanged();
        return accepted;
    }

    public Optional<Location> getCheckedKingLocation() {
        return gameState.getCheckedKingLocation(board);
    }

    public Optional<PieceColor> getWinner() {
        return gameState.getWinner();
    }

    private void clearSelection() {
        selectedLocation = null;
        legalDestinations.clear();
    }

    private void fireGameStatusChanged() {
        for (GameStateListener listener : listeners) {
            listener.onGameStatusChanged(gameState.getStatus());
        }
    }

    public void handleSquareClick(Location location) {
        if (location == null || !active || checkTimeout() || gameState.isGameOver()) {
            return;
        }

        if (location.equals(selectedLocation)) {
            clearSelection();
            return;
        }

        if (selectedLocation != null
                && legalDestinations.contains(location)) {

            // A modal chooser may dispatch a timeout callback that clears selection.
            Location from = selectedLocation;
            Piece piece = board.getPiece(from).orElse(null);

            PieceType promotion = null;

            if (piece != null
                    && Move.requiresPromotion(piece, location)) {

                Optional<PieceType> choice =
                        promotionChooser.choosePromotion();

                if (!active || checkTimeout() || gameState.isGameOver() || choice.isEmpty()) {
                    return;
                }

                promotion = choice.get();
            }

            MoveResult result = gameState.makeMove(
                    board, from, location, promotion);

            if (!result.isSuccess()) {
                if (gameState.isGameOver()) {
                    clearSelection();
                    fireGameStatusChanged();
                }
                return;
            }

            fireTurnChanged();
            fireMoveMade();

            clearSelection();
            if (gameState.isGameOver()) {
                fireGameStatusChanged();
            }

            return;
        }

        legalDestinations = gameState.getLegalDestinations(board, location);
        selectedLocation = legalDestinations.isEmpty() ? null : location;
    }

    public boolean isCaptureDestination(Location location) {
        if (selectedLocation == null || !legalDestinations.contains(location)) {
            return false;
        }

        // A legal pawn move to an empty square on another file is en passant.
        return board.getPiece(location).isPresent()
                || (board.getPiece(selectedLocation).orElse(null) instanceof Pawn
                && selectedLocation.getCol() != location.getCol());
    }

    public Optional<Move> getLastMove() {
        List<Move> history = gameState.getMoveHistory();

        if (history.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(history.get(history.size() - 1));
    }

    public Optional<Location> getSelectedLocation() {
        return Optional.ofNullable(selectedLocation);
    }

    /** Returns an immutable snapshot of the current legal destinations. */
    public List<Location> getLegalDestinations() {
        return List.copyOf(legalDestinations);
    }

    public Piece[][] getBoardSnapshot() {
        return this.board.getSnapshot();
    }

    public void resign() {
        if (!active || gameState.isGameOver()) {
            return;
        }
        gameState.resign(board, gameState.getActiveColor());

        clearSelection();
        fireGameStatusChanged();
    }
}
