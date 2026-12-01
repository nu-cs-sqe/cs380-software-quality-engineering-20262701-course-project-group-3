package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class KingTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteKingAtE1() {
        Board board = new Board(true);
        Location from = new Location(7, 4);

        King king = (King) board.getPiece(from);

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC02_BlackKingAtE8() {
        Board board = new Board(true);
        Location from = new Location(0, 4);

        King king = (King) board.getPiece(from);

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

}
