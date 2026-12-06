package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceColor.BLACK;
import static org.junit.jupiter.api.Assertions.*;

public class RookTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteRookAtA1() {
        Board board = new Board(true);
        Location from = new Location(7, 0);

        Rook rook = (Rook) board.getPiece(from).orElse(null);

        assertNotNull(rook);
        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC02_WhiteRookAtH1() {
        Board board = new Board(true);
        Location from = new Location(7, 7);

        Rook rook = (Rook) board.getPiece(from).orElse(null);

        assertNotNull(rook);
        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC03_BlackRookAtA8() {
        Board board = new Board(true);
        Location from = new Location(0, 0);

        Rook rook = (Rook) board.getPiece(from).orElse(null);

        assertNotNull(rook);
        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC04_BlackRookAtH8() {
        Board board = new Board(true);
        Location from = new Location(0, 7);

        Rook rook = (Rook) board.getPiece(from).orElse(null);

        assertNotNull(rook);
        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertNotNull(destinations);
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC05_BoardRemainsUnchanged() {
        Board board = new Board(true);

        // Capture the board state before calling the methods
        Piece[][] before = board.getSnapshot();

        // Call the method for both White rooks
        Location whiteRook1 = new Location(7, 0);
        Location whiteRook2 = new Location(7, 7);

        Rook rook1 = (Rook) board.getPiece(whiteRook1).orElse(null);
        Rook rook2 = (Rook) board.getPiece(whiteRook2).orElse(null);

        assertNotNull(rook1);
        rook1.getPseudoLegalDestinations(board, whiteRook1);
        assertNotNull(rook2);
        rook2.getPseudoLegalDestinations(board, whiteRook2);

        // Call the method for both Black rooks
        Location blackRook1 = new Location(0, 0);
        Location blackRook2 = new Location(0, 7);

        Rook rook3 = (Rook) board.getPiece(blackRook1).orElse(null);
        Rook rook4 = (Rook) board.getPiece(blackRook2).orElse(null);

        assertNotNull(rook3);
        rook3.getPseudoLegalDestinations(board, blackRook1);
        assertNotNull(rook4);
        rook4.getPseudoLegalDestinations(board, blackRook2);

        // Capture the board state after calling the methods
        Piece[][] after = board.getSnapshot();

        // Verify that every row of the board remains unchanged
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }

    @Test
    void getPseudoLegalDestinationsTC06_RookInCenterOfEmptyBoard() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify exactly fourteen destinations are returned
        assertEquals(14, destinations.size());

        // Verify all seven horizontal destinations
        for (int col = 0; col < 8; col++) {
            if (col != 3) {
                assertTrue(destinations.contains(new Location(3, col)));
            }
        }

        // Verify all seven vertical destinations
        for (int row = 0; row < 8; row++) {
            if (row != 3) {
                assertTrue(destinations.contains(new Location(row, 3)));
            }
        }
    }

    @Test
    void getPseudoLegalDestinationsTC07_RookInCorner() {
        Board board = new Board(false);
        Location from = new Location(0, 0);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify exactly fourteen destinations are returned
        assertEquals(14, destinations.size());

        // Verify all seven horizontal destinations
        for (int col = 1; col < 8; col++) {
            assertTrue(destinations.contains(new Location(0, col)));
        }

        // Verify all seven vertical destinations
        for (int row = 1; row < 8; row++) {
            assertTrue(destinations.contains(new Location(row, 0)));
        }
    }

    @Test
    void getPseudoLegalDestinationsTC08_RookOnEdge() {
        Board board = new Board(false);
        Location from = new Location(3, 0);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify exactly fourteen destinations are returned
        assertEquals(14, destinations.size());

        // Verify all seven horizontal destinations
        for (int col = 1; col < 8; col++) {
            assertTrue(destinations.contains(new Location(3, col)));
        }

        // Verify all seven vertical destinations
        for (int row = 0; row < 8; row++) {
            if (row != 3) {
                assertTrue(destinations.contains(new Location(row, 0)));
            }
        }
    }

    @Test
    void getPseudoLegalDestinationsTC09_FriendlyPieceBlocksHorizontalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location friendlyLocation = new Location(3, 5);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);
        board.setPiece(friendlyLocation, new Pawn(WHITE));

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify the friendly piece and squares beyond it are excluded
        assertFalse(destinations.contains(friendlyLocation));
        assertFalse(destinations.contains(new Location(3, 6)));
        assertFalse(destinations.contains(new Location(3, 7)));

        // Verify the square before the friendly piece remains available
        assertTrue(destinations.contains(new Location(3, 4)));

        // Verify the remaining destinations are returned
        assertEquals(11, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC10_EnemyPieceBlocksHorizontalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location enemyLocation = new Location(3, 5);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);
        board.setPiece(enemyLocation, new Pawn(BLACK));

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify the enemy piece is included as a capture
        assertTrue(destinations.contains(enemyLocation));

        // Verify squares beyond the enemy piece are excluded
        assertFalse(destinations.contains(new Location(3, 6)));
        assertFalse(destinations.contains(new Location(3, 7)));

        // Verify the square before the enemy piece remains available
        assertTrue(destinations.contains(new Location(3, 4)));

        // Verify eleven destinations are returned
        assertEquals(12, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC11_FriendlyPieceBlocksVerticalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location friendlyLocation = new Location(1, 3);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);
        board.setPiece(friendlyLocation, new Pawn(WHITE));

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify the friendly piece and squares beyond it are excluded
        assertFalse(destinations.contains(friendlyLocation));
        assertFalse(destinations.contains(new Location(0, 3)));

        // Verify the square before the friendly piece remains available
        assertTrue(destinations.contains(new Location(2, 3)));

        // Verify twelve destinations are returned
        assertEquals(12, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC12_EnemyPieceBlocksVerticalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location enemyLocation = new Location(1, 3);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);
        board.setPiece(enemyLocation, new Pawn(BLACK));

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify the enemy piece is included as a capture
        assertTrue(destinations.contains(enemyLocation));

        // Verify squares beyond the enemy piece are excluded
        assertFalse(destinations.contains(new Location(0, 3)));

        // Verify the square before the enemy piece remains available
        assertTrue(destinations.contains(new Location(2, 3)));

        // Verify twelve destinations are returned
        assertEquals(13, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC13_MultipleFriendlyPiecesBlockMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);

        // Place friendly pieces in all four movement directions
        Location right = new Location(3, 5);
        Location left = new Location(3, 1);
        Location above = new Location(1, 3);
        Location below = new Location(5, 3);

        board.setPiece(right, new Pawn(WHITE));
        board.setPiece(left, new Pawn(WHITE));
        board.setPiece(above, new Pawn(WHITE));
        board.setPiece(below, new Pawn(WHITE));

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify all friendly-occupied squares are excluded
        assertFalse(destinations.contains(right));
        assertFalse(destinations.contains(left));
        assertFalse(destinations.contains(above));
        assertFalse(destinations.contains(below));

        // Verify squares beyond each friendly piece are excluded
        assertFalse(destinations.contains(new Location(3, 6)));
        assertFalse(destinations.contains(new Location(3, 0)));
        assertFalse(destinations.contains(new Location(0, 3)));
        assertFalse(destinations.contains(new Location(6, 3)));

        // Verify the four squares before the friendly pieces remain available
        assertEquals(4, destinations.size());
        assertTrue(destinations.contains(new Location(3, 4)));
        assertTrue(destinations.contains(new Location(3, 2)));
        assertTrue(destinations.contains(new Location(2, 3)));
        assertTrue(destinations.contains(new Location(4, 3)));
    }

    @Test
    void getPseudoLegalDestinationsTC14_MultipleEnemyPiecesBlockMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);

        // Place enemy pieces in all four movement directions
        Location right = new Location(3, 5);
        Location left = new Location(3, 1);
        Location above = new Location(1, 3);
        Location below = new Location(5, 3);

        board.setPiece(right, new Pawn(BLACK));
        board.setPiece(left, new Pawn(BLACK));
        board.setPiece(above, new Pawn(BLACK));
        board.setPiece(below, new Pawn(BLACK));

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify all four enemy-occupied squares are included as captures
        assertTrue(destinations.contains(right));
        assertTrue(destinations.contains(left));
        assertTrue(destinations.contains(above));
        assertTrue(destinations.contains(below));

        // Verify squares beyond each enemy piece are excluded
        assertFalse(destinations.contains(new Location(3, 6)));
        assertFalse(destinations.contains(new Location(3, 0)));
        assertFalse(destinations.contains(new Location(0, 3)));
        assertFalse(destinations.contains(new Location(6, 3)));

        // Verify exactly four destinations are returned
        assertEquals(8, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC15_FriendlyPiecesOccupyAllAdjacentSquares() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);

        // Surround the rook with friendly pieces
        board.setPiece(new Location(2, 3), new Pawn(WHITE));
        board.setPiece(new Location(4, 3), new Pawn(WHITE));
        board.setPiece(new Location(3, 2), new Pawn(WHITE));
        board.setPiece(new Location(3, 4), new Pawn(WHITE));

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify movement is blocked in all four directions
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPseudoLegalDestinationsTC16_EnemyPiecesOccupyAllAdjacentSquares() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Rook rook = new Rook(WHITE);
        board.setPiece(from, rook);

        // Surround the rook with enemy pieces
        Location above = new Location(2, 3);
        Location below = new Location(4, 3);
        Location left = new Location(3, 2);
        Location right = new Location(3, 4);

        board.setPiece(above, new Pawn(BLACK));
        board.setPiece(below, new Pawn(BLACK));
        board.setPiece(left, new Pawn(BLACK));
        board.setPiece(right, new Pawn(BLACK));

        List<Location> destinations = rook.getPseudoLegalDestinations(board, from);

        // Verify all four enemy pieces are included as captures
        assertEquals(4, destinations.size());
        assertTrue(destinations.contains(above));
        assertTrue(destinations.contains(below));
        assertTrue(destinations.contains(left));
        assertTrue(destinations.contains(right));
    }
}
