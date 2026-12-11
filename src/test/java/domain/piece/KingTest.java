package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.*;

public class KingTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteKingAtE1() {
        Board board = new Board(true);
        Location from = new Location(7, 4);

        King king = (King) board.getPiece(from).orElse(null);

        assertNotNull(king);
        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC02_BlackKingAtE8() {
        Board board = new Board(true);
        Location from = new Location(0, 4);

        King king = (King) board.getPiece(from).orElse(null);

        assertNotNull(king);
        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC03_BoardRemainsUnchanged() {
        Board board = new Board(true);

        // Capture the board state before calling the methods
        Piece[][] before = board.getSnapshot();

        // Call the method for the White king
        Location whiteKingLocation = new Location(7, 4);
        King whiteKing = (King) board.getPiece(whiteKingLocation).orElse(null);

        assertNotNull(whiteKing);
        whiteKing.getPseudoLegalDestinations(board, whiteKingLocation);

        // Call the method for the Black king
        Location blackKingLocation = new Location(0, 4);
        King blackKing = (King) board.getPiece(blackKingLocation).orElse(null);

        assertNotNull(blackKing);
        blackKing.getPseudoLegalDestinations(board, blackKingLocation);

        // Capture the board state after calling the methods
        Piece[][] after = board.getSnapshot();

        // Verify that every row of the board remains unchanged
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }

    @Test
    void getPseudoLegalDestinationsTC04_KingInCenterOfEmptyBoard() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        King king = new King(WHITE);
        board.setPiece(from, king);

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify exactly eight destinations are returned
        assertEquals(8, destinations.size());

        // Verify all eight valid destinations
        assertTrue(destinations.contains(new Location(2, 2)));
        assertTrue(destinations.contains(new Location(2, 3)));
        assertTrue(destinations.contains(new Location(2, 4)));
        assertTrue(destinations.contains(new Location(3, 2)));
        assertTrue(destinations.contains(new Location(3, 4)));
        assertTrue(destinations.contains(new Location(4, 2)));
        assertTrue(destinations.contains(new Location(4, 3)));
        assertTrue(destinations.contains(new Location(4, 4)));
    }

    @Test
    void getPseudoLegalDestinationsTC05_KingInCorner() {
        Board board = new Board(false);
        Location from = new Location(0, 0);

        King king = new King(WHITE);
        board.setPiece(from, king);

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify exactly three destinations are returned
        assertEquals(3, destinations.size());

        // Verify all three valid destinations
        assertTrue(destinations.contains(new Location(0, 1)));
        assertTrue(destinations.contains(new Location(1, 0)));
        assertTrue(destinations.contains(new Location(1, 1)));
    }

    @Test
    void getPseudoLegalDestinationsTC06_KingOnEdge() {
        Board board = new Board(false);
        Location from = new Location(0, 4);

        King king = new King(WHITE);
        board.setPiece(from, king);

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify exactly five destinations are returned
        assertEquals(5, destinations.size());

        // Verify all five valid destinations
        assertTrue(destinations.contains(new Location(0, 3)));
        assertTrue(destinations.contains(new Location(0, 5)));
        assertTrue(destinations.contains(new Location(1, 3)));
        assertTrue(destinations.contains(new Location(1, 4)));
        assertTrue(destinations.contains(new Location(1, 5)));
    }

    @Test
    void getPseudoLegalDestinationsTC07_FriendlyPieceOccupiesDestination() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location friendlyPieceLocation = new Location(2, 2);

        King king = new King(WHITE);
        Pawn friendlyPawn = new Pawn(WHITE);

        board.setPiece(from, king);
        board.setPiece(friendlyPieceLocation, friendlyPawn);

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify the friendly-occupied destination is excluded
        assertFalse(destinations.contains(friendlyPieceLocation));

        // Verify the remaining seven destinations are returned
        assertEquals(7, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC08_EnemyPieceOccupiesDestination() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location enemyPieceLocation = new Location(2, 2);

        King king = new King(WHITE);
        Pawn enemyPawn = new Pawn(BLACK);

        board.setPiece(from, king);
        board.setPiece(enemyPieceLocation, enemyPawn);

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify the enemy-occupied destination is included
        assertTrue(destinations.contains(enemyPieceLocation));

        // Verify all eight destinations are returned, including the capture
        assertEquals(8, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC09_MultipleFriendlyPiecesOccupyDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        King king = new King(WHITE);

        Location friendly1 = new Location(2, 2);
        Location friendly2 = new Location(2, 3);
        Location friendly3 = new Location(2, 4);

        board.setPiece(from, king);
        board.setPiece(friendly1, new Pawn(WHITE));
        board.setPiece(friendly2, new Pawn(WHITE));
        board.setPiece(friendly3, new Pawn(WHITE));

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify all three friendly-occupied destinations are excluded
        assertFalse(destinations.contains(friendly1));
        assertFalse(destinations.contains(friendly2));
        assertFalse(destinations.contains(friendly3));

        // Verify the remaining five destinations are included
        assertEquals(5, destinations.size());

        assertTrue(destinations.contains(new Location(3, 2)));
        assertTrue(destinations.contains(new Location(3, 4)));
        assertTrue(destinations.contains(new Location(4, 2)));
        assertTrue(destinations.contains(new Location(4, 3)));
        assertTrue(destinations.contains(new Location(4, 4)));
    }

    @Test
    void getPseudoLegalDestinationsTC10_MultipleEnemyPiecesOccupyDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        King king = new King(WHITE);

        Location enemy1 = new Location(2, 2);
        Location enemy2 = new Location(2, 3);
        Location enemy3 = new Location(2, 4);

        board.setPiece(from, king);
        board.setPiece(enemy1, new Pawn(BLACK));
        board.setPiece(enemy2, new Pawn(BLACK));
        board.setPiece(enemy3, new Pawn(BLACK));

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify all three enemy-occupied destinations are included
        assertTrue(destinations.contains(enemy1));
        assertTrue(destinations.contains(enemy2));
        assertTrue(destinations.contains(enemy3));

        // Verify all eight destinations are returned
        assertEquals(8, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC11_MultipleFriendlyPiecesOccupyAllDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        King king = new King(WHITE);

        Location friendly1 = new Location(2, 2);
        Location friendly2 = new Location(2, 3);
        Location friendly3 = new Location(2, 4);
        Location friendly4 = new Location(3, 2);
        Location friendly5 = new Location(3, 4);
        Location friendly6 = new Location(4, 2);
        Location friendly7 = new Location(4, 3);
        Location friendly8 = new Location(4, 4);

        board.setPiece(from, king);
        board.setPiece(friendly1, new Pawn(WHITE));
        board.setPiece(friendly2, new Pawn(WHITE));
        board.setPiece(friendly3, new Pawn(WHITE));
        board.setPiece(friendly4, new Pawn(WHITE));
        board.setPiece(friendly5, new Pawn(WHITE));
        board.setPiece(friendly6, new Pawn(WHITE));
        board.setPiece(friendly7, new Pawn(WHITE));
        board.setPiece(friendly8, new Pawn(WHITE));

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify all eight friendly-occupied destinations are excluded
        assertFalse(destinations.contains(friendly1));
        assertFalse(destinations.contains(friendly2));
        assertFalse(destinations.contains(friendly3));
        assertFalse(destinations.contains(friendly4));
        assertFalse(destinations.contains(friendly5));
        assertFalse(destinations.contains(friendly6));
        assertFalse(destinations.contains(friendly7));
        assertFalse(destinations.contains(friendly8));

        // Verify no destinations are included
        assertEquals(0, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC12_MultipleEnemyPiecesOccupyAllDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        King king = new King(WHITE);

        Location enemy1 = new Location(2, 2);
        Location enemy2 = new Location(2, 3);
        Location enemy3 = new Location(2, 4);
        Location enemy4 = new Location(3, 2);
        Location enemy5 = new Location(3, 4);
        Location enemy6 = new Location(4, 2);
        Location enemy7 = new Location(4, 3);
        Location enemy8 = new Location(4, 4);

        board.setPiece(from, king);
        board.setPiece(enemy1, new Pawn(BLACK));
        board.setPiece(enemy2, new Pawn(BLACK));
        board.setPiece(enemy3, new Pawn(BLACK));
        board.setPiece(enemy4, new Pawn(BLACK));
        board.setPiece(enemy5, new Pawn(BLACK));
        board.setPiece(enemy6, new Pawn(BLACK));
        board.setPiece(enemy7, new Pawn(BLACK));
        board.setPiece(enemy8, new Pawn(BLACK));

        List<Location> destinations = king.getPseudoLegalDestinations(board, from);

        // Verify all eight enemy-occupied destinations are included
        assertEquals(8, destinations.size());

        assertTrue(destinations.contains(enemy1));
        assertTrue(destinations.contains(enemy2));
        assertTrue(destinations.contains(enemy3));
        assertTrue(destinations.contains(enemy4));
        assertTrue(destinations.contains(enemy5));
        assertTrue(destinations.contains(enemy6));
        assertTrue(destinations.contains(enemy7));
        assertTrue(destinations.contains(enemy8));
    }

    @Test
    void getPseudoLegalDestinationsTC13_BoardRemainsUnchanged() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        King king = new King(WHITE);
        board.setPiece(from, king);

        // Add pieces to make the board state more meaningful
        board.setPiece(new Location(2, 2), new Pawn(WHITE));
        board.setPiece(new Location(4, 4), new Pawn(BLACK));

        // Capture the board state before calling the method
        Piece[][] before = board.getSnapshot();

        king.getPseudoLegalDestinations(board, from);

        // Capture the board state after calling the method
        Piece[][] after = board.getSnapshot();

        // Verify that every row of the board remains unchanged
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }
}
