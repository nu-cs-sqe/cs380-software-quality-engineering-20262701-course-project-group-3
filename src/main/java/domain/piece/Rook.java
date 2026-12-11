package domain.piece;

import domain.Board;
import domain.Location;

import java.util.ArrayList;
import java.util.List;

public class Rook extends Piece {
    // All 4 directions as {dRow, dCol}
    public static final int[][] DIRECTIONS = {
        {-1, 0},
        {1, 0},
        {0, -1},
        {0, 1}
    };

    public Rook(PieceColor color) {
        super(PieceType.ROOK, color);
    }

    @Override
    public Piece makeCopy() {
        return new Rook(getColor());
    }

    public List<Location> getPseudoLegalDestinations(Board board, Location from) {
        List<Location> destinations = new ArrayList<>();

        for (int[] direction : DIRECTIONS) {
            int row = from.getRow() + direction[0];
            int col = from.getCol() + direction[1];

            while (row >= 0 && row < 8 && col >= 0 && col < 8) {
                Location destination = new Location(row, col);
                Piece piece = board.getPiece(destination).orElse(null);

                if (piece == null) {
                    destinations.add(destination);
                } else {
                    if (piece.getColor() != this.getColor()) {
                        destinations.add(destination);
                    }

                    // Stop searching in this direction after encountering a piece.
                    break;
                }

                row += direction[0];
                col += direction[1];
            }
        }

        return destinations;
    }
}
