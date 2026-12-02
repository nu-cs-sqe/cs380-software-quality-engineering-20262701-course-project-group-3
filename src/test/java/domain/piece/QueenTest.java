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

        Queen queen = (Queen) board.getPiece(from).orElse(null);

        assertNotNull(queen);
        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC02_BlackQueenAtD8() {
        Board board = new Board(true);
        Location from = new Location(0, 3);

        Queen queen = (Queen) board.getPiece(from).orElse(null);

        assertNotNull(queen);
        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC03_BoardRemainsUnchanged() {
        Board board = new Board(true);

        // Capture the board state before calling the methods
        Piece[][] before = board.getSnapshot();

        // Call the method for the White queen
        Location whiteQueenLocation = new Location(7, 3);
        Queen whiteQueen = (Queen) board.getPiece(whiteQueenLocation).orElse(null);

        assertNotNull(whiteQueen);
        whiteQueen.getPseudoLegalDestinations(board, whiteQueenLocation);

        // Call the method for the Black queen
        Location blackQueenLocation = new Location(0, 3);
        Queen blackQueen = (Queen) board.getPiece(blackQueenLocation).orElse(null);

        assertNotNull(blackQueen);
        blackQueen.getPseudoLegalDestinations(board, blackQueenLocation);

        // Capture the board state after calling the methods
        Piece[][] after = board.getSnapshot();

        // Verify that every row of the board remains unchanged
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }

}
