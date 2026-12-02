
package domain.state;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.*;

import domain.Board;
import domain.Location;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;
import org.easymock.EasyMock;

import java.util.Optional;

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
            assertEquals(0, gameState.getCapturedPieceCount(PieceColor.WHITE, type));
            assertEquals(0, gameState.getCapturedPieceCount(BLACK, type));
        }
    }

    @Test
    void createMove_ValidLocations() {
        Board board = EasyMock.createMock(Board.class);

        Location from = new Location(4, 4);
        Location to = new Location(4, 6);
        Pawn pawn = new Pawn(WHITE);

        EasyMock.expect(board.getPiece(from)).andReturn(Optional.of(pawn));
        EasyMock.expect(board.getPiece(to)).andReturn(Optional.empty());
        EasyMock.replay(board);

        GameState gameState = new GameState("player1", "player2");

        Move actualMove = gameState.createMove(board, from, to);
        Move expectedMove = new Move(from, to, pawn, null, null, MoveType.NORMAL);

        assertEquals(expectedMove, actualMove);

        // Verify game state has not changed
        assertEquals("player1", gameState.getActivePlayerName());
        assertEquals(0, gameState.getMoveHistory().size());
        assertEquals(Status.PLAYING, gameState.getStatus());
        for (PieceType pieceType : PieceType.values()) {
            assertEquals(0, gameState.getCapturedPieceCount(WHITE, pieceType));
            assertEquals(0, gameState.getCapturedPieceCount(BLACK, pieceType));
        }

        EasyMock.verify(board);
    }

    @Test
    void createMove_CapturePiece() {
        Board board = EasyMock.createMock(Board.class);

        Location from = new Location(4, 4);
        Location to = new Location(4, 6);
        Pawn whitePawn = new Pawn(WHITE);
        Pawn blackPawn = new Pawn(BLACK);

        EasyMock.expect(board.getPiece(from)).andReturn(Optional.of(whitePawn));
        EasyMock.expect(board.getPiece(to)).andReturn(Optional.of(blackPawn));
        EasyMock.replay(board);

        GameState gameState = new GameState("player1", "player2");

        Move actualMove = gameState.createMove(board, from, to);
        Move expectedMove = new Move(from, to, whitePawn, blackPawn, null, MoveType.NORMAL);

        assertEquals(expectedMove, actualMove);

        // Verify game state has not changed
        assertEquals("player1", gameState.getActivePlayerName());
        assertEquals(0, gameState.getMoveHistory().size());
        assertEquals(Status.PLAYING, gameState.getStatus());
        for (PieceType pieceType : PieceType.values()) {
            assertEquals(0, gameState.getCapturedPieceCount(WHITE, pieceType));
            assertEquals(0, gameState.getCapturedPieceCount(BLACK, pieceType));
        }

        EasyMock.verify(board);
    }

    @Test
    void createMove_InvalidFromLocation() {
        Board board = EasyMock.createMock(Board.class);

        Location to = new Location(4, 6);

        GameState gameState = new GameState("player1", "player2");

        assertThrows(IllegalArgumentException.class, () -> {
            gameState.createMove(board, null, to);
        });
    }

    @Test
    void createMove_InvalidToLocation() {
        Board board = EasyMock.createMock(Board.class);

        Location from = new Location(4, 4);

        GameState gameState = new GameState("player1", "player2");

        assertThrows(IllegalArgumentException.class, () -> {
            gameState.createMove(board, from, null);
        });
    }

    @Test
    void createMove_EmptySquare() {
        Board board = EasyMock.createMock(Board.class);

        Location from = new Location(4, 4);
        Location to = new Location(4, 6);

        EasyMock.expect(board.getPiece(from)).andReturn(Optional.empty());
        EasyMock.replay(board);

        GameState gameState = new GameState("player1", "player2");

        assertThrows(IllegalArgumentException.class, () -> {
            gameState.createMove(board, from, to);
        });
    }

    @Test
    void createMove_EqualMoves() {
        Board board = EasyMock.createMock(Board.class);

        Location from = new Location(4, 4);
        Location to = new Location(4, 6);
        Pawn whitePawn = new Pawn(WHITE);

        // Move 1
        EasyMock.expect(board.getPiece(from)).andReturn(Optional.of(whitePawn));
        EasyMock.expect(board.getPiece(to)).andReturn(Optional.empty());

        // Move 2
        EasyMock.expect(board.getPiece(from)).andReturn(Optional.of(whitePawn));
        EasyMock.expect(board.getPiece(to)).andReturn(Optional.empty());
        EasyMock.replay(board);

        GameState gameState = new GameState("player1", "player2");

        Move move1 = gameState.createMove(board, from, to);
        Move move2 = gameState.createMove(board, from, to);

        assertEquals(move1, move2);

        EasyMock.verify(board);
    }
}