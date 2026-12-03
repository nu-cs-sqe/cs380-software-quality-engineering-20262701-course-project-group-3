package domain;

import java.util.Objects;

public class Location {
    private final int x;
    private final int y;

    public Location(int x, int y) {
        if (x < 0 || x >= 8 || y < 0 || y >= 8) {
            throw new IllegalArgumentException(
                    String.format("Out of bounds location: (%d, %d)", x, y));
        }

        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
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

        return x == other.x && y == other.y;
    }

    @Override
    public String toString() {
        return String.format("(%d,%d)", x, y);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
