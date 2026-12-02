
package domain.state;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import domain.Board;
import domain.Location;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

class GameStateTest {

    @Test
    void getActivePlayerName_MinimumNonEmptyNames_ReturnsWhitePlayerName() {
        GameState gameState = new GameState("A", "B");

        assertEquals("A", gameState.getActivePlayerName());
    }

    @Test
    void getActivePlayerName_TypicalPlayerNames_ReturnsWhitePlayerName() {
        GameState gameState = new GameState("Alice", "Bob");

        assertEquals("Alice", gameState.getActivePlayerName());
    }

    @Test
    void getActivePlayerName_ReversedPlayerNames_ReturnsWhitePlayerName() {
        GameState gameState = new GameState("Bob", "Alice");

        assertEquals("Bob", gameState.getActivePlayerName());
    }

    @Test
    void getStatus_NewGame_ReturnsPlaying() {
        GameState gameState = new GameState("Alice", "Bob");

        assertEquals(Status.PLAYING, gameState.getStatus());
    }

    @Test
    void getMoveHistory_NewGame_ReturnsEmptyList() {
        GameState gameState = new GameState("Alice", "Bob");

        assertTrue(gameState.getMoveHistory().isEmpty());
    }

    @Test
    void getCapturedPieceCount_NewGame_ReturnsZeroForBothPlayers() {
        GameState gameState = new GameState("Alice", "Bob");

        for (PieceType type : PieceType.values()) {
            assertEquals(0, gameState.getCapturedPieceCount(WHITE, type));
            assertEquals(0, gameState.getCapturedPieceCount(BLACK, type));
        }
    }

    @Test
    void leavesKingAttackedTC01_MoveLeavesKingAttacked() {
        Board board = new Board(false);

        // Place the White king and Black knight
        King whiteKing = new King(WHITE);
        Knight blackKnight = new Knight(BLACK);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(5, 3), blackKnight);

        // Move the White king to a square attacked by the Black knight
        Move move = new Move(
                new Location(7, 4),
                new Location(6, 5),
                whiteKing,
                null,
                null,
                MoveType.NORMAL
        );

        GameState gameState = new GameState("White", "Black");

        assertTrue(gameState.leavesKingAttacked(board, WHITE, move));
    }

    @Test
    void leavesKingAttackedTC02_MoveDoesNotLeaveKingAttacked() {
        Board board = new Board(false);

        // Place the White king, White pawn, and Black knight
        King whiteKing = new King(WHITE);
        Pawn whitePawn = new Pawn(WHITE);
        Knight blackKnight = new Knight(BLACK);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(6, 4), whitePawn);
        board.setPiece(new Location(0, 0), blackKnight);

        // Move the White pawn forward without exposing the king
        Move move = new Move(
                new Location(6, 4),
                new Location(5, 4),
                whitePawn,
                null,
                null,
                MoveType.NORMAL
        );

        GameState gameState = new GameState("White", "Black");

        assertFalse(gameState.leavesKingAttacked(board, WHITE, move));
    }
}