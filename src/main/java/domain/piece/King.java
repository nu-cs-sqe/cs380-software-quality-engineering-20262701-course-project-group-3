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
        return new ArrayList<>();
    }
}
