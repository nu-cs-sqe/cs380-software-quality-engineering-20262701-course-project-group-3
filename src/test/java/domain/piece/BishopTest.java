package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BishopTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteBishopAtC1() {
        Board board = new Board(true);
        Location from = new Location(7, 2);

        Bishop bishop = (Bishop) board.getPiece(from);

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC02_WhiteBishopAtF1() {
        Board board = new Board(true);
        Location from = new Location(7, 5);

        Bishop bishop = (Bishop) board.getPiece(from);

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC03_BlackBishopAtC8() {
        Board board = new Board(true);
        Location from = new Location(0, 2);

        Bishop bishop = (Bishop) board.getPiece(from);

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC04_BlackBishopAtF8() {
        Board board = new Board(true);
        Location from = new Location(0, 5);

        Bishop bishop = (Bishop) board.getPiece(from);

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }
}
