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
        return new ArrayList<>();
    }
}
