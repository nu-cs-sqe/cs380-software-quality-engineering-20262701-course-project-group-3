package domain.piece;

import domain.Board;
import domain.Location;

import java.util.ArrayList;
import java.util.List;

public class King extends Piece {
    // All 8 adjacent squares as {dRow, dCol} around (0, 0) top-left
    public static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        {0, -1},           {0, 1},
        {1, -1},  {1, 0},  {1, 1}
    };

    public King(PieceColor color) {
        super(PieceType.KING, color);
    }

    @Override
    public Piece makeCopy() {
        return new King(this.getColor());
    }

    public List<Location> getPseudoLegalDestinations(Board board, Location from) {
        List<Location> destinations = new ArrayList<>();

        for (int[] direction : DIRECTIONS) {
            int row = from.getRow() + direction[0];
            int col = from.getCol() + direction[1];

            // Skip destinations outside the 8x8 board
            if (row < 0 || row >= 8 || col < 0 || col >= 8) {
                continue;
            }

            Location destination = new Location(row, col);
            var targetPiece = board.getPiece(destination);

            // Allow empty squares and enemy pieces, but not friendly pieces
            if (targetPiece.isEmpty()
                    || targetPiece.get().getColor() != this.getColor()) {
                destinations.add(destination);
            }
        }

        return destinations;
    }
}