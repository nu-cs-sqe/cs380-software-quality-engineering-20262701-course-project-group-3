package domain.piece;

import domain.Board;
import domain.Location;
import org.junit.jupiter.api.Test;
import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class KnightTest {

    @Test
    void getPseudoLegalDestinationsTC01_WhiteKnightAtB1() {
        Board board = new Board(true);
        Location from = new Location(7, 1);

        Knight knight = (Knight) board.getPiece(from).orElse(null);

        assertNotNull(knight);
        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to a3 and c3
        assertTrue(destinations.contains(new Location(5, 0)));
        assertTrue(destinations.contains(new Location(5, 2)));
    }

    @Test
    void getPseudoLegalDestinationsTC02_WhiteKnightAtG1() {
        Board board = new Board(true);
        Location from = new Location(7, 6);

        Knight knight = (Knight) board.getPiece(from).orElse(null);

        assertNotNull(knight);
        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to f3 and h3
        assertTrue(destinations.contains(new Location(5, 5)));
        assertTrue(destinations.contains(new Location(5, 7)));
    }

    @Test
    void getPseudoLegalDestinationsTC03_BlackKnightAtB8() {
        Board board = new Board(true);
        Location from = new Location(0, 1);

        Knight knight = (Knight) board.getPiece(from).orElse(null);

        assertNotNull(knight);
        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to a6 and c6
        assertTrue(destinations.contains(new Location(2, 0)));
        assertTrue(destinations.contains(new Location(2, 2)));
    }

    @Test
    void getPseudoLegalDestinationsTC04_BlackKnightAtG8() {
        Board board = new Board(true);
        Location from = new Location(0, 6);

        Knight knight = (Knight) board.getPiece(from).orElse(null);

        assertNotNull(knight);
        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to f6 and h6
        assertTrue(destinations.contains(new Location(2, 5)));
        assertTrue(destinations.contains(new Location(2, 7)));
    }

    @Test
    void getPseudoLegalDestinationsTC05_KnightInCenterOfEmptyBoard() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Knight knight = new Knight(WHITE);
        board.setPiece(from, knight);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly eight destinations are returned
        assertEquals(8, destinations.size());

        // Verify all eight valid destinations
        assertTrue(destinations.contains(new Location(5, 4)));
        assertTrue(destinations.contains(new Location(5, 2)));
        assertTrue(destinations.contains(new Location(4, 1)));
        assertTrue(destinations.contains(new Location(2, 1)));
        assertTrue(destinations.contains(new Location(1, 2)));
        assertTrue(destinations.contains(new Location(1, 4)));
        assertTrue(destinations.contains(new Location(4, 5)));
        assertTrue(destinations.contains(new Location(2, 5)));
    }

    @Test
    void getPseudoLegalDestinationsTC06_KnightInCorner() {
        Board board = new Board(false);
        Location from = new Location(0, 0);

        Knight knight = new Knight(WHITE);
        board.setPiece(from, knight);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly two destinations are returned
        assertEquals(2, destinations.size());

        // Verify the knight can move to b6 and c7
        assertTrue(destinations.contains(new Location(2, 1)));
        assertTrue(destinations.contains(new Location(1, 2)));
    }

    @Test
    void getPseudoLegalDestinationsTC07_KnightOnEdge() {
        Board board = new Board(false);
        Location from = new Location(3, 0);

        Knight knight = new Knight(WHITE);
        board.setPiece(from, knight);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify exactly four destinations are returned
        assertEquals(4, destinations.size());

        // Verify all four valid destinations
        assertTrue(destinations.contains(new Location(1, 1)));
        assertTrue(destinations.contains(new Location(2, 2)));
        assertTrue(destinations.contains(new Location(4, 2)));
        assertTrue(destinations.contains(new Location(5, 1)));
    }

    @Test
    void getPseudoLegalDestinationsTC08_FriendlyPieceOccupiesDestination() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location friendlyPieceLocation = new Location(1, 2);

        Knight knight = new Knight(WHITE);
        Pawn friendlyPawn = new Pawn(WHITE);

        board.setPiece(from, knight);
        board.setPiece(friendlyPieceLocation, friendlyPawn);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify the friendly-occupied destination is excluded
        assertFalse(destinations.contains(friendlyPieceLocation));

        // Verify the remaining seven destinations are returned
        assertEquals(7, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC09_EnemyPieceOccupiesDestination() {
        Board board = new Board(false);
        Location from = new Location(3, 3);
        Location enemyPieceLocation = new Location(1, 2);

        Knight knight = new Knight(WHITE);
        Pawn enemyPawn = new Pawn(BLACK);

        board.setPiece(from, knight);
        board.setPiece(enemyPieceLocation, enemyPawn);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify the enemy-occupied destination is included
        assertTrue(destinations.contains(enemyPieceLocation));

        // Verify all eight destinations are returned, including the capture
        assertEquals(8, destinations.size());
    }

    @Test
    void getPseudoLegalDestinationsTC10_AdjacentPiecesDoNotBlockMovement() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Knight knight = new Knight(WHITE);
        board.setPiece(from, knight);

        // Surround the knight with friendly and enemy pieces
        board.setPiece(new Location(2, 3), new Pawn(WHITE));
        board.setPiece(new Location(4, 3), new Pawn(BLACK));
        board.setPiece(new Location(3, 2), new Pawn(WHITE));
        board.setPiece(new Location(3, 4), new Pawn(BLACK));
        board.setPiece(new Location(2, 2), new Pawn(WHITE));
        board.setPiece(new Location(2, 4), new Pawn(BLACK));
        board.setPiece(new Location(4, 2), new Pawn(WHITE));
        board.setPiece(new Location(4, 4), new Pawn(BLACK));

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify all eight destinations remain available
        assertEquals(8, destinations.size());

        assertTrue(destinations.contains(new Location(5, 4)));
        assertTrue(destinations.contains(new Location(5, 2)));
        assertTrue(destinations.contains(new Location(4, 1)));
        assertTrue(destinations.contains(new Location(2, 1)));
        assertTrue(destinations.contains(new Location(1, 2)));
        assertTrue(destinations.contains(new Location(1, 4)));
        assertTrue(destinations.contains(new Location(4, 5)));
        assertTrue(destinations.contains(new Location(2, 5)));
    }

    @Test
    void getPseudoLegalDestinationsTC11_MultipleFriendlyPiecesOccupyDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Knight knight = new Knight(WHITE);

        // Place friendly pieces on three valid destinations
        Location friendly1 = new Location(5, 4);
        Location friendly2 = new Location(5, 2);
        Location friendly3 = new Location(4, 1);

        board.setPiece(from, knight);
        board.setPiece(friendly1, new Pawn(WHITE));
        board.setPiece(friendly2, new Pawn(WHITE));
        board.setPiece(friendly3, new Pawn(WHITE));

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify all three friendly-occupied destinations are excluded
        assertFalse(destinations.contains(friendly1));
        assertFalse(destinations.contains(friendly2));
        assertFalse(destinations.contains(friendly3));

        // Verify the remaining five destinations are included
        assertEquals(5, destinations.size());

        assertTrue(destinations.contains(new Location(2, 1)));
        assertTrue(destinations.contains(new Location(1, 2)));
        assertTrue(destinations.contains(new Location(1, 4)));
        assertTrue(destinations.contains(new Location(4, 5)));
        assertTrue(destinations.contains(new Location(2, 5)));
    }

    @Test
    void getPseudoLegalDestinationsTC12_MultipleEnemyPiecesOccupyDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Knight knight = new Knight(WHITE);

        // Place friendly pieces on three valid destinations
        Location enemy1 = new Location(5, 4);
        Location enemy2 = new Location(5, 2);
        Location enemy3 = new Location(4, 1);

        board.setPiece(from, knight);
        board.setPiece(enemy1, new Pawn(BLACK));
        board.setPiece(enemy2, new Pawn(BLACK));
        board.setPiece(enemy3, new Pawn(BLACK));

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

        // Verify all three friendly-occupied destinations are included
        assertTrue(destinations.contains(enemy1));
        assertTrue(destinations.contains(enemy2));
        assertTrue(destinations.contains(enemy3));

        // Verify the remaining five destinations are included
        assertEquals(8, destinations.size());

        assertTrue(destinations.contains(new Location(2, 1)));
        assertTrue(destinations.contains(new Location(1, 2)));
        assertTrue(destinations.contains(new Location(1, 4)));
        assertTrue(destinations.contains(new Location(4, 5)));
        assertTrue(destinations.contains(new Location(2, 5)));
    }

    @Test
    void getPseudoLegalDestinationsTC13_MultipleFriendlyPiecesOccupyAllDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Knight knight = new Knight(WHITE);

        // Place friendly pieces on eight valid destinations
        Location friendly1 = new Location(5, 4);
        Location friendly2 = new Location(5, 2);
        Location friendly3 = new Location(4, 1);
        Location friendly4 = new Location(2, 1);
        Location friendly5 = new Location(1, 2);
        Location friendly6 = new Location(1, 4);
        Location friendly7 = new Location(4, 5);
        Location friendly8 = new Location(2, 5);

        board.setPiece(from, knight);
        board.setPiece(friendly1, new Pawn(WHITE));
        board.setPiece(friendly2, new Pawn(WHITE));
        board.setPiece(friendly3, new Pawn(WHITE));
        board.setPiece(friendly4, new Pawn(WHITE));
        board.setPiece(friendly5, new Pawn(WHITE));
        board.setPiece(friendly6, new Pawn(WHITE));
        board.setPiece(friendly7, new Pawn(WHITE));
        board.setPiece(friendly8, new Pawn(WHITE));

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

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
    void getPseudoLegalDestinationsTC14_MultipleEnemyPiecesOccupyAllDestinations() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Knight knight = new Knight(WHITE);

        // Place friendly pieces on eight valid destinations
        Location enemy1 = new Location(5, 4);
        Location enemy2 = new Location(5, 2);
        Location enemy3 = new Location(4, 1);
        Location enemy4 = new Location(2, 1);
        Location enemy5 = new Location(1, 2);
        Location enemy6 = new Location(1, 4);
        Location enemy7 = new Location(4, 5);
        Location enemy8 = new Location(2, 5);

        board.setPiece(from, knight);
        board.setPiece(enemy1, new Pawn(BLACK));
        board.setPiece(enemy2, new Pawn(BLACK));
        board.setPiece(enemy3, new Pawn(BLACK));
        board.setPiece(enemy4, new Pawn(BLACK));
        board.setPiece(enemy5, new Pawn(BLACK));
        board.setPiece(enemy6, new Pawn(BLACK));
        board.setPiece(enemy7, new Pawn(BLACK));
        board.setPiece(enemy8, new Pawn(BLACK));

        List<Location> destinations = knight.getPseudoLegalDestinations(board, from);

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
    void getPseudoLegalDestinationsTC15_BoardRemainsUnchanged() {
        Board board = new Board(false);
        Location from = new Location(3, 3);

        Knight knight = new Knight(WHITE);
        board.setPiece(from, knight);

        // Add pieces to make the board state more meaningful
        board.setPiece(new Location(1, 2), new Pawn(WHITE));
        board.setPiece(new Location(5, 5), new Pawn(BLACK));

        // Capture the board state before calling the method
        Piece[][] before = board.getSnapshot();

        knight.getPseudoLegalDestinations(board, from);

        // Capture the board state after calling the method
        Piece[][] after = board.getSnapshot();

        // Verify that every row of the board remains unchanged
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }
}
