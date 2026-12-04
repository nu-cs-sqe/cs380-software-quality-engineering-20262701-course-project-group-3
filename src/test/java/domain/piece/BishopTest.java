package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceColor.BLACK;

public class BishopTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteBishopAtC1() {
        Board board = new Board(true);
        Location from = new Location(7, 2);

        Bishop bishop = (Bishop) board.getPiece(from).orElse(null);

        assertNotNull(bishop);
        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC02_WhiteBishopAtF1() {
        Board board = new Board(true);
        Location from = new Location(7, 5);

        Bishop bishop = (Bishop) board.getPiece(from).orElse(null);

        assertNotNull(bishop);
        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC03_BlackBishopAtC8() {
        Board board = new Board(true);
        Location from = new Location(0, 2);

        Bishop bishop = (Bishop) board.getPiece(from).orElse(null);

        assertNotNull(bishop);
        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC04_BlackBishopAtF8() {
        Board board = new Board(true);
        Location from = new Location(0, 5);

        Bishop bishop = (Bishop) board.getPiece(from).orElse(null);

        assertNotNull(bishop);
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

        Bishop bishop1 = (Bishop) board.getPiece(whiteBishop1).orElse(null);
        Bishop bishop2 = (Bishop) board.getPiece(whiteBishop2).orElse(null);

        assertNotNull(bishop1);
        bishop1.getPseudoLegalDestinations(board, whiteBishop1);
        assertNotNull(bishop2);
        bishop2.getPseudoLegalDestinations(board, whiteBishop2);

        // Call the method for both Black bishops
        Location blackBishop1 = new Location(0, 2);
        Location blackBishop2 = new Location(0, 5);

        Bishop bishop3 = (Bishop) board.getPiece(blackBishop1).orElse(null);
        Bishop bishop4 = (Bishop) board.getPiece(blackBishop2).orElse(null);

        assertNotNull(bishop3);
        bishop3.getPseudoLegalDestinations(board, blackBishop1);
        assertNotNull(bishop4);
        bishop4.getPseudoLegalDestinations(board, blackBishop2);

        // Capture the board state after calling the methods
        Piece[][] after = board.getSnapshot();

        // Verify that every row of the board remains unchanged
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }

    @Test
    void getPseudoLegalDestinationsTC06_BishopInCenterOfEmptyBoard() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Bishop bishop = new Bishop(WHITE);
        board.setPiece(from, bishop);

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify exactly thirteen destinations are returned
        assertEquals(13, destinations.size());

        // Verify all thirteen diagonal destinations
        assertTrue(destinations.contains(new Location(2, 2)));
        assertTrue(destinations.contains(new Location(1, 1)));
        assertTrue(destinations.contains(new Location(0, 0)));

        assertTrue(destinations.contains(new Location(2, 4)));
        assertTrue(destinations.contains(new Location(1, 5)));
        assertTrue(destinations.contains(new Location(0, 6)));

        assertTrue(destinations.contains(new Location(4, 2)));
        assertTrue(destinations.contains(new Location(5, 1)));
        assertTrue(destinations.contains(new Location(6, 0)));

        assertTrue(destinations.contains(new Location(4, 4)));
        assertTrue(destinations.contains(new Location(5, 5)));
        assertTrue(destinations.contains(new Location(6, 6)));
        assertTrue(destinations.contains(new Location(7, 7)));
    }

    @Test
    void getPseudoLegalDestinationsTC07_BishopInCorner() {
        Board board = new Board(false);
        Location from = new Location(0, 0);

        Bishop bishop = new Bishop(WHITE);
        board.setPiece(from, bishop);

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify exactly seven destinations are returned
        assertEquals(7, destinations.size());

        // Verify all seven valid diagonal destinations
        assertTrue(destinations.contains(new Location(1, 1)));
        assertTrue(destinations.contains(new Location(2, 2)));
        assertTrue(destinations.contains(new Location(3, 3)));
        assertTrue(destinations.contains(new Location(4, 4)));
        assertTrue(destinations.contains(new Location(5, 5)));
        assertTrue(destinations.contains(new Location(6, 6)));
        assertTrue(destinations.contains(new Location(7, 7)));
    }

    @Test
    void getPseudoLegalDestinationsTC08_BishopOnEdge() {
        Board board = new Board(false);
        Location from = new Location(3, 0);

        Bishop bishop = new Bishop(WHITE);
        board.setPiece(from, bishop);

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify exactly seven destinations are returned
        assertEquals(7, destinations.size());

        // Verify all seven valid diagonal destinations
        assertTrue(destinations.contains(new Location(2, 1)));
        assertTrue(destinations.contains(new Location(1, 2)));
        assertTrue(destinations.contains(new Location(0, 3)));

        assertTrue(destinations.contains(new Location(4, 1)));
        assertTrue(destinations.contains(new Location(5, 2)));
        assertTrue(destinations.contains(new Location(6, 3)));
        assertTrue(destinations.contains(new Location(7, 4)));
    }

    @Test
    void getPseudoLegalDestinationsTC09_FriendlyPieceBlocksDiagonalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location friendlyPieceLocation = new Location(1, 1);
        Location blockedLocation = new Location(0, 0);

        Bishop bishop = new Bishop(WHITE);

        board.setPiece(from, bishop);
        board.setPiece(friendlyPieceLocation, new Pawn(WHITE));

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify the friendly-occupied destination is excluded
        assertFalse(destinations.contains(friendlyPieceLocation));

        // Verify the square beyond the friendly piece is excluded
        assertFalse(destinations.contains(blockedLocation));

        // Verify the remaining twelve destinations are returned
        assertEquals(11, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC10_EnemyPieceBlocksDiagonalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location enemyPieceLocation = new Location(1, 1);
        Location blockedLocation = new Location(0, 0);

        Bishop bishop = new Bishop(WHITE);

        board.setPiece(from, bishop);
        board.setPiece(enemyPieceLocation, new Pawn(BLACK));

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify the enemy-occupied destination is included
        assertTrue(destinations.contains(enemyPieceLocation));

        // Verify the square beyond the enemy piece is excluded
        assertFalse(destinations.contains(blockedLocation));

        // Verify twelve destinations are returned, including the capture
        assertEquals(12, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC11_MultipleFriendlyPiecesBlockDiagonalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Bishop bishop = new Bishop(WHITE);

        // Place friendly pieces on three different diagonal paths
        Location friendly1 = new Location(1, 1);
        Location friendly2 = new Location(5, 5);
        Location friendly3 = new Location(1, 5);

        board.setPiece(from, bishop);
        board.setPiece(friendly1, new Pawn(WHITE));
        board.setPiece(friendly2, new Pawn(WHITE));
        board.setPiece(friendly3, new Pawn(WHITE));

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify all three friendly-occupied destinations are excluded
        assertFalse(destinations.contains(friendly1));
        assertFalse(destinations.contains(friendly2));
        assertFalse(destinations.contains(friendly3));

        // Verify squares beyond the friendly pieces are excluded
        assertFalse(destinations.contains(new Location(0, 0)));
        assertFalse(destinations.contains(new Location(6, 6)));
        assertFalse(destinations.contains(new Location(0, 6)));

        // Verify the remaining six destinations are returned
        assertEquals(6, destinations.size());

        assertTrue(destinations.contains(new Location(2, 2)));
        assertTrue(destinations.contains(new Location(4, 4)));
        assertTrue(destinations.contains(new Location(2, 4)));
        assertTrue(destinations.contains(new Location(4, 2)));
        assertTrue(destinations.contains(new Location(5, 1)));
        assertTrue(destinations.contains(new Location(6, 0)));
    }

    @Test
    void getPseudoLegalDestinationsTC12_MultipleEnemyPiecesBlockDiagonalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Bishop bishop = new Bishop(WHITE);

        // Place enemy pieces on three different diagonal paths
        Location enemy1 = new Location(1, 1);
        Location enemy2 = new Location(5, 5);
        Location enemy3 = new Location(1, 5);

        board.setPiece(from, bishop);
        board.setPiece(enemy1, new Pawn(BLACK));
        board.setPiece(enemy2, new Pawn(BLACK));
        board.setPiece(enemy3, new Pawn(BLACK));

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify all three enemy-occupied destinations are included
        assertTrue(destinations.contains(enemy1));
        assertTrue(destinations.contains(enemy2));
        assertTrue(destinations.contains(enemy3));

// Verify squares beyond the enemy pieces are excluded
        assertFalse(destinations.contains(new Location(0, 0)));
        assertFalse(destinations.contains(new Location(0, 6)));
        assertFalse(destinations.contains(new Location(6, 6)));

// Verify all nine reachable destinations are returned
        assertEquals(9, destinations.size());

        assertTrue(destinations.contains(new Location(2, 2)));
        assertTrue(destinations.contains(new Location(2, 4)));
        assertTrue(destinations.contains(new Location(4, 2)));
        assertTrue(destinations.contains(new Location(5, 1)));
        assertTrue(destinations.contains(new Location(6, 0)));
        assertTrue(destinations.contains(new Location(4, 4)));
    }

    @Test
    void getPseudoLegalDestinationsTC13_FriendlyPiecesOccupyAllDiagonalDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Bishop bishop = new Bishop(WHITE);

        // Place friendly pieces on all four adjacent diagonal destinations
        Location friendly1 = new Location(2, 2);
        Location friendly2 = new Location(2, 4);
        Location friendly3 = new Location(4, 2);
        Location friendly4 = new Location(4, 4);

        board.setPiece(from, bishop);
        board.setPiece(friendly1, new Pawn(WHITE));
        board.setPiece(friendly2, new Pawn(WHITE));
        board.setPiece(friendly3, new Pawn(WHITE));
        board.setPiece(friendly4, new Pawn(WHITE));

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify all four friendly-occupied destinations are excluded
        assertFalse(destinations.contains(friendly1));
        assertFalse(destinations.contains(friendly2));
        assertFalse(destinations.contains(friendly3));
        assertFalse(destinations.contains(friendly4));

        // Verify no destinations are returned
        assertEquals(0, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC14_EnemyPiecesOccupyAllDiagonalDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Bishop bishop = new Bishop(WHITE);

        // Place enemy pieces on all four adjacent diagonal destinations
        Location enemy1 = new Location(2, 2);
        Location enemy2 = new Location(2, 4);
        Location enemy3 = new Location(4, 2);
        Location enemy4 = new Location(4, 4);

        board.setPiece(from, bishop);
        board.setPiece(enemy1, new Pawn(BLACK));
        board.setPiece(enemy2, new Pawn(BLACK));
        board.setPiece(enemy3, new Pawn(BLACK));
        board.setPiece(enemy4, new Pawn(BLACK));

        List<Location> destinations = bishop.getPseudoLegalDestinations(board, from);

        // Verify all four enemy-occupied destinations are included
        assertTrue(destinations.contains(enemy1));
        assertTrue(destinations.contains(enemy2));
        assertTrue(destinations.contains(enemy3));
        assertTrue(destinations.contains(enemy4));

        // Verify movement stops beyond all four enemy pieces
        assertEquals(4, destinations.size());
    }
}
