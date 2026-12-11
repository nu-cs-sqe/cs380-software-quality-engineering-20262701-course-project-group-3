package domain.piece;

import domain.Board;
import domain.Location;

import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece {
    // All 4 diagonal directions as {dRow, dCol}
    public static final int[][] DIRECTIONS = {
        {-1, -1},
        {-1, 1},
        {1, -1},
        {1, 1}
    };

    public Bishop(PieceColor color) {
        super(PieceType.BISHOP, color);
    }

    @Override
    public Piece makeCopy() {
        return new Bishop(getColor());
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
                    if (piece.getColor() != getColor()) {
                        destinations.add(destination);
                    }

                    // Stop this diagonal when an occupied square is reached.
                    break;
                }

                row += direction[0];
                col += direction[1];
            }
        }

        return destinations;
    }
}
