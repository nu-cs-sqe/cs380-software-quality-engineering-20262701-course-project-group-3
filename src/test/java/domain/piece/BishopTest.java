package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void getPseudoLegalDestinationsTC05_BoardRemainsUnchanged() {
        Board board = new Board(true);

        // Capture the board state before calling the methods
        Piece[][] before = board.getSnapshot();

        // Call the method for both White bishops
        Location whiteBishop1 = new Location(7, 2);
        Location whiteBishop2 = new Location(7, 5);

        Bishop bishop1 = (Bishop) board.getPiece(whiteBishop1);
        Bishop bishop2 = (Bishop) board.getPiece(whiteBishop2);

        bishop1.getPseudoLegalDestinations(board, whiteBishop1);
        bishop2.getPseudoLegalDestinations(board, whiteBishop2);

        // Call the method for both Black bishops
        Location blackBishop1 = new Location(0, 2);
        Location blackBishop2 = new Location(0, 5);

        Bishop bishop3 = (Bishop) board.getPiece(blackBishop1);
        Bishop bishop4 = (Bishop) board.getPiece(blackBishop2);

        bishop3.getPseudoLegalDestinations(board, blackBishop1);
        bishop4.getPseudoLegalDestinations(board, blackBishop2);

        // Capture the board state after calling the methods
        Piece[][] after = board.getSnapshot();

        // Verify that every row of the board remains unchanged
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }

}
