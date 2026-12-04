package domain.piece;

import domain.Board;
import domain.Location;

import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece {
    // All 8 adjacent squares as {dRow, dCol} around (0, 0) top-left
    public static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        {0, -1},           {0, 1},
        {1, -1},  {1, 0},  {1, 1}
    };

    public Queen(PieceColor color) {
        super(PieceType.QUEEN, color);
    }

    @Override
    public Piece makeCopy() {
        return new Queen(getColor());
    }

    public List<Location> getPseudoLegalDestinations(Board board, Location from) {
        List<Location> destinations = new ArrayList<>();

        // Check all eight movement directions
        for (int[] direction : DIRECTIONS) {
            int row = from.getRow() + direction[0];
            int col = from.getCol() + direction[1];

            // Continue moving in this direction until reaching an obstacle
            while (row >= 0 && row < 8 && col >= 0 && col < 8) {
                Location destination = new Location(row, col);
                Piece piece = board.getPiece(destination).orElse(null);

                if (piece == null) {
                    // Empty squares are valid destinations
                    destinations.add(destination);
                } else {
                    // Enemy pieces can be captured, but friendly pieces cannot
                    if (piece.getColor() != this.getColor()) {
                        destinations.add(destination);
                    }

                    // Neither friendly nor enemy pieces can be passed
                    break;
                }

                // Move to the next square in the current direction
                row += direction[0];
                col += direction[1];
            }
        }

        return destinations;
    }
}
