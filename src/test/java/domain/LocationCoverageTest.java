package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class LocationCoverageTest {

    @ParameterizedTest
    @CsvSource({"0,0", "0,7", "7,0", "7,7", "0,4", "4,0", "7,4", "4,7"})
    void constructor_ValidBoundaries_RetainsCoordinates(int row, int col) {
        Location location = new Location(row, col);

        assertEquals(row, location.getRow());
        assertEquals(col, location.getCol());
    }

    @ParameterizedTest
    @CsvSource({"-1,4", "8,4", "4,-1", "4,8"})
    void constructor_InvalidSingleCoordinate_Throws(int row, int col) {
        assertThrows(IllegalArgumentException.class, () -> new Location(row, col));
    }

    @Test
    void equals_CoordinatePartitions_UsesBothCoordinates() {
        Location location = new Location(3, 4);
        Location same = new Location(3, 4);

        assertTrue(location.equals(location));
        assertEquals(location, same);
        assertEquals(same, location);
        assertNotEquals(location, new Location(2, 4));
        assertNotEquals(location, new Location(3, 5));
        assertFalse(location.equals(null));
        assertFalse(location.equals("(3,4)"));
        assertEquals(location.hashCode(), same.hashCode());
        assertEquals("(3,4)", location.toString());
    }
}
