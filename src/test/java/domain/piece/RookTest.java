package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class RookTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteRookAtA1() {
        Board board = new Board(true);
        Location from = new Location(7, 0);

        Rook rook = (Rook) board.getPiece(from);

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC02_WhiteRookAtH1() {
        Board board = new Board(true);
        Location from = new Location(7, 7);

        Rook rook = (Rook) board.getPiece(from);

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC03_BlackRookAtA8() {
        Board board = new Board(true);
        Location from = new Location(0, 0);

        Rook rook = (Rook) board.getPiece(from);

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC04_BlackRookAtH8() {
        Board board = new Board(true);
        Location from = new Location(0, 7);

        Rook rook = (Rook) board.getPiece(from);

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }
}
