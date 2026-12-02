package domain.piece;

import domain.Board;
import domain.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Knight extends Piece {
    public Knight(PieceColor color) {
        super(PieceType.KNIGHT, color);
    }

    @Override
    public Piece makeCopy() {
        return new Knight(this.getColor());
    }

    public List<Location> getPseudoLegalDestinations(Board board, Location from) {
        List<Location> destinations = new ArrayList<>();

        // All 8 possible L-shaped knight moves
        int[][] offsets = {
                {-2, -1}, {-2, 1},
                {-1, -2}, {-1, 2},
                {1, -2}, {1, 2},
                {2, -1}, {2, 1}
        };

        for (int[] offset : offsets) {
            int row = from.getX() + offset[0];
            int col = from.getY() + offset[1];

            // Skip destinations outside the board
            if (row < 0 || row >= 8 || col < 0 || col >= 8) {
                continue;
            }

            Location destination = new Location(row, col);
            Optional<Piece> target = board.getPiece(destination);

            // Allow empty squares and enemy pieces
            if (target.isEmpty() || target.get().getColor() != this.getColor()) {
                destinations.add(destination);
            }
        }

        return destinations;
    }
}
