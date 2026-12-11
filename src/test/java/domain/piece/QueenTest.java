package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceColor.BLACK;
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

    @Test
    void getPseudoLegalDestinationsTC04_QueenInCenterOfEmptyBoard() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify exactly 27 destinations are returned
        assertEquals(27, destinations.size());

        // Verify all horizontal destinations
        assertTrue(destinations.contains(new Location(3, 0)));
        assertTrue(destinations.contains(new Location(3, 1)));
        assertTrue(destinations.contains(new Location(3, 2)));
        assertTrue(destinations.contains(new Location(3, 4)));
        assertTrue(destinations.contains(new Location(3, 5)));
        assertTrue(destinations.contains(new Location(3, 6)));
        assertTrue(destinations.contains(new Location(3, 7)));

        // Verify all vertical destinations
        assertTrue(destinations.contains(new Location(0, 3)));
        assertTrue(destinations.contains(new Location(1, 3)));
        assertTrue(destinations.contains(new Location(2, 3)));
        assertTrue(destinations.contains(new Location(4, 3)));
        assertTrue(destinations.contains(new Location(5, 3)));
        assertTrue(destinations.contains(new Location(6, 3)));
        assertTrue(destinations.contains(new Location(7, 3)));

        // Verify all diagonal destinations
        assertTrue(destinations.contains(new Location(0, 0)));
        assertTrue(destinations.contains(new Location(1, 1)));
        assertTrue(destinations.contains(new Location(2, 2)));
        assertTrue(destinations.contains(new Location(4, 4)));
        assertTrue(destinations.contains(new Location(5, 5)));
        assertTrue(destinations.contains(new Location(6, 6)));
        assertTrue(destinations.contains(new Location(7, 7)));

        assertTrue(destinations.contains(new Location(0, 6)));
        assertTrue(destinations.contains(new Location(1, 5)));
        assertTrue(destinations.contains(new Location(2, 4)));
        assertTrue(destinations.contains(new Location(4, 2)));
        assertTrue(destinations.contains(new Location(5, 1)));
        assertTrue(destinations.contains(new Location(6, 0)));
    }

    @Test
    void getPseudoLegalDestinationsTC05_QueenInCornerOfEmptyBoard() {
        Board board = new Board(false);
        Location from = new Location(0, 0);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify exactly 21 destinations are returned
        assertEquals(21, destinations.size());

        // Verify all horizontal destinations
        for (int col = 1; col < 8; col++) {
            assertTrue(destinations.contains(new Location(0, col)));
        }

        // Verify all vertical destinations
        for (int row = 1; row < 8; row++) {
            assertTrue(destinations.contains(new Location(row, 0)));
        }

        // Verify all diagonal destinations
        for (int i = 1; i < 8; i++) {
            assertTrue(destinations.contains(new Location(i, i)));
        }
    }

    @Test
    void getPseudoLegalDestinationsTC06_QueenOnEdgeOfEmptyBoard() {
        Board board = new Board(false);
        Location from = new Location(3, 0);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify exactly 21 destinations are returned
        assertEquals(21, destinations.size());

        // Verify all horizontal destinations
        for (int col = 1; col < 8; col++) {
            assertTrue(destinations.contains(new Location(3, col)));
        }

        // Verify all vertical destinations
        for (int row = 0; row < 8; row++) {
            if (row != 3) {
                assertTrue(destinations.contains(new Location(row, 0)));
            }
        }

        // Verify all diagonal destinations
        assertTrue(destinations.contains(new Location(2, 1)));
        assertTrue(destinations.contains(new Location(1, 2)));
        assertTrue(destinations.contains(new Location(0, 3)));
        assertTrue(destinations.contains(new Location(4, 1)));
        assertTrue(destinations.contains(new Location(5, 2)));
        assertTrue(destinations.contains(new Location(6, 3)));
        assertTrue(destinations.contains(new Location(7, 4)));
    }

    @Test
    void getPseudoLegalDestinationsTC07_FriendlyPieceBlocksHorizontalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location friendlyLocation = new Location(3, 4);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);
        board.setPiece(friendlyLocation, new Pawn(WHITE));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify the friendly-occupied destination is excluded
        assertFalse(destinations.contains(friendlyLocation));

        // Verify squares beyond the friendly piece are excluded
        assertFalse(destinations.contains(new Location(3, 5)));
        assertFalse(destinations.contains(new Location(3, 6)));
        assertFalse(destinations.contains(new Location(3, 7)));
    }

    @Test
    void getPseudoLegalDestinationsTC08_EnemyPieceBlocksHorizontalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location enemyLocation = new Location(3, 4);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);
        board.setPiece(enemyLocation, new Pawn(BLACK));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify the enemy-occupied destination is included as a capture
        assertTrue(destinations.contains(enemyLocation));

        // Verify squares beyond the enemy piece are excluded
        assertFalse(destinations.contains(new Location(3, 5)));
        assertFalse(destinations.contains(new Location(3, 6)));
        assertFalse(destinations.contains(new Location(3, 7)));
    }

    @Test
    void getPseudoLegalDestinationsTC09_FriendlyPieceBlocksVerticalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location friendlyLocation = new Location(2, 3);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);
        board.setPiece(friendlyLocation, new Pawn(WHITE));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify the friendly-occupied destination is excluded
        assertFalse(destinations.contains(friendlyLocation));

        // Verify squares beyond the friendly piece are excluded
        assertFalse(destinations.contains(new Location(1, 3)));
        assertFalse(destinations.contains(new Location(0, 3)));
    }

    @Test
    void getPseudoLegalDestinationsTC10_EnemyPieceBlocksVerticalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location enemyLocation = new Location(2, 3);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);
        board.setPiece(enemyLocation, new Pawn(BLACK));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify the enemy-occupied destination is included as a capture
        assertTrue(destinations.contains(enemyLocation));

        // Verify squares beyond the enemy piece are excluded
        assertFalse(destinations.contains(new Location(1, 3)));
        assertFalse(destinations.contains(new Location(0, 3)));
    }

    @Test
    void getPseudoLegalDestinationsTC11_FriendlyPieceBlocksDiagonalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location friendlyLocation = new Location(2, 4);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);
        board.setPiece(friendlyLocation, new Pawn(WHITE));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify the friendly-occupied destination is excluded
        assertFalse(destinations.contains(friendlyLocation));

        // Verify squares beyond the friendly piece are excluded
        assertFalse(destinations.contains(new Location(1, 5)));
        assertFalse(destinations.contains(new Location(0, 6)));
    }

    @Test
    void getPseudoLegalDestinationsTC12_EnemyPieceBlocksDiagonalMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location enemyLocation = new Location(2, 4);

        Queen queen = new Queen(WHITE);
        board.setPiece(from, queen);
        board.setPiece(enemyLocation, new Pawn(BLACK));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify the enemy-occupied destination is included as a capture
        assertTrue(destinations.contains(enemyLocation));

        // Verify squares beyond the enemy piece are excluded
        assertFalse(destinations.contains(new Location(1, 5)));
        assertFalse(destinations.contains(new Location(0, 6)));
    }

    @Test
    void getPseudoLegalDestinationsTC13_MultipleFriendlyPiecesBlockMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Queen queen = new Queen(WHITE);

        // Place friendly pieces along multiple movement directions
        Location friendly1 = new Location(3, 5);
        Location friendly2 = new Location(1, 3);
        Location friendly3 = new Location(1, 1);

        board.setPiece(from, queen);
        board.setPiece(friendly1, new Pawn(WHITE));
        board.setPiece(friendly2, new Pawn(WHITE));
        board.setPiece(friendly3, new Pawn(WHITE));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify all three friendly-occupied destinations are excluded
        assertFalse(destinations.contains(friendly1));
        assertFalse(destinations.contains(friendly2));
        assertFalse(destinations.contains(friendly3));

        // Verify squares beyond the friendly pieces are excluded
        assertFalse(destinations.contains(new Location(3, 6)));
        assertFalse(destinations.contains(new Location(3, 7)));
        assertFalse(destinations.contains(new Location(0, 3)));
        assertFalse(destinations.contains(new Location(0, 0)));
    }

    @Test
    void getPseudoLegalDestinationsTC14_MultipleEnemyPiecesBlockMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Queen queen = new Queen(WHITE);

        // Place enemy pieces along multiple movement directions
        Location enemy1 = new Location(3, 5);
        Location enemy2 = new Location(1, 3);
        Location enemy3 = new Location(1, 1);

        board.setPiece(from, queen);
        board.setPiece(enemy1, new Pawn(BLACK));
        board.setPiece(enemy2, new Pawn(BLACK));
        board.setPiece(enemy3, new Pawn(BLACK));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify all three enemy-occupied destinations are included as captures
        assertTrue(destinations.contains(enemy1));
        assertTrue(destinations.contains(enemy2));
        assertTrue(destinations.contains(enemy3));

        // Verify squares beyond the enemy pieces are excluded
        assertFalse(destinations.contains(new Location(3, 6)));
        assertFalse(destinations.contains(new Location(3, 7)));
        assertFalse(destinations.contains(new Location(0, 3)));
        assertFalse(destinations.contains(new Location(0, 0)));
    }

    @Test
    void getPseudoLegalDestinationsTC15_QueenHasNoAvailableDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Queen queen = new Queen(WHITE);

        // Place friendly pieces on all eight adjacent squares
        board.setPiece(from, queen);

        board.setPiece(new Location(2, 3), new Pawn(WHITE));
        board.setPiece(new Location(4, 3), new Pawn(WHITE));
        board.setPiece(new Location(3, 2), new Pawn(WHITE));
        board.setPiece(new Location(3, 4), new Pawn(WHITE));
        board.setPiece(new Location(2, 2), new Pawn(WHITE));
        board.setPiece(new Location(2, 4), new Pawn(WHITE));
        board.setPiece(new Location(4, 2), new Pawn(WHITE));
        board.setPiece(new Location(4, 4), new Pawn(WHITE));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify no destinations are returned
        assertEquals(0, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC16_QueenCanCaptureInAllEightDirections() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Queen queen = new Queen(WHITE);

        // Place enemy pieces on all eight adjacent squares
        Location enemy1 = new Location(2, 3);
        Location enemy2 = new Location(4, 3);
        Location enemy3 = new Location(3, 2);
        Location enemy4 = new Location(3, 4);
        Location enemy5 = new Location(2, 2);
        Location enemy6 = new Location(2, 4);
        Location enemy7 = new Location(4, 2);
        Location enemy8 = new Location(4, 4);

        board.setPiece(from, queen);
        board.setPiece(enemy1, new Pawn(BLACK));
        board.setPiece(enemy2, new Pawn(BLACK));
        board.setPiece(enemy3, new Pawn(BLACK));
        board.setPiece(enemy4, new Pawn(BLACK));
        board.setPiece(enemy5, new Pawn(BLACK));
        board.setPiece(enemy6, new Pawn(BLACK));
        board.setPiece(enemy7, new Pawn(BLACK));
        board.setPiece(enemy8, new Pawn(BLACK));

        List<Location> destinations = queen.getPseudoLegalDestinations(board, from);

        // Verify exactly eight destinations are returned
        assertEquals(8, destinations.size());

        // Verify all eight enemy-occupied destinations are included
        assertTrue(destinations.contains(enemy1));
        assertTrue(destinations.contains(enemy2));
        assertTrue(destinations.contains(enemy3));
        assertTrue(destinations.contains(enemy4));
        assertTrue(destinations.contains(enemy5));
        assertTrue(destinations.contains(enemy6));
        assertTrue(destinations.contains(enemy7));
        assertTrue(destinations.contains(enemy8));
    }
}
