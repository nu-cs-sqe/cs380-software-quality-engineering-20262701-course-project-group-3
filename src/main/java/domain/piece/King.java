package domain.piece;

import domain.Board;
import domain.Location;

import java.util.ArrayList;
import java.util.List;

public class King extends Piece{
    public King(PieceColor color) {
        super(PieceType.KING, color);
    }

    @Override
    public Piece makeCopy() {
        return new King(this.getColor());
    }

    public List<Location> getPseudoLegalDestinations(Board board, Location from) {
        List<Location> destinations = new ArrayList<>();

        int[][] directions = {
                {-1, -1}, {-1, 0}, {-1, 1},
                {0, -1},           {0, 1},
                {1, -1},  {1, 0},  {1, 1}
        };

        for (int[] direction : directions) {
            int row = from.getX() + direction[0];
            int col = from.getY() + direction[1];

            // Skip destinations outside the board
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
