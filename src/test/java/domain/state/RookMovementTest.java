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
}
