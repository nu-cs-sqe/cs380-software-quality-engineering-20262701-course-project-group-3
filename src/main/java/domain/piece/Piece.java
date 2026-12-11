package domain.piece;

import domain.Board;
import domain.Location;

import java.util.List;
import java.util.Objects;

public abstract class Piece {
    private final PieceType type;
    private final PieceColor color;

    public Piece(PieceType type, PieceColor color) {
        this.type = type;
        this.color = color;
    }

    public PieceType getType() {
        return type;
    }

    public PieceColor getColor() {
        return color;
    }

    public abstract Piece makeCopy();

    public abstract List<Location> getPseudoLegalDestinations(Board board, Location from);

    @Override
    public String toString() {
        return String.format("%s %s", color, type);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Piece other = (Piece) obj;

        return type == other.type && color == other.color;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, color);
    }
}
