package domain.piece;

import domain.Board;
import domain.Location;

import java.util.ArrayList;
import java.util.List;

public class Rook extends Piece {
    public Rook(PieceColor color) {
        super(PieceType.ROOK, color);
    }

    @Override
    public Piece makeCopy() {
        return new Rook(getColor());
    }

    public List<Location> getPseudoLegalDestinations(Board board, Location from) {
        return new ArrayList<>();
    }
}
