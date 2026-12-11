package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LocationTest {

    @Test
    void Location_TopLeft() {
        Location location = new Location(0, 0);

        assertEquals(0, location.getRow());
        assertEquals(0, location.getCol());
    }

    @Test
    void Location_BottomRight() {
        Location location = new Location(7, 7);

        assertEquals(7, location.getRow());
        assertEquals(7, location.getCol());
    }

    @Test
    void Location_TopLeft_OutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Location(-1, -1);
        });
    }

    @Test
    void Location_BottomRight_OutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Location(8, 8);
        });
    }

    @Test
    void Location_TopLeft_OutOfBounds_MinValue() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Location(Integer.MIN_VALUE, Integer.MIN_VALUE);
        });
    }

    @Test
    void Location_BottomRight_OutOfBounds_MaxValue() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Location(Integer.MAX_VALUE, Integer.MAX_VALUE);
        });
    }

    @Test
    void Location_ColBelowMinimum_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Location(0, -1));
    }

    @Test
    void Location_ColAboveMaximum_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Location(0, 8));
    }

    @Test
    void equals_Null_ReturnsFalse() {
        Location location = new Location(4, 4);
        assertFalse(location.equals(null));
    }

    @Test
    void equals_DifferentClass_ReturnsFalse() {
        Location location = new Location(4, 4);
        assertFalse(location.equals("not a location"));
    }
}
