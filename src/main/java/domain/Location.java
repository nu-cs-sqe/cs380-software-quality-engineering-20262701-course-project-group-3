package domain;

import java.util.Objects;

public class Location {
    private final int row;
    private final int col;

    public Location(int row, int col) {
        if (row < 0 || row >= 8 || col < 0 || col >= 8) {
            throw new IllegalArgumentException(
                    String.format("Out of bounds location: (%d,%d)", row, col));
        }

        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Location other = (Location) obj;

        return row == other.row && col == other.col;
    }

    @Override
    public String toString() {
        return String.format("(%d,%d)", row, col);
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
