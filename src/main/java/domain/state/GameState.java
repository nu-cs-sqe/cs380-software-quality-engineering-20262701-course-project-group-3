package domain.state;

import domain.Board;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

public class GameState {
    private final String whitePlayerName;
    private final String blackPlayerName;
    private PieceColor activeColor = PieceColor.WHITE;

    private Status status = Status.IN_PROGRESS;

    private final List<Move> moveHistory = new ArrayList<Move>();

    private final Map<PieceType, Integer> player1CapturedPieces = new HashMap<>();
    private final Map<PieceType, Integer> player2CapturedPieces = new HashMap<>();

    public GameState(String whitePlayerName, String blackPlayerName) {
        this.whitePlayerName = whitePlayerName;
        this.blackPlayerName = blackPlayerName;

        for (PieceType type : PieceType.values()) {
            player1CapturedPieces.put(type, 0);
            player2CapturedPieces.put(type, 0);
        }
    }

    public String getActivePlayerName() {
        return activeColor == PieceColor.WHITE ? whitePlayerName : blackPlayerName;
    }

    public List<Move> getMoveHistory() {
        return List.copyOf(moveHistory);
    }

    public Status getStatus() {
        return status;
    }

    public int getCapturedPieceCount(PieceColor color, PieceType type) {
        switch (color) {
            case WHITE:
                return player1CapturedPieces.get(type);
            case BLACK:
                return player2CapturedPieces.get(type);
            default:
                throw new IllegalArgumentException("Invalid piece color");
        }
    }

    public boolean leavesKingAttacked(Board board, PieceColor mover, Move move) {
        Board simulatedBoard = new Board(false);

        // Copy the original board
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Location location = new Location(row, col);
                Piece piece = board.getPiece(location).orElse(null);

                if (piece != null) {
                    simulatedBoard.setPiece(location, piece);
                }
            }
        }

        // Remove the piece from its original position
        simulatedBoard.setPiece(move.getFrom(), null);

        // Handle en passant captures
        if (move.getMoveType() == MoveType.EN_PASSANT) {
            Location capturedLocation = move.getCapturedLocation()
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "En passant requires a captured location"));

            simulatedBoard.setPiece(capturedLocation, null);
        }

        // Place the moved piece at its destination
        simulatedBoard.setPiece(move.getTo(), move.getMovedPiece());

        // Check whether the mover's king is attacked
        return simulatedBoard.isKingAttacked(mover);
    }

    public List<Move> filterLegal(
            Board board, PieceColor mover, List<Move> candidates) {

        List<Move> legalMoves = new ArrayList<>();

        for (Move move : candidates) {
            if (!leavesKingAttacked(board, mover, move)) {
                legalMoves.add(move);
            }
        }

        return legalMoves;
    }

    public Move createMove(Board board, Location from, Location to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Invalid from and/or to Locations");
        }

        Piece movedPiece = board.getPiece(from)
                .orElseThrow(() -> new IllegalArgumentException("No piece at " + from));

        Piece capturedPiece = board.getPiece(to).orElse(null);

        return new Move(from, to, movedPiece, capturedPiece, null, MoveType.NORMAL);
    }

    public boolean hasLegalMove(Board board, PieceColor color) {
        Piece[][] pieces = board.getSnapshot();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Location from = new Location(row, col);
                Piece piece = pieces[row][col];

                // Skip empty squares and pieces belonging to the other player
                if (piece == null || piece.getColor() != color) {
                    continue;
                }

                // Generate pseudo-legal destinations for this piece
                List<Location> destinations =
                        piece.getPseudoLegalDestinations(board, from);

                for (Location to : destinations) {
                    // Create a candidate move
                    Piece capturedPiece = board.getPiece(to).orElse(null);

                    Move candidate = new Move(
                            from,
                            to,
                            piece,
                            capturedPiece,
                            null,
                            MoveType.NORMAL
                    );

                    // Return immediately when a legal move is found
                    if (!leavesKingAttacked(board, color, candidate)) {
                        return true;
                    }
                }
            }
        }

        // No legal moves were found
        return false;
    }

    public void evaluatePosition(Board board) {
        // Check whether the active player's king is attacked
        boolean inCheck = board.isKingAttacked(activeColor);

        // Check whether the active player has any legal moves
        boolean hasLegalMoves = hasLegalMove(board, activeColor);

        if (inCheck && !hasLegalMoves) {
            status = Status.CHECKMATE;
        } else if (!inCheck && !hasLegalMoves) {
            status = Status.STALEMATE;
        } else {
            status = Status.IN_PROGRESS;
        }
    }
}
