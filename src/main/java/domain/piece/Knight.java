package domain.piece;

import domain.Board;
import domain.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Knight extends Piece {
    // {dRow, dCol} for all 8 L-shaped knight moves
    public static final int[][] OFFSETS = {
        {-2, -1}, {-2, 1},
        {-1, -2}, {-1, 2},
        {1, -2}, {1, 2},
        {2, -1}, {2, 1}
    };

    public Knight(PieceColor color) {
        super(PieceType.KNIGHT, color);
    }

    @Override
    public Piece makeCopy() {
        return new Knight(this.getColor());
    }

    public List<Location> getPseudoLegalDestinations(Board board, Location from) {
        List<Location> destinations = new ArrayList<>();

        for (int[] offset : OFFSETS) {
            int row = from.getRow() + offset[0];
            int col = from.getCol() + offset[1];

            if (row < 0 || row >= 8 || col < 0 || col >= 8) {
                continue;
            }

            Location destination = new Location(row, col);
            Optional<Piece> target = board.getPiece(destination);

            if (target.isEmpty() || target.get().getColor() != this.getColor()) {
                destinations.add(destination);
            }
        }

        return destinations;
    }
}