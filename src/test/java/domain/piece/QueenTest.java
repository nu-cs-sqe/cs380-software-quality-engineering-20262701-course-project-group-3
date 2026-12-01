package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class QueenTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteQueenAtD1() {
        Board board = new Board(true);
        Location from = new Location(7, 3);

        Queen queen = (Queen) board.getPiece(from);

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC02_BlackQueenAtD8() {
        Board board = new Board(true);
        Location from = new Location(0, 3);

        Queen queen = (Queen) board.getPiece(from);

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

}
