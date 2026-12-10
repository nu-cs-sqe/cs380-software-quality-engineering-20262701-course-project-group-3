package domain;

import domain.piece.*;
import domain.state.Move;
import domain.state.MoveType;
import domain.state.RookMovement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {

    @Test
    void BoardTC01_Initialization() {
        Board board = new Board(true);
        Piece[][] snapshot = board.getSnapshot();

        // Verify board dimensions
        assertEquals(8, snapshot.length);

        for (Piece[] row : snapshot) {
            assertEquals(8, row.length);
        }

        // Verify Black's pawns
        for (int col = 0; col < 8; col++) {
            assertInstanceOf(Pawn.class, snapshot[1][col]);
            assertEquals(BLACK, snapshot[1][col].getColor());
        }

        // Verify White's pawns
        for (int col = 0; col < 8; col++) {
            assertInstanceOf(Pawn.class, snapshot[6][col]);
            assertEquals(WHITE, snapshot[6][col].getColor());
        }

        // Verify Black's back rank
        assertInstanceOf(Rook.class, snapshot[0][0]);
        assertInstanceOf(Knight.class, snapshot[0][1]);
        assertInstanceOf(Bishop.class, snapshot[0][2]);
        assertInstanceOf(Queen.class, snapshot[0][3]);
        assertInstanceOf(King.class, snapshot[0][4]);
        assertInstanceOf(Bishop.class, snapshot[0][5]);
        assertInstanceOf(Knight.class, snapshot[0][6]);
        assertInstanceOf(Rook.class, snapshot[0][7]);

        // Verify White's back rank
        assertInstanceOf(Rook.class, snapshot[7][0]);
        assertInstanceOf(Knight.class, snapshot[7][1]);
        assertInstanceOf(Bishop.class, snapshot[7][2]);
        assertInstanceOf(Queen.class, snapshot[7][3]);
        assertInstanceOf(King.class, snapshot[7][4]);
        assertInstanceOf(Bishop.class, snapshot[7][5]);
        assertInstanceOf(Knight.class, snapshot[7][6]);
        assertInstanceOf(Rook.class, snapshot[7][7]);

        // Verify back-rank colors
        for (int col = 0; col < 8; col++) {
            assertEquals(BLACK, snapshot[0][col].getColor());
            assertEquals(WHITE, snapshot[7][col].getColor());
        }

        // Verify all remaining squares are empty
        for (int row = 2; row <= 5; row++) {
            for (int col = 0; col < 8; col++) {
                assertNull(snapshot[row][col]);
            }
        }
    }

    @Test
    void BoardTC02_EmptyInitialization() {
        Board board = new Board(false);
        Piece[][] snapshot = board.getSnapshot();

        // Verify board dimensions
        assertEquals(8, snapshot.length);

        for (Piece[] row : snapshot) {
            assertEquals(8, row.length);
        }

        // Verify every square is empty
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertNull(snapshot[row][col],
                        "Expected square at (" + row + ", " + col + ") to be empty");
            }
        }
    }

    @Test
    void setPieceTC01_InCenter() {
        Board board = new Board(false);
        Location location = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);

        board.setPiece(location, pawn);

        Piece[][] snapshot = board.getSnapshot();

        assertInstanceOf(Pawn.class, snapshot[4][4]);
        assertEquals(WHITE, snapshot[4][4].getColor());
    }

    @Test
    void setPieceTC02_AtCorner() {
        Board board = new Board(false);
        Location location = new Location(0, 0);
        Rook rook = new Rook(WHITE);

        board.setPiece(location, rook);

        Piece[][] snapshot = board.getSnapshot();

        assertInstanceOf(Rook.class, snapshot[0][0]);
        assertEquals(WHITE, snapshot[0][0].getColor());
    }

    @Test
    void setPieceTC03_AtOppositeCorner() {
        Board board = new Board(false);
        Location location = new Location(7, 7);
        Knight knight = new Knight(BLACK);

        board.setPiece(location, knight);

        Piece[][] snapshot = board.getSnapshot();

        assertInstanceOf(Knight.class, snapshot[7][7]);
        assertEquals(BLACK, snapshot[7][7].getColor());
    }

    @Test
    void setPieceTC04_replaceExistingPiece() {
        Board board = new Board(false);
        Location location = new Location(4, 4);

        Pawn firstPiece = new Pawn(WHITE);
        Rook secondPiece = new Rook(BLACK);

        board.setPiece(location, firstPiece);
        board.setPiece(location, secondPiece);

        Piece[][] snapshot = board.getSnapshot();

        assertInstanceOf(Rook.class, snapshot[4][4]);
        assertEquals(BLACK, snapshot[4][4].getColor());
    }

    @Test
    void getPieceTC01_RetrieveExistingPiece() {
        Board board = new Board(false);
        Location location = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);

        board.setPiece(location, pawn);

        Piece retrievedPiece = board.getPiece(location).orElse(null);

        assertInstanceOf(Pawn.class, retrievedPiece);
        assertEquals(WHITE, retrievedPiece.getColor());
    }

    @Test
    void getPieceTC02_RetrieveEmptySquare() {
        Board board = new Board(false);
        Location location = new Location(4, 4);

        Piece retrievedPiece = board.getPiece(location).orElse(null);

        assertNull(retrievedPiece);
    }

    @Test
    void getPieceTC03_RetrieveCornerPiece() {
        Board board = new Board(false);
        Location location = new Location(0, 0);
        Rook rook = new Rook(WHITE);

        board.setPiece(location, rook);

        Piece retrievedPiece = board.getPiece(location).orElse(null);

        assertInstanceOf(Rook.class, retrievedPiece);
        assertEquals(WHITE, retrievedPiece.getColor());
    }

    @Test
    void getPieceTC04_RetrieveOppositeCornerPiece() {
        Board board = new Board(false);
        Location location = new Location(7, 7);
        Knight knight = new Knight(BLACK);

        board.setPiece(location, knight);

        Piece retrievedPiece = board.getPiece(location).orElse(null);

        assertInstanceOf(Knight.class, retrievedPiece);
        assertEquals(BLACK, retrievedPiece.getColor());
    }

    @Test
    void getPieceTC05_RetrievePieceAfterReplacement() {
        Board board = new Board(false);
        Location location = new Location(4, 4);

        Pawn firstPiece = new Pawn(WHITE);
        Rook secondPiece = new Rook(BLACK);

        board.setPiece(location, firstPiece);
        board.setPiece(location, secondPiece);

        Piece retrievedPiece = board.getPiece(location).orElse(null);

        assertInstanceOf(Rook.class, retrievedPiece);
        assertEquals(BLACK, retrievedPiece.getColor());
    }

    @Test
    void getSnapshotTC01_StandardBoard() {
        Board board = new Board(true);

        Piece[][] snapshot = board.getSnapshot();

        // Verify board dimensions
        assertEquals(8, snapshot.length);

        for (Piece[] row : snapshot) {
            assertEquals(8, row.length);
        }

        // Verify Black's pawns
        for (int col = 0; col < 8; col++) {
            assertInstanceOf(Pawn.class, snapshot[1][col]);
            assertEquals(BLACK, snapshot[1][col].getColor());
        }

        // Verify White's pawns
        for (int col = 0; col < 8; col++) {
            assertInstanceOf(Pawn.class, snapshot[6][col]);
            assertEquals(WHITE, snapshot[6][col].getColor());
        }

        // Verify Black's back rank
        assertInstanceOf(Rook.class, snapshot[0][0]);
        assertInstanceOf(Knight.class, snapshot[0][1]);
        assertInstanceOf(Bishop.class, snapshot[0][2]);
        assertInstanceOf(Queen.class, snapshot[0][3]);
        assertInstanceOf(King.class, snapshot[0][4]);
        assertInstanceOf(Bishop.class, snapshot[0][5]);
        assertInstanceOf(Knight.class, snapshot[0][6]);
        assertInstanceOf(Rook.class, snapshot[0][7]);

        // Verify White's back rank
        assertInstanceOf(Rook.class, snapshot[7][0]);
        assertInstanceOf(Knight.class, snapshot[7][1]);
        assertInstanceOf(Bishop.class, snapshot[7][2]);
        assertInstanceOf(Queen.class, snapshot[7][3]);
        assertInstanceOf(King.class, snapshot[7][4]);
        assertInstanceOf(Bishop.class, snapshot[7][5]);
        assertInstanceOf(Knight.class, snapshot[7][6]);
        assertInstanceOf(Rook.class, snapshot[7][7]);

        // Verify back-rank colors
        for (int col = 0; col < 8; col++) {
            assertEquals(BLACK, snapshot[0][col].getColor());
            assertEquals(WHITE, snapshot[7][col].getColor());
        }

        // Verify all remaining squares are empty
        for (int row = 2; row <= 5; row++) {
            for (int col = 0; col < 8; col++) {
                assertNull(snapshot[row][col]);
            }
        }
    }

    @Test
    void getSnapshotTC02_EmptyBoard() {
        Board board = new Board(false);

        Piece[][] snapshot = board.getSnapshot();

        // Verify board dimensions
        assertEquals(8, snapshot.length);

        for (Piece[] row : snapshot) {
            assertEquals(8, row.length);
        }

        // Verify every square is empty
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertNull(snapshot[row][col],
                        "Expected square at (" + row + ", " + col + ") to be empty");
            }
        }
    }

    @Test
    void getSnapshotTC03_SnapshotIndependence() {
        Board board = new Board(false);
        Location location = new Location(4, 4);

        Pawn pawn = new Pawn(WHITE);
        board.setPiece(location, pawn);

        // Get a snapshot and modify the returned array
        Piece[][] snapshot = board.getSnapshot();
        snapshot[4][4] = new Rook(BLACK);

        // Verify the original board remains unchanged
        Piece originalPiece = board.getPiece(location).orElse(null);

        assertInstanceOf(Pawn.class, originalPiece);
        assertEquals(WHITE, originalPiece.getColor());
    }

    @Test
    void getSnapshotTC04_SnapshotPieceIndependence() {
        Board board = new Board(false);
        Location location = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);

        board.setPiece(location, pawn);

        // Get a snapshot of the board
        Piece[][] snapshot = board.getSnapshot();

        // Verify the snapshot contains a copy, not the original object
        Piece snapshotPiece = snapshot[4][4];
        Piece originalPiece = board.getPiece(location).orElse(null);

        assertNotSame(originalPiece, snapshotPiece);
        assertInstanceOf(Pawn.class, snapshotPiece);
        assertEquals(WHITE, snapshotPiece.getColor());
    }

    @Test
    void attackedByPawnTC01_WhitePawnAttacksDiagonally() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // White pawns attack toward decreasing row indices
        board.setPiece(new Location(5, 3), new Pawn(WHITE));

        assertTrue(board.attackedByPawn(target, WHITE));
    }

    @Test
    void attackedByPawnTC02_WhitePawnDoesNotAttackForward() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a white pawn directly below the target
        board.setPiece(new Location(5, 4), new Pawn(WHITE));

        assertFalse(board.attackedByPawn(target, WHITE));
    }

    @Test
    void attackedByPawnTC03_BlackPawnAttacksDiagonally() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Black pawns attack toward increasing row indices
        board.setPiece(new Location(3, 3), new Pawn(BLACK));

        assertTrue(board.attackedByPawn(target, BLACK));
    }

    @Test
    void attackedByPawnTC04_BlackPawnDoesNotAttackForward() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a black pawn directly above the target
        board.setPiece(new Location(3, 4), new Pawn(BLACK));

        assertFalse(board.attackedByPawn(target, BLACK));
    }

    @Test
    void attackedByKnightTC01_WhiteKnightAttacksTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(3, 3);

        // Place a White knight at a valid L-shaped position
        board.setPiece(new Location(1, 2), new Knight(WHITE));

        assertTrue(board.attackedByKnight(target, WHITE));
    }

    @Test
    void attackedByKnightTC02_WhiteKnightDoesNotAttackTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(3, 3);

        // Place a White knight at a position that is not L-shaped
        board.setPiece(new Location(1, 1), new Knight(WHITE));

        assertFalse(board.attackedByKnight(target, WHITE));
    }

    @Test
    void attackedByKnightTC03_BlackKnightAttacksTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(3, 3);

        // Place a Black knight at a valid L-shaped position
        board.setPiece(new Location(5, 4), new Knight(BLACK));

        assertTrue(board.attackedByKnight(target, BLACK));
    }

    @Test
    void attackedByKnightTC04_BlackKnightDoesNotAttackTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(3, 3);

        // Place a Black knight at a position that is not L-shaped
        board.setPiece(new Location(5, 5), new Knight(BLACK));

        assertFalse(board.attackedByKnight(target, BLACK));
    }

    @Test
    void attackedByKingTC01_WhiteKingAttacksAdjacentSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a white king diagonally adjacent to the target
        board.setPiece(new Location(3, 3), new King(WHITE));

        assertTrue(board.attackedByKing(target, WHITE));
    }

    @Test
    void attackedByKingTC02_WhiteKingDoesNotAttackDistantSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a white king two squares away from the target
        board.setPiece(new Location(2, 4), new King(WHITE));

        assertFalse(board.attackedByKing(target, WHITE));
    }

    @Test
    void attackedByKingTC03_BlackKingAttacksAdjacentSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a black king diagonally adjacent to the target
        board.setPiece(new Location(5, 5), new King(BLACK));

        assertTrue(board.attackedByKing(target, BLACK));
    }

    @Test
    void attackedByKingTC04_BlackKingDoesNotAttackDistantSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a black king two squares away from the target
        board.setPiece(new Location(6, 4), new King(BLACK));

        assertFalse(board.attackedByKing(target, BLACK));
    }

    @Test
    void attackedByQueenTC01_WhiteQueenAttacksTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a white queen along a horizontal path (same row 4)
        board.setPiece(new Location(4, 1), new Queen(WHITE));

        assertTrue(board.attackedByQueen(target, WHITE));
    }

    @Test
    void attackedByQueenTC02_WhiteQueenDoesNotAttackTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a white queen that is not horizontally, vertically, or diagonally aligned
        board.setPiece(new Location(2, 1), new Queen(WHITE));

        assertFalse(board.attackedByQueen(target, WHITE));
    }

    @Test
    void attackedByQueenTC03_BlackQueenAttacksTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a black queen along a diagonal path
        board.setPiece(new Location(2, 2), new Queen(BLACK));

        assertTrue(board.attackedByQueen(target, BLACK));
    }

    @Test
    void attackedByQueenTC04_BlackQueenDoesNotAttackTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a black queen that is not horizontally, vertically, or diagonally aligned
        board.setPiece(new Location(1, 2), new Queen(BLACK));

        assertFalse(board.attackedByQueen(target, BLACK));
    }

    @Test
    void attackedByBishopTC01_WhiteBishopAttacksDiagonally() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a white bishop diagonally from the target
        board.setPiece(new Location(6, 2), new Bishop(WHITE));

        assertTrue(board.attackedByBishop(target, WHITE));
    }

    @Test
    void attackedByBishopTC02_WhiteBishopDoesNotAttackTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a white bishop that is not diagonally aligned
        board.setPiece(new Location(6, 3), new Bishop(WHITE));

        assertFalse(board.attackedByBishop(target, WHITE));
    }

    @Test
    void attackedByBishopTC03_BlackBishopAttacksDiagonally() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a black bishop diagonally from the target
        board.setPiece(new Location(2, 6), new Bishop(BLACK));

        assertTrue(board.attackedByBishop(target, BLACK));
    }

    @Test
    void attackedByBishopTC04_BlackBishopDoesNotAttackTargetSquare() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a black bishop that is not diagonally aligned
        board.setPiece(new Location(2, 5), new Bishop(BLACK));

        assertFalse(board.attackedByBishop(target, BLACK));
    }

    @Test
    void attackedByRookTC01_WhiteRookAttacksHorizontally() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a White rook on the same row as the target
        board.setPiece(new Location(4, 1), new Rook(WHITE));

        assertTrue(board.attackedByRook(target, WHITE));
    }

    @Test
    void attackedByRookTC02_WhiteRookDoesNotAttackDiagonally() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a White rook diagonally from the target
        board.setPiece(new Location(2, 2), new Rook(WHITE));

        assertFalse(board.attackedByRook(target, WHITE));
    }

    @Test
    void attackedByRookTC03_BlackRookAttacksVertically() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a Black rook on the same column as the target
        board.setPiece(new Location(1, 4), new Rook(BLACK));

        assertTrue(board.attackedByRook(target, BLACK));
    }

    @Test
    void attackedByRookTC04_BlackRookDoesNotAttackDiagonally() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a Black rook diagonally from the target
        board.setPiece(new Location(6, 6), new Rook(BLACK));

        assertFalse(board.attackedByRook(target, BLACK));
    }

    @Test
    void isSquareAttackedTC01_SingleAttackingPiece() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place a white pawn diagonally below the target (row 5 -> row 4)
        board.setPiece(new Location(5, 3), new Pawn(WHITE));

        // Verify the target square is attacked
        assertTrue(board.isSquareAttacked(target, WHITE));
    }

    @Test
    void isSquareAttackedTC02_MultipleAttackingPieces() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place multiple white pieces that attack the target
        board.setPiece(new Location(5, 3), new Pawn(WHITE));
        board.setPiece(new Location(5, 5), new Pawn(WHITE));
        board.setPiece(new Location(2, 3), new Knight(WHITE));

        // Verify the target square is attacked
        assertTrue(board.isSquareAttacked(target, WHITE));
    }

    @Test
    void isSquareAttackedTC03_NoAttackingPieces() {
        Board board = new Board(false);
        Location target = new Location(4, 4);

        // Place white pieces that do not attack the target
        board.setPiece(new Location(5, 4), new Pawn(WHITE));
        board.setPiece(new Location(1, 1), new Knight(WHITE));

        // Verify the target square is not attacked
        assertFalse(board.isSquareAttacked(target, WHITE));
    }

    @Test
    void findKingTC01_WhiteKingExistsOnBoard() {
        Board board = new Board(false);
        Location kingLocation = new Location(7, 4);

        board.setPiece(kingLocation, new King(WHITE));

        Optional<Location> result = board.findKing(WHITE);

        // Verify the white king's location is returned
        assertTrue(result.isPresent());
        assertEquals(kingLocation, result.get());
    }

    @Test
    void findKingTC02_BlackKingExistsOnBoard() {
        Board board = new Board(false);
        Location kingLocation = new Location(0, 4);

        board.setPiece(kingLocation, new King(BLACK));

        Optional<Location> result = board.findKing(BLACK);

        // Verify the black king's location is returned
        assertTrue(result.isPresent());
        assertEquals(kingLocation, result.get());
    }

    @Test
    void findKingTC03_WhiteKingDoesNotExistOnBoard() {
        Board board = new Board(false);

        // Place a black king but no white king
        board.setPiece(new Location(0, 4), new King(BLACK));

        Optional<Location> result = board.findKing(WHITE);

        // Verify an empty Optional is returned
        assertTrue(result.isEmpty());
    }

    @Test
    void findKingTC04_BlackKingDoesNotExistOnBoard() {
        Board board = new Board(false);

        // Place a white king but no black king
        board.setPiece(new Location(7, 4), new King(WHITE));

        Optional<Location> result = board.findKing(BLACK);

        // Verify an empty Optional is returned
        assertTrue(result.isEmpty());
    }

    @Test
    void isKingAttackedTC01_WhiteKingIsAttacked() {
        Board board = new Board(false);

        // Place White king and an attacking Black pawn
        board.setPiece(new Location(4, 4), new King(WHITE));
        board.setPiece(new Location(3, 3), new Pawn(BLACK));

        assertTrue(board.isKingAttacked(WHITE));
    }

    @Test
    void isKingAttackedTC02_WhiteKingIsNotAttacked() {
        Board board = new Board(false);

        // Place White king and a Black pawn that does not attack it
        board.setPiece(new Location(4, 4), new King(WHITE));
        board.setPiece(new Location(2, 2), new Pawn(BLACK));

        assertFalse(board.isKingAttacked(WHITE));
    }

    @Test
    void isKingAttackedTC03_BlackKingIsAttackedByKnight() {
        Board board = new Board(false);

        // Place Black king and an attacking White knight
        board.setPiece(new Location(4, 4), new King(BLACK));
        board.setPiece(new Location(6, 3), new Knight(WHITE));

        assertTrue(board.isKingAttacked(BLACK));
    }

    @Test
    void isKingAttackedTC04_BlackKingIsNotAttacked() {
        Board board = new Board(false);

        // Place Black king and a White pawn that does not attack it
        board.setPiece(new Location(4, 4), new King(BLACK));
        board.setPiece(new Location(6, 2), new Pawn(WHITE));

        assertFalse(board.isKingAttacked(BLACK));
    }

    @Test
    void isKingAttackedTC05_WhiteKingDoesNotExist() {
        Board board = new Board(false);

        // Place a Black king but no White king
        board.setPiece(new Location(0, 4), new King(BLACK));

        assertFalse(board.isKingAttacked(WHITE));
    }

    @Test
    void isKingAttackedTC06_BlackKingDoesNotExist() {
        Board board = new Board(false);

        // Place a White king but no Black king
        board.setPiece(new Location(7, 4), new King(WHITE));

        assertFalse(board.isKingAttacked(BLACK));
    }

    @Test
    void copy_StandardBoard() {
        Board board = new Board(true);
        Board boardCopy = board.copy();

        // Compare snapshots of the two boards to see if they're identical
        Piece[][] snapshot = board.getSnapshot();
        Piece[][] snapshotCopy = boardCopy.getSnapshot();

        assertEquals(snapshot.length, snapshotCopy.length);

        for (int row = 0; row < 8; row++) {
            assertEquals(snapshot[row].length, snapshotCopy[row].length);
        }

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertEquals(snapshot[row][col], snapshotCopy[row][col]);
            }
        }
    }

    @Test
    void copy_EmptyBoard() {
        Board board = new Board(false);
        Board boardCopy = board.copy();

        // Compare snapshots of the two boards to see if they're identical
        Piece[][] snapshot = board.getSnapshot();
        Piece[][] snapshotCopy = boardCopy.getSnapshot();

        assertEquals(snapshot.length, snapshotCopy.length);

        for (int row = 0; row < 8; row++) {
            assertEquals(snapshot[row].length, snapshotCopy[row].length);
        }

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertEquals(snapshot[row][col], snapshotCopy[row][col]);
            }
        }
    }

    @Test
    void copy_CopyIndependence() {
        Board board = new Board(false);
        Location pawnStart = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);
        board.setPiece(pawnStart, pawn);

        Board boardCopy = board.copy();

        Location pawnEnd = new Location(6, 4);
        Move move = new Move(pawnStart, pawnEnd, pawn, null, null, MoveType.NORMAL);
        board.applyMove(move);

        assertNull(board.getPiece(pawnStart).orElse(null));
        assertInstanceOf(Pawn.class, board.getPiece(pawnEnd).orElse(null));

        assertInstanceOf(Pawn.class, boardCopy.getPiece(pawnStart).orElse(null));
        assertNull(boardCopy.getPiece(pawnEnd).orElse(null));
    }

    @Test
    void copy_PieceIndependence() {
        Board board = new Board(false);
        Location location = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);
        board.setPiece(location, pawn);

        Board boardCopy = board.copy();

        Piece[][] snapshot = board.getSnapshot();
        Piece[][] snapshotCopy = boardCopy.getSnapshot();

        assertNotSame(snapshot[4][4], snapshotCopy[4][4]);
        assertEquals(snapshot[4][4], snapshotCopy[4][4]);
    }

    @Test
    void applyMove_ExistingPiece() {
        Board board = new Board(false);
        Location pawnStart = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);
        board.setPiece(pawnStart, pawn);

        Location pawnEnd = new Location(6, 4);
        Move move = new Move(pawnStart, pawnEnd, pawn, null, null, MoveType.NORMAL);
        board.applyMove(move);

        assertNull(board.getPiece(pawnStart).orElse(null));
        assertSame(pawn, board.getPiece(pawnEnd).orElse(null));
    }

    @Test
    void applyMove_ExistingPiece_IllegalMove() {
        Board board = new Board(false);
        Location pawnStart = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);
        board.setPiece(pawnStart, pawn);

        Location pawnEnd = new Location(4, 5);
        Move move = new Move(pawnStart, pawnEnd, pawn, null, null, MoveType.NORMAL);
        board.applyMove(move);

        assertNull(board.getPiece(pawnStart).orElse(null));
        assertSame(pawn, board.getPiece(pawnEnd).orElse(null));
    }

    @Test
    void applyMove_ExistingPiece_CaptureMove() {
        Board board = new Board(false);
        Location whitePawnStart = new Location(4, 4);
        Pawn whitePawn = new Pawn(WHITE);
        board.setPiece(whitePawnStart, whitePawn);

        Location whitePawnEnd = new Location(6, 4);
        Pawn blackPawn = new Pawn(BLACK);
        board.setPiece(whitePawnEnd, blackPawn);

        Move move = new Move(whitePawnStart, whitePawnEnd, whitePawn, blackPawn, null, MoveType.NORMAL);
        board.applyMove(move);

        assertNull(board.getPiece(whitePawnStart).orElse(null));
        assertSame(whitePawn, board.getPiece(whitePawnEnd).orElse(null));
    }

    @Test
    void applyMove_MovedPieceMismatch() {
        Board board = new Board(false);
        Location pawnStart = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);
        board.setPiece(pawnStart, pawn);

        Location pawnEnd = new Location(6, 4);
        Move move = new Move(pawnStart, pawnEnd, new Pawn(BLACK), null, null, MoveType.NORMAL);

        assertThrows(IllegalArgumentException.class, () -> {
            board.applyMove(move);
        });
    }

    @Test
    void applyMove_CapturedPieceMismatch() {
        Board board = new Board(false);
        Location whitePawnStart = new Location(4, 4);
        Pawn whitePawn = new Pawn(WHITE);
        board.setPiece(whitePawnStart, whitePawn);

        Location whitePawnEnd = new Location(6, 4);
        Pawn blackPawn = new Pawn(BLACK);
        board.setPiece(whitePawnEnd, blackPawn);
        Move move = new Move(whitePawnStart, whitePawnEnd, whitePawn, new Knight(BLACK), null, MoveType.NORMAL);

        assertThrows(IllegalArgumentException.class, () -> {
            board.applyMove(move);
        });
    }

    @Test
    void applyMove_EmptySquare() {
        Board board = new Board(false);
        Location pawnStart = new Location(4, 4);
        Pawn pawn = new Pawn(WHITE);
        board.setPiece(pawnStart, pawn);

        Location emptyStart = new Location(4, 5);
        Location emptyEnd = new Location(4, 5);

        Move move = new Move(emptyStart, emptyEnd, pawn, null, null, MoveType.NORMAL);

        assertThrows(IllegalStateException.class, () -> {
            board.applyMove(move);
        });
    }

    @ParameterizedTest
    @MethodSource("castlingPositions")
    void applyMove_ValidCastling_MovesKingAndRook(
            PieceColor color, int row, int kingCol, int rookFromCol, int rookToCol) {
        Board board = new Board(false);
        Location kingFrom = new Location(row, 4);
        Location kingTo = new Location(row, kingCol);
        Location rookFrom = new Location(row, rookFromCol);
        Location rookTo = new Location(row, rookToCol);
        King king = new King(color);
        Rook rook = new Rook(color);
        Location unrelated = new Location(3, 4);
        Knight knight = new Knight(BLACK);
        board.setPiece(kingFrom, king);
        board.setPiece(rookFrom, rook);
        board.setPiece(unrelated, knight);

        Piece[][] expected = board.getSnapshot();
        expected[row][4] = null;
        expected[row][rookFromCol] = null;
        expected[row][kingCol] = king;
        expected[row][rookToCol] = rook;

        Move move = new Move(kingFrom, kingTo, new King(color), null, null,
                MoveType.CASTLE, new RookMovement(rookFrom, rookTo));
        board.applyMove(move);

        assertSame(king, board.getPiece(kingTo).orElseThrow());
        assertSame(rook, board.getPiece(rookTo).orElseThrow());
        assertSame(knight, board.getPiece(unrelated).orElseThrow());
        assertBoardSnapshotEquals(expected, board.getSnapshot());
    }

    private static Stream<Arguments> castlingPositions() {
        return Stream.of(
                Arguments.of(WHITE, 7, 6, 7, 5),
                Arguments.of(WHITE, 7, 2, 0, 3),
                Arguments.of(BLACK, 0, 6, 7, 5),
                Arguments.of(BLACK, 0, 2, 0, 3));
    }

    @Test
    void applyMove_CastlingWithoutRookMovement_Throws() {
        Board board = new Board(false);
        Location kingFrom = new Location(7, 4);
        Location kingTo = new Location(7, 6);
        King king = new King(WHITE);
        board.setPiece(kingFrom, king);
        board.setPiece(new Location(7, 7), new Rook(WHITE));

        Move move = new Move(kingFrom, kingTo, king, null, null, MoveType.CASTLE);

        assertRejectedCastling(board, move);
    }

    private void assertRejectedCastling(Board board, Move move) {
        Piece[][] before = board.getSnapshot();
        assertThrows(IllegalArgumentException.class, () -> board.applyMove(move));
        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    @ParameterizedTest
    @MethodSource("invalidCastlingGeometry")
    void applyMove_InconsistentCastlingGeometry_Throws(
            Location kingFrom, Location kingTo, Location rookFrom, Location rookTo) {
        Board board = new Board(false);
        King king = new King(WHITE);
        board.setPiece(kingFrom, king);
        board.setPiece(rookFrom, new Rook(WHITE));
        board.setPiece(new Location(3, 4), new Knight(BLACK));

        Move move = new Move(kingFrom, kingTo, king, null, null,
                MoveType.CASTLE, new RookMovement(rookFrom, rookTo));

        assertRejectedCastling(board, move);
    }

    private static Stream<Arguments> invalidCastlingGeometry() {
        Location e1 = new Location(7, 4);
        Location g1 = new Location(7, 6);
        Location h1 = new Location(7, 7);
        Location f1 = new Location(7, 5);
        return Stream.of(
                Arguments.of(new Location(6, 4), g1, h1, f1),
                Arguments.of(new Location(7, 3), g1, h1, f1),
                Arguments.of(e1, new Location(6, 6), h1, f1),
                Arguments.of(e1, new Location(7, 5), h1, f1),
                Arguments.of(e1, new Location(7, 3), new Location(7, 0),
                        new Location(7, 3)),
                Arguments.of(e1, g1, new Location(6, 7), f1),
                Arguments.of(e1, g1, new Location(7, 0), f1),
                Arguments.of(e1, g1, h1, new Location(6, 5)),
                Arguments.of(e1, g1, h1, new Location(7, 3)),
                Arguments.of(e1, g1, h1, g1),
                Arguments.of(e1, g1, h1, e1));
    }

    @ParameterizedTest
    @MethodSource("invalidCastlingBoards")
    void applyMove_InvalidCastlingBoard_PreservesBoard(
            Piece rook, Piece kingDestination, Piece rookDestination) {
        Board board = new Board(false);
        Location kingFrom = new Location(7, 4);
        Location kingTo = new Location(7, 6);
        Location rookFrom = new Location(7, 7);
        Location rookTo = new Location(7, 5);
        King king = new King(WHITE);
        board.setPiece(kingFrom, king);
        board.setPiece(rookFrom, rook);
        board.setPiece(kingTo, kingDestination);
        board.setPiece(rookTo, rookDestination);
        board.setPiece(new Location(3, 4), new Knight(BLACK));

        Move move = new Move(kingFrom, kingTo, king, null, null,
                MoveType.CASTLE, new RookMovement(rookFrom, rookTo));

        assertRejectedCastling(board, move);
    }

    private static Stream<Arguments> invalidCastlingBoards() {
        return Stream.of(
                Arguments.of(null, null, null),
                Arguments.of(new Bishop(WHITE), null, null),
                Arguments.of(new Rook(BLACK), null, null),
                Arguments.of(new Rook(WHITE), new Knight(WHITE), null),
                Arguments.of(new Rook(WHITE), new Knight(BLACK), null),
                Arguments.of(new Rook(WHITE), null, new Knight(WHITE)),
                Arguments.of(new Rook(WHITE), null, new Knight(BLACK)));
    }

    @Test
    void applyMove_WhiteEnPassant_CapturesAdjacentPawn() {
        assertEnPassantCapture(WHITE, BLACK,
                new Location(3, 4), new Location(2, 3), new Location(3, 3));
    }

    private void assertEnPassantCapture(
            PieceColor movingColor, PieceColor capturedColor,
            Location from, Location to, Location capturedLocation) {
        Board board = new Board(false);
        Pawn movingPawn = new Pawn(movingColor);
        Pawn capturedPawn = new Pawn(capturedColor);
        Location unrelated = new Location(4, 7);
        Pawn unrelatedPawn = new Pawn(capturedColor);

        board.setPiece(from, movingPawn);
        board.setPiece(capturedLocation, capturedPawn);
        board.setPiece(unrelated, unrelatedPawn);

        Board expected = board.copy();
        expected.setPiece(from, null);
        expected.setPiece(capturedLocation, null);
        expected.setPiece(to, movingPawn);

        Move move = new Move(from, to, movingPawn, capturedPawn, null,
                MoveType.EN_PASSANT, null, capturedLocation);

        board.applyMove(move);

        assertTrue(board.getPiece(from).isEmpty());
        assertTrue(board.getPiece(capturedLocation).isEmpty());
        assertSame(movingPawn, board.getPiece(to).orElseThrow());
        assertSame(unrelatedPawn, board.getPiece(unrelated).orElseThrow());
        assertBoardSnapshotEquals(expected.getSnapshot(), board.getSnapshot());
    }

    @Test
    void applyMove_BlackEnPassant_CapturesAdjacentPawn() {
        assertEnPassantCapture(BLACK, WHITE,
                new Location(4, 3), new Location(5, 4), new Location(4, 4));
    }

    @Test
    void applyMove_EnPassantWithoutCapturedLocation_Throws() {
        Board board = new Board(false);
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        Pawn movingPawn = new Pawn(WHITE);
        Pawn capturedPawn = new Pawn(BLACK);
        board.setPiece(from, movingPawn);
        board.setPiece(new Location(3, 3), capturedPawn);

        Move move = new Move(from, to, movingPawn, capturedPawn, null,
                MoveType.EN_PASSANT);

        assertRejectedEnPassant(board, move);
    }

    private void assertRejectedEnPassant(Board board, Move move) {
        Piece[][] before = board.getSnapshot();
        assertThrows(IllegalArgumentException.class, () -> board.applyMove(move));
        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void applyMove_EnPassantWithOccupiedDestination_Throws(PieceColor occupantColor) {
        Board board = new Board(false);
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        Location capturedLocation = new Location(3, 3);
        Pawn movingPawn = new Pawn(WHITE);
        Pawn capturedPawn = new Pawn(BLACK);
        board.setPiece(from, movingPawn);
        board.setPiece(capturedLocation, capturedPawn);
        board.setPiece(to, new Knight(occupantColor));

        Move move = new Move(from, to, movingPawn, capturedPawn, null,
                MoveType.EN_PASSANT, null, capturedLocation);

        assertRejectedEnPassant(board, move);
    }

    @ParameterizedTest
    @MethodSource("invalidEnPassantCaptures")
    void applyMove_EnPassantWithMismatchedCapture_Throws(
            Location capturedLocation, Piece actualCapturedPiece) {
        Board board = new Board(false);
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        Pawn movingPawn = new Pawn(WHITE);
        Pawn declaredCapturedPawn = new Pawn(BLACK);
        board.setPiece(from, movingPawn);
        board.setPiece(capturedLocation, actualCapturedPiece);

        Move move = new Move(from, to, movingPawn, declaredCapturedPawn, null,
                MoveType.EN_PASSANT, null, capturedLocation);

        assertRejectedEnPassant(board, move);
    }

    private static Stream<Arguments> invalidEnPassantCaptures() {
        return Stream.of(
                Arguments.of(new Location(3, 3), null),
                Arguments.of(new Location(3, 3), new Knight(BLACK)),
                Arguments.of(new Location(3, 3), new Pawn(WHITE)),
                Arguments.of(new Location(3, 2), new Pawn(BLACK)),
                Arguments.of(new Location(4, 3), new Pawn(BLACK)));
    }

    @Test
    void applyMove_EnPassantCapturingFriendlyPawn_Throws() {
        Board board = new Board(false);
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        Location capturedLocation = new Location(3, 3);
        Pawn movingPawn = new Pawn(WHITE);
        Pawn capturedPawn = new Pawn(WHITE);
        board.setPiece(from, movingPawn);
        board.setPiece(capturedLocation, capturedPawn);

        Move move = new Move(from, to, movingPawn, capturedPawn, null,
                MoveType.EN_PASSANT, null, capturedLocation);

        assertRejectedEnPassant(board, move);
    }

    @Test
    void applyMove_WhitePawnPromotesToQueen_ReplacesPawn() {
        assertPromotion(WHITE, 1, 0, PieceType.QUEEN, Queen.class);
    }

    @Test
    void applyMove_WhitePawnPromotesToRook_ReplacesPawn() {
        assertPromotion(WHITE, 1, 0, PieceType.ROOK, Rook.class);
    }

    @Test
    void applyMove_WhitePawnPromotesToBishop_ReplacesPawn() {
        assertPromotion(WHITE, 1, 0, PieceType.BISHOP, Bishop.class);
    }

    @Test
    void applyMove_WhitePawnPromotesToKnight_ReplacesPawn() {
        assertPromotion(WHITE, 1, 0, PieceType.KNIGHT, Knight.class);
    }

    @Test
    void applyMove_BlackPawnPromotesToQueen_ReplacesPawn() {
        assertPromotion(BLACK, 6, 7, PieceType.QUEEN, Queen.class);
    }

    @Test
    void applyMove_BlackPawnPromotesToRook_ReplacesPawn() {
        assertPromotion(BLACK, 6, 7, PieceType.ROOK, Rook.class);
    }

    @Test
    void applyMove_BlackPawnPromotesToBishop_ReplacesPawn() {
        assertPromotion(BLACK, 6, 7, PieceType.BISHOP, Bishop.class);
    }

    @Test
    void applyMove_BlackPawnPromotesToKnight_ReplacesPawn() {
        assertPromotion(BLACK, 6, 7, PieceType.KNIGHT, Knight.class);
    }

    @Test
    void applyMove_WhitePromotionCaptureAtEdge_ReplacesCapturedPiece() {
        Board board = new Board(false);

        Location from = new Location(1, 1);
        Location to = new Location(0, 0);

        Pawn pawn = new Pawn(WHITE);
        Rook capturedRook = new Rook(BLACK);

        board.setPiece(from, pawn);
        board.setPiece(to, capturedRook);
        board.setPiece(new Location(4, 4), new Bishop(WHITE));

        Piece[][] expected = board.getSnapshot();
        expected[1][1] = null;
        expected[0][0] = new Knight(WHITE);

        Move move = new Move(
                from, to, pawn, capturedRook,
                PieceType.KNIGHT, MoveType.NORMAL);

        board.applyMove(move);

        assertTrue(board.getPiece(from).isEmpty());

        Piece promotedPiece = board.getPiece(to).orElseThrow();

        assertInstanceOf(Knight.class, promotedPiece);
        assertEquals(WHITE, promotedPiece.getColor());
        assertEquals(PieceType.KNIGHT, promotedPiece.getType());

        assertBoardSnapshotEquals(expected, board.getSnapshot());
    }

    @Test
    void applyMove_BlackPromotionCaptureAtEdge_ReplacesCapturedPiece() {
        Board board = new Board(false);

        Location from = new Location(6, 6);
        Location to = new Location(7, 7);

        Pawn pawn = new Pawn(BLACK);
        Bishop capturedBishop = new Bishop(WHITE);

        board.setPiece(from, pawn);
        board.setPiece(to, capturedBishop);
        board.setPiece(new Location(3, 3), new Knight(BLACK));

        Piece[][] expected = board.getSnapshot();
        expected[6][6] = null;
        expected[7][7] = new Rook(BLACK);

        Move move = new Move(
                from, to, pawn, capturedBishop,
                PieceType.ROOK, MoveType.NORMAL);

        board.applyMove(move);

        assertTrue(board.getPiece(from).isEmpty());

        Piece promotedPiece = board.getPiece(to).orElseThrow();

        assertInstanceOf(Rook.class, promotedPiece);
        assertEquals(BLACK, promotedPiece.getColor());
        assertEquals(PieceType.ROOK, promotedPiece.getType());

        assertBoardSnapshotEquals(expected, board.getSnapshot());
    }

    @Test
    void applyMove_PromotionCapturedPieceMismatch_ThrowsException() {
        Board board = new Board(false);

        Location from = new Location(1, 4);
        Location to = new Location(0, 5);

        Pawn pawn = new Pawn(WHITE);
        Rook actualCapturedPiece = new Rook(BLACK);
        Bishop incorrectCapturedPiece = new Bishop(BLACK);

        board.setPiece(from, pawn);
        board.setPiece(to, actualCapturedPiece);

        Piece[][] before = board.getSnapshot();

        Move move = new Move(
                from, to, pawn, incorrectCapturedPiece,
                PieceType.KNIGHT, MoveType.NORMAL);

        assertThrows(
                IllegalArgumentException.class,
                () -> board.applyMove(move));

        assertSame(pawn, board.getPiece(from).orElseThrow());
        assertSame(actualCapturedPiece, board.getPiece(to).orElseThrow());

        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    @Test
    void applyMove_PromotionMovedPieceMismatch_ThrowsException() {
        Board board = new Board(false);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Pawn actualPawn = new Pawn(BLACK);
        Pawn incorrectPawn = new Pawn(WHITE);

        board.setPiece(from, actualPawn);

        Piece[][] before = board.getSnapshot();

        Move move = new Move(
                from, to, incorrectPawn, null,
                PieceType.QUEEN, MoveType.NORMAL);

        assertThrows(
                IllegalArgumentException.class,
                () -> board.applyMove(move));

        assertSame(actualPawn, board.getPiece(from).orElseThrow());
        assertTrue(board.getPiece(to).isEmpty());

        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    @Test
    void applyMove_PromotionMissingSource_ThrowsException() {
        Board board = new Board(false);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        board.setPiece(new Location(4, 4), new Rook(WHITE));

        Piece[][] before = board.getSnapshot();

        Move move = new Move(
                from, to, new Pawn(WHITE), null,
                PieceType.QUEEN, MoveType.NORMAL);

        assertThrows(
                IllegalStateException.class,
                () -> board.applyMove(move));

        assertTrue(board.getPiece(from).isEmpty());
        assertTrue(board.getPiece(to).isEmpty());

        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, NONE, NONE", "BLACK, NONE, NONE", "WHITE, QUEEN, ROOK",
        "BLACK, PAWN, BISHOP", "WHITE, KNIGHT, QUEEN", "BLACK, ROOK, KNIGHT"})
    void hasInsufficientMatingMaterial_BareKing_CannotMate(
            PieceColor color, String opponentFirst, String opponentSecond) {
        Board board = matingMaterialBoard(color, "NONE", "NONE",
                opponentFirst, opponentSecond, false);
        Piece[][] before = board.getSnapshot();

        assertTrue(board.hasInsufficientMatingMaterial(color));
        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, NONE, NONE, NONE, true", "BLACK, NONE, QUEEN, NONE, true",
        "WHITE, NONE, QUEEN, QUEEN, true", "BLACK, NONE, NONE, NONE, true",
        "WHITE, NONE, PAWN, NONE, false", "BLACK, NONE, KNIGHT, NONE, false",
        "WHITE, NONE, BISHOP, NONE, false", "BLACK, NONE, ROOK, NONE, false",
        "WHITE, KNIGHT, NONE, NONE, false", "BLACK, KNIGHT, NONE, NONE, false",
        "BLACK, NONE, QUEEN, ROOK, false"})
    void hasInsufficientMatingMaterial_Knights_AccountsForSupportingMaterial(
            PieceColor color, String second, String opponentFirst,
            String opponentSecond, boolean expected) {
        Board board = matingMaterialBoard(color, "KNIGHT", second,
                opponentFirst, opponentSecond, false);
        Piece[][] before = board.getSnapshot();

        assertEquals(expected, board.hasInsufficientMatingMaterial(color));
        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, NONE, NONE, NONE, false, true",
        "BLACK, NONE, ROOK, NONE, false, true",
        "WHITE, NONE, QUEEN, ROOK, false, true",
        "BLACK, BISHOP, NONE, NONE, false, true",
        "WHITE, BISHOP, BISHOP, QUEEN, false, true",
        "BLACK, NONE, BISHOP, BISHOP, false, true",
        "WHITE, BISHOP, NONE, NONE, true, false",
        "BLACK, BISHOP, NONE, NONE, true, false",
        "WHITE, NONE, NONE, BISHOP, true, false",
        "BLACK, NONE, NONE, BISHOP, true, false",
        "BLACK, NONE, PAWN, NONE, false, false",
        "WHITE, NONE, KNIGHT, NONE, false, false",
        "BLACK, KNIGHT, NONE, NONE, false, false"})
    void hasInsufficientMatingMaterial_Bishops_UsesSquareComplexAndBothSides(
            PieceColor color, String second, String opponentFirst,
            String opponentSecond, boolean oppositeComplex, boolean expected) {
        Board board = matingMaterialBoard(color, "BISHOP", second,
                opponentFirst, opponentSecond, oppositeComplex);
        Piece[][] before = board.getSnapshot();

        assertEquals(expected, board.hasInsufficientMatingMaterial(color));
        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, ROOK, NONE", "BLACK, ROOK, NONE", "WHITE, QUEEN, NONE",
        "BLACK, QUEEN, NONE", "WHITE, PAWN, NONE", "BLACK, PAWN, NONE",
        "WHITE, BISHOP, KNIGHT", "BLACK, KNIGHT, BISHOP",
        "WHITE, BISHOP, PAWN", "BLACK, KNIGHT, QUEEN"})
    void hasInsufficientMatingMaterial_MajorPawnOrMixedMinors_DoesNotProveImpossible(
            PieceColor color, String first, String second) {
        Board board = matingMaterialBoard(color, first, second, "NONE", "NONE", false);
        Piece[][] before = board.getSnapshot();

        assertFalse(board.hasInsufficientMatingMaterial(color));
        assertBoardSnapshotEquals(before, board.getSnapshot());
    }

    private Board matingMaterialBoard(PieceColor color, String first, String second,
                                      String opponentFirst, String opponentSecond,
                                      boolean oppositeComplex) {
        Board board = new Board(false);
        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));
        PieceColor opponent = color == WHITE ? BLACK : WHITE;
        // Exercise both square complexes and the last board row and column.
        int parity = color == WHITE ? 0 : 1;
        Location firstSquare = color == WHITE ? new Location(3, 1) : new Location(7, 0);
        Location secondSquare = new Location(4, 2 + (oppositeComplex ? 1 - parity : parity));
        Location opposingSquare = new Location(2, 2 + parity);
        Location opposingSecond = color == WHITE
                ? new Location(5, oppositeComplex ? 2 : 3)
                : new Location(oppositeComplex ? 1 : 0, 7);
        placeMaterial(board, color, first, firstSquare);
        placeMaterial(board, color, second, secondSquare);
        placeMaterial(board, opponent, opponentFirst, opposingSquare);
        placeMaterial(board, opponent, opponentSecond, opposingSecond);
        return board;
    }

    private void placeMaterial(Board board, PieceColor color, String type, Location location) {
        switch (type) {
            case "NONE":
                return;
            case "PAWN":
                board.setPiece(location, new Pawn(color));
                break;
            case "ROOK":
                board.setPiece(location, new Rook(color));
                break;
            case "KNIGHT":
                board.setPiece(location, new Knight(color));
                break;
            case "BISHOP":
                board.setPiece(location, new Bishop(color));
                break;
            case "QUEEN":
                board.setPiece(location, new Queen(color));
                break;
            default:
                throw new IllegalArgumentException("Unexpected material: " + type);
        }
    }

    private void assertPromotion(
            PieceColor color,
            int fromRow,
            int toRow,
            PieceType promotion,
            Class<? extends Piece> expectedClass) {

        Board board = new Board(false);

        Location from = new Location(fromRow, 4);
        Location to = new Location(toRow, 4);

        Pawn pawn = new Pawn(color);
        board.setPiece(from, pawn);

        Move move = new Move(
                from, to, pawn, null, promotion, MoveType.NORMAL);

        board.applyMove(move);

        assertTrue(board.getPiece(from).isEmpty());

        Piece promotedPiece = board.getPiece(to).orElseThrow();

        assertInstanceOf(expectedClass, promotedPiece);
        assertEquals(color, promotedPiece.getColor());
        assertEquals(promotion, promotedPiece.getType());
    }

    private void assertBoardSnapshotEquals(
            Piece[][] expected, Piece[][] actual) {
        assertEquals(expected.length, actual.length);

        for (int row = 0; row < expected.length; row++) {
            assertArrayEquals(expected[row], actual[row]);
        }
    }
}