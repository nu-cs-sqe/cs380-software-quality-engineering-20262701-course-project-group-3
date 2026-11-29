package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class KnightTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteKnightAtB1() {
        Board board = new Board(true);
        Location from = new Location(7, 1);

        Knight knight = (Knight) board.getPiece(from);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to a3 and c3
        assertTrue(destinations.contains(new Location(5, 0)));
        assertTrue(destinations.contains(new Location(5, 2)));
    }

    @Test
    void getPseudoLegalDestinationsTC02_WhiteKnightAtG1() {
        Board board = new Board(true);
        Location from = new Location(7, 6);

        Knight knight = (Knight) board.getPiece(from);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to f3 and h3
        assertTrue(destinations.contains(new Location(5, 5)));
        assertTrue(destinations.contains(new Location(5, 7)));
    }

    @Test
    void getPseudoLegalDestinationsTC03_BlackKnightAtB8() {
        Board board = new Board(true);
        Location from = new Location(0, 1);

        Knight knight = (Knight) board.getPiece(from);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to a6 and c6
        assertTrue(destinations.contains(new Location(2, 0)));
        assertTrue(destinations.contains(new Location(2, 2)));
    }

    @Test
    void getPseudoLegalDestinationsTC04_BlackKnightAtG8() {
        Board board = new Board(true);
        Location from = new Location(0, 6);

        Knight knight = (Knight) board.getPiece(from);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to f6 and h6
        assertTrue(destinations.contains(new Location(2, 5)));
        assertTrue(destinations.contains(new Location(2, 7)));
    }

}
