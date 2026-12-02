package domain.state;

import domain.Board;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameState {
    private final String whitePlayerName;
    private final String blackPlayerName;
    private PieceColor activeColor = PieceColor.WHITE;

    private Status status = Status.PLAYING;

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

    public Move createMove(Board board, Location from, Location to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Invalid from and/or to Locations");
        }

        Piece movedPiece = board.getPiece(from)
                .orElseThrow(() -> new IllegalArgumentException("No piece at " + from));

        Piece capturedPiece = board.getPiece(to).orElse(null);

        return new Move(from, to, movedPiece, capturedPiece, null, MoveType.NORMAL);
    }
}
