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
        return new ArrayList<>();
    }
}
