package domain.state;

import domain.Location;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class RookMovementTest {

    @ParameterizedTest
    @CsvSource({"7, 7, 5", "7, 0, 3", "0, 7, 5", "0, 0, 3"})
    void constructor_ValidLocations_PreservesEndpoints(int row, int fromCol, int toCol) {
        Location from = new Location(row, fromCol);
        Location to = new Location(row, toCol);
        RookMovement movement = new RookMovement(from, to);
        assertSame(from, movement.getFrom());
        assertSame(to, movement.getTo());
        assertEquals("RookMovement{from=" + from + ", to=" + to + "}", movement.toString());
    }

    @Test
    void constructor_NullEndpoint_Throws() {
        Location valid = new Location(7, 7);
        assertThrows(NullPointerException.class, () -> new RookMovement(null, valid));
        assertThrows(NullPointerException.class, () -> new RookMovement(valid, null));
    }

    @Test
    void equals_RookMovementPartitions_ReturnsExpectedResult() {
        Location from = new Location(7, 7);
        Location to = new Location(7, 5);
        RookMovement original = new RookMovement(from, to);
        RookMovement equivalent = new RookMovement(new Location(7, 7), new Location(7, 5));
        assertTrue(original.equals(original));
        assertEquals(original, equivalent);
        assertEquals(original.hashCode(), equivalent.hashCode());
        RookMovement differentSource = new RookMovement(new Location(7, 0), to);
        RookMovement differentDestination = new RookMovement(from, new Location(7, 3));
        assertFalse(original.equals(differentSource));
        assertFalse(original.equals(differentDestination));
        assertNotEquals(original.hashCode(), differentSource.hashCode());
        assertNotEquals(original.hashCode(), differentDestination.hashCode());
        assertFalse(original.equals(null));
        assertFalse(original.equals(from));
    }
}
