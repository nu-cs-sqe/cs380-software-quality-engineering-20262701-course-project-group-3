package domain.state;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import domain.Board;
import domain.Location;
import domain.piece.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.easymock.EasyMock;

import java.util.Optional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import domain.GameClock;
import java.util.function.LongSupplier;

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
    void getStatus_NewGame_ReturnsIN_PROGRESS() {
        GameState gameState = new GameState("Alice", "Bob");

        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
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
    void getHalfmoveClock_NewGame_ReturnsZero() {
        GameState gameState = new GameState("Alice", "Bob");

        assertEquals(0, gameState.getHalfmoveClock());
    }

    @Test
    void getFullmoveNumber_NewGame_ReturnsOne() {
        GameState gameState = new GameState("Alice", "Bob");

        assertEquals(1, gameState.getFullmoveNumber());
    }

    @Test
    void getEnPassantTarget_NewGame_ReturnsEmpty() {
        GameState gameState = new GameState("Alice", "Bob");

        assertTrue(gameState.getEnPassantTarget().isEmpty());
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

    @Test
    void leavesKingAttackedTC03_OriginalBoardRemainsUnchanged() {
        Board board = new Board(false);

        // Place the White king, White pawn, Black king, and Black knight
        King whiteKing = new King(WHITE);
        Pawn whitePawn = new Pawn(WHITE);
        King blackKing = new King(BLACK);
        Knight blackKnight = new Knight(BLACK);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(6, 4), whitePawn);
        board.setPiece(new Location(0, 4), blackKing);
        board.setPiece(new Location(0, 0), blackKnight);

        // Create a normal pawn move
        Move move = new Move(
                new Location(6, 4),
                new Location(5, 4),
                whitePawn,
                null,
                null,
                MoveType.NORMAL
        );

        // Capture the board before calling the method
        Piece[][] before = board.getSnapshot();

        GameState gameState = new GameState("White", "Black");

        gameState.leavesKingAttacked(board, WHITE, move);

        // Capture the board after calling the method
        Piece[][] after = board.getSnapshot();

        // Verify that the original board remains unchanged
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }

    @Test
    void filterLegalTC01_FilterSingleIllegalMove() {
        Board board = new Board(false);

        // Place the White king and an attacking Black knight
        King whiteKing = new King(WHITE);
        Knight blackKnight = new Knight(BLACK);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(6, 3), blackKnight);

        // Move the White king onto a square attacked by the Black knight
        Move illegalMove = new Move(
                new Location(7, 4),
                new Location(7, 5),
                whiteKing,
                null,
                null,
                MoveType.NORMAL
        );

        List<Move> candidates = List.of(illegalMove);

        GameState gameState = new GameState("White", "Black");

        List<Move> result = gameState.filterLegal(board, WHITE, candidates);

        assertTrue(result.isEmpty());
    }

    @Test
    void filterLegalTC02_FilterMultipleCandidateMoves() {
        Board board = new Board(false);

        // Place the White king, White pawn, and Black knight
        King whiteKing = new King(WHITE);
        Pawn whitePawn = new Pawn(WHITE);
        Knight blackKnight = new Knight(BLACK);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(6, 4), whitePawn);
        board.setPiece(new Location(6, 3), blackKnight);

        // Illegal: White king moves onto a square attacked by the knight
        Move illegalMove = new Move(
                new Location(7, 4),
                new Location(7, 5),
                whiteKing,
                null,
                null,
                MoveType.NORMAL
        );

        // Legal: White pawn moves forward without exposing the king
        Move legalMove = new Move(
                new Location(6, 4),
                new Location(5, 4),
                whitePawn,
                null,
                null,
                MoveType.NORMAL
        );

        List<Move> candidates = List.of(illegalMove, legalMove);

        GameState gameState = new GameState("White", "Black");

        List<Move> result = gameState.filterLegal(board, WHITE, candidates);

        assertEquals(List.of(legalMove), result);
    }

    @Test
    void filterLegalTC03_NoCandidateMovesLeaveKingAttacked() {
        Board board = new Board(false);

        // Place both kings and a White pawn
        King whiteKing = new King(WHITE);
        King blackKing = new King(BLACK);
        Pawn whitePawn = new Pawn(WHITE);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(0, 4), blackKing);
        board.setPiece(new Location(6, 4), whitePawn);

        // Move the White pawn forward
        Move legalMove = new Move(
                new Location(6, 4),
                new Location(5, 4),
                whitePawn,
                null,
                null,
                MoveType.NORMAL
        );

        List<Move> candidates = List.of(legalMove);

        GameState gameState = new GameState("White", "Black");

        List<Move> result = gameState.filterLegal(board, WHITE, candidates);

        assertEquals(candidates, result);
    }

    @Test
    void filterLegalTC04_StartingPositionReturnsTwentyLegalMoves() {
        Board board = new Board(true);

        List<Move> candidates = new ArrayList<>();

        // White pawn moves: one-square and two-square advances
        for (int col = 0; col < 8; col++) {
            Piece pawn = board.getPiece(new Location(6, col)).orElse(null);

            candidates.add(new Move(
                    new Location(6, col),
                    new Location(5, col),
                    pawn,
                    null,
                    null,
                    MoveType.NORMAL
            ));

            candidates.add(new Move(
                    new Location(6, col),
                    new Location(4, col),
                    pawn,
                    null,
                    null,
                    MoveType.NORMAL
            ));
        }

        // White knight moves from b1
        Piece b1Knight = board.getPiece(new Location(7, 1)).orElse(null);

        candidates.add(new Move(
                new Location(7, 1),
                new Location(5, 0),
                b1Knight,
                null,
                null,
                MoveType.NORMAL
        ));

        candidates.add(new Move(
                new Location(7, 1),
                new Location(5, 2),
                b1Knight,
                null,
                null,
                MoveType.NORMAL
        ));

        // White knight moves from g1
        Piece g1Knight = board.getPiece(new Location(7, 6)).orElse(null);

        candidates.add(new Move(
                new Location(7, 6),
                new Location(5, 5),
                g1Knight,
                null,
                null,
                MoveType.NORMAL
        ));

        candidates.add(new Move(
                new Location(7, 6),
                new Location(5, 7),
                g1Knight,
                null,
                null,
                MoveType.NORMAL
        ));

        GameState gameState = new GameState("White", "Black");

        List<Move> result = gameState.filterLegal(board, WHITE, candidates);

        assertEquals(20, result.size());
        assertEquals(candidates, result);
    }

    @Test
    void filterLegalTC05_OriginalBoardRemainsUnchanged() {
        Board board = new Board(false);

        // Place both kings and a White pawn
        King whiteKing = new King(WHITE);
        King blackKing = new King(BLACK);
        Pawn whitePawn = new Pawn(WHITE);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(0, 4), blackKing);
        board.setPiece(new Location(6, 4), whitePawn);

        Move move = new Move(
                new Location(6, 4),
                new Location(5, 4),
                whitePawn,
                null,
                null,
                MoveType.NORMAL
        );

        // Capture the board before filtering
        Piece[][] before = board.getSnapshot();

        GameState gameState = new GameState("White", "Black");

        gameState.filterLegal(board, WHITE, List.of(move));

        // Capture the board after filtering
        Piece[][] after = board.getSnapshot();

        // Compare every square on the board
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece beforePiece = before[row][col];
                Piece afterPiece = after[row][col];

                if (beforePiece == null) {
                    assertNull(afterPiece);
                } else {
                    assertNotNull(afterPiece);
                    assertEquals(beforePiece.getClass(), afterPiece.getClass());
                    assertEquals(beforePiece.getColor(), afterPiece.getColor());
                }
            }
        }
    }

    @Test
    void setStatus_InProgress_DoesNotPauseClock() {
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("White", "Black", clock);
        clock.start();

        state.setStatus(Status.IN_PROGRESS);
        setTime(source, 10_000_000_123L);

        assertFalse(state.isGameOver());
        assertRemaining(clock, 50L, 60L);
    }

    @Test
    void createMove_ValidLocations() {
        Board board = EasyMock.createMock(Board.class);

        Location from = new Location(4, 4);
        Location to = new Location(3, 4);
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
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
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
        Location to = new Location(3, 5);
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
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
        for (PieceType pieceType : PieceType.values()) {
            assertEquals(0, gameState.getCapturedPieceCount(WHITE, pieceType));
            assertEquals(0, gameState.getCapturedPieceCount(BLACK, pieceType));
        }

        EasyMock.verify(board);
    }

    @Test
    void createMove_MissingFromLocation() {
        Board board = EasyMock.createMock(Board.class);

        Location to = new Location(6, 4);

        GameState gameState = new GameState("player1", "player2");

        assertThrows(IllegalArgumentException.class, () -> {
            gameState.createMove(board, null, to);
        });
    }

    @Test
    void createMove_MissingToLocation() {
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
        Location to = new Location(6, 4);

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
        Location to = new Location(6, 4);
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

    @Test
    void filterLegalTC06_CandidateListRemainsUnchanged() {
        Board board = new Board(false);

        // Place both kings and two White pawns
        King whiteKing = new King(WHITE);
        King blackKing = new King(BLACK);
        Pawn e2Pawn = new Pawn(WHITE);
        Pawn d2Pawn = new Pawn(WHITE);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(0, 4), blackKing);
        board.setPiece(new Location(6, 4), e2Pawn);
        board.setPiece(new Location(6, 3), d2Pawn);

        // Create two legal pawn moves
        Move e2Move = new Move(
                new Location(6, 4),
                new Location(5, 4),
                e2Pawn,
                null,
                null,
                MoveType.NORMAL
        );

        Move d2Move = new Move(
                new Location(6, 3),
                new Location(5, 3),
                d2Pawn,
                null,
                null,
                MoveType.NORMAL
        );

        List<Move> candidates = new ArrayList<>(List.of(e2Move, d2Move));

        // Save a copy of the original candidate list
        List<Move> originalCandidates = new ArrayList<>(candidates);

        GameState gameState = new GameState("White", "Black");

        List<Move> result = gameState.filterLegal(board, WHITE, candidates);

        // Verify the original candidate list was not modified
        assertEquals(originalCandidates, candidates);

        // Verify the returned list is a separate list
        assertNotSame(candidates, result);

        // Verify both legal moves were retained
        assertEquals(originalCandidates, result);
    }

    @Test
    void hasLegalMoveTC01_WhiteHasLegalMovesAtStartingPosition() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        assertTrue(gameState.hasLegalMove(board, WHITE));
    }

    @Test
    void hasLegalMoveTC02_BlackHasLegalMovesAtStartingPosition() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        assertTrue(gameState.hasLegalMove(board, BLACK));
    }

    @Test
    void hasLegalMoveTC03_CheckmatePositionHasNoLegalMoves() {
        Board board = new Board(false);

        // Place the Black king, White king, and White queen
        King blackKing = new King(BLACK);
        King whiteKing = new King(WHITE);
        Queen whiteQueen = new Queen(WHITE);

        board.setPiece(new Location(0, 0), blackKing);
        board.setPiece(new Location(2, 2), whiteKing);
        board.setPiece(new Location(1, 1), whiteQueen);

        GameState gameState = new GameState("White", "Black");

        assertFalse(gameState.hasLegalMove(board, BLACK));
    }

    @Test
    void hasLegalMoveTC04_StalematePositionHasNoLegalMoves() {
        Board board = new Board(false);

        // Place the Black king, White king, and White queen
        King blackKing = new King(BLACK);
        King whiteKing = new King(WHITE);
        Queen whiteQueen = new Queen(WHITE);

        board.setPiece(new Location(0, 0), blackKing);
        board.setPiece(new Location(2, 2), whiteKing);
        board.setPiece(new Location(1, 2), whiteQueen);

        GameState gameState = new GameState("White", "Black");

        assertFalse(gameState.hasLegalMove(board, BLACK));
    }

    @Test
    void hasLegalMoveTC05_KingInCheckButHasLegalMove() {
        Board board = new Board(false);

        // Place the Black king, White king, and White rook
        King blackKing = new King(BLACK);
        King whiteKing = new King(WHITE);
        Rook whiteRook = new Rook(WHITE);

        board.setPiece(new Location(0, 0), blackKing);
        board.setPiece(new Location(7, 7), whiteKing);
        board.setPiece(new Location(7, 0), whiteRook);

        GameState gameState = new GameState("White", "Black");

        assertTrue(gameState.hasLegalMove(board, BLACK));
    }

    @Test
    void evaluatePositionTC01_StartingPositionIsInProgress() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        gameState.evaluatePosition(board);

        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
    }

    @Test
    void evaluatePositionTC02_PositionResultsInCheckmate() {
        Board board = new Board(false);

        // Place the White king, Black king, and Black queen
        King whiteKing = new King(WHITE);
        King blackKing = new King(BLACK);
        Queen blackQueen = new Queen(BLACK);

        board.setPiece(new Location(0, 0), whiteKing);
        board.setPiece(new Location(2, 2), blackKing);
        board.setPiece(new Location(1, 1), blackQueen);

        GameState gameState = new GameState("White", "Black");

        gameState.evaluatePosition(board);

        assertEquals(Status.CHECKMATE, gameState.getStatus());
    }

    @Test
    void evaluatePositionTC03_PositionResultsInStalemate() {
        Board board = new Board(false);

        // Place the White king, Black king, and Black queen
        King whiteKing = new King(WHITE);
        King blackKing = new King(BLACK);
        Queen blackQueen = new Queen(BLACK);

        board.setPiece(new Location(0, 0), whiteKing);
        board.setPiece(new Location(2, 2), blackKing);
        board.setPiece(new Location(1, 2), blackQueen);

        GameState gameState = new GameState("White", "Black");

        gameState.evaluatePosition(board);

        assertEquals(Status.STALEMATE, gameState.getStatus());
    }

    @Test
    void evaluatePositionTC04_KingInCheckButHasLegalMoves() {
        Board board = new Board(false);

        // Place the White king, Black king, and Black rook
        King whiteKing = new King(WHITE);
        King blackKing = new King(BLACK);
        Rook blackRook = new Rook(BLACK);

        board.setPiece(new Location(0, 0), whiteKing);
        board.setPiece(new Location(7, 7), blackKing);
        board.setPiece(new Location(7, 0), blackRook);

        GameState gameState = new GameState("White", "Black");

        gameState.evaluatePosition(board);

        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
    }

    @Test
    void evaluatePositionTC05_NotInCheckAndHasLegalMoves() {
        Board board = new Board(false);

        // Place both kings and a White pawn
        King whiteKing = new King(WHITE);
        King blackKing = new King(BLACK);
        Pawn whitePawn = new Pawn(WHITE);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(0, 4), blackKing);
        board.setPiece(new Location(6, 4), whitePawn);

        GameState gameState = new GameState("White", "Black");

        gameState.evaluatePosition(board);

        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
    }

    @Test
    void evaluatePositionTC06_CheckStatusIsDerivedFromBoard() {
        Board board = new Board(false);

        // Place the White king and Black king
        King whiteKing = new King(WHITE);
        King blackKing = new King(BLACK);

        board.setPiece(new Location(0, 0), whiteKing);
        board.setPiece(new Location(2, 2), blackKing);

        GameState gameState = new GameState("White", "Black");

        // Keep the initial position live under material adjudication.
        board.setPiece(new Location(5, 7), new Rook(BLACK));
        // Initially, White is not in check
        gameState.evaluatePosition(board);

        assertEquals(Status.IN_PROGRESS, gameState.getStatus());

        // Add a Black queen that places White in checkmate
        Queen blackQueen = new Queen(BLACK);
        board.setPiece(new Location(1, 1), blackQueen);

        gameState.evaluatePosition(board);

        assertEquals(Status.CHECKMATE, gameState.getStatus());
    }
  
    @Test
    void makeMove_EmptySquare() {
        Board board = new Board(false);

        Location from = new Location(4, 4); // left empty
        Location to = new Location(4, 5);

        board.setPiece(new Location(7, 7), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));

        Piece[][] before = board.getSnapshot();

        GameState gameState = new GameState("White", "Black");

        MoveResult actualMoveResult = gameState.makeMove(board, from, to);
        MoveResult expectedMoveResult = new MoveResult(MoveResult.Status.NO_PIECE, null);
        assertEquals(expectedMoveResult, actualMoveResult);

        // Move not applied and state unchanged
        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void makeMove_OpponentPiece() {
        Board board = new Board(false);

        Location from = new Location(4, 4);
        Location to = new Location(5, 4); // a legal Black pawn step, but it is White's turn
        Pawn opponentPawn = new Pawn(BLACK);

        board.setPiece(new Location(7, 7), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(from, opponentPawn);

        Piece[][] before = board.getSnapshot();

        GameState gameState = new GameState("White", "Black");

        MoveResult actualMoveResult = gameState.makeMove(board, from, to);

        MoveResult expectedMoveResult = new MoveResult(MoveResult.Status.NOT_YOUR_PIECE, null);
        assertEquals(expectedMoveResult, actualMoveResult);

        // Move not applied and state unchanged (White is still to move)
        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void makeMove_InvalidDestination() {
        // Real board: the pawn's pseudo-legal destinations come from the board itself
        Board board = new Board(false);

        Location from = new Location(4, 4);
        Location to = new Location(2, 2); // two rows and two columns away: unreachable for a pawn
        Pawn allyPawn = new Pawn(WHITE);

        board.setPiece(new Location(7, 7), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(from, allyPawn);

        Piece[][] before = board.getSnapshot();

        GameState gameState = new GameState("White", "Black");

        MoveResult actualMoveResult = gameState.makeMove(board, from, to);

        MoveResult expectedMoveResult = new MoveResult(MoveResult.Status.ILLEGAL_MOVE, null);
        assertEquals(expectedMoveResult, actualMoveResult);

        // Move not applied and state unchanged
        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void makeMove_LeavesKingAttacked() {
        Board board = new Board(false);

        // The king is safe where it stands, but the square beside it is attacked by the knight
        Location from = new Location(7, 4);
        Location to = new Location(7, 5);
        King whiteKing = new King(WHITE);
        Knight blackKnight = new Knight(BLACK);

        board.setPiece(from, whiteKing);
        board.setPiece(new Location(5, 6), blackKnight); // attacks (7, 5), not (7, 4)

        Piece[][] before = board.getSnapshot();

        GameState gameState = new GameState("White", "Black");

        MoveResult actualMoveResult = gameState.makeMove(board, from, to);

        MoveResult expectedMoveResult = new MoveResult(MoveResult.Status.ILLEGAL_MOVE, null);
        assertEquals(expectedMoveResult, actualMoveResult);

        // Move not applied and state unchanged
        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void makeMove_GameOver() {
        Board board = new Board(false);
        Location from = new Location(4, 4);
        Location to = new Location(3, 4); // would be a legal pawn step in an active game
        Pawn allyPawn = new Pawn(WHITE);

        board.setPiece(new Location(7, 7), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(from, allyPawn);

        Piece[][] before = board.getSnapshot();

        GameState gameState = new GameState("White", "Black");
        gameState.setStatus(Status.COMPLETE);

        MoveResult actualMoveResult = gameState.makeMove(board, from, to);

        MoveResult expectedMoveResult = new MoveResult(MoveResult.Status.GAME_OVER, null);
        assertEquals(expectedMoveResult, actualMoveResult);

        // Move not applied and state unchanged
        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.COMPLETE);
    }

    @Test
    void makeMove_ValidMove_NoCapture() {
        Board board = new Board(false);
        Location from = new Location(4, 4);
        Location to = new Location(3, 4);
        Pawn allyPawn = new Pawn(WHITE);

        board.setPiece(new Location(7, 7), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(from, allyPawn);

        Move appliedMove = new Move(from, to, allyPawn, null, null, MoveType.NORMAL);

        GameState gameState = new GameState("White", "Black");

        MoveResult actualMoveResult = gameState.makeMove(board, from, to);

        MoveResult expectedMoveResult = new MoveResult(MoveResult.Status.SUCCESS, appliedMove);
        assertEquals(expectedMoveResult, actualMoveResult);

        // Move applied to the board
        assertTrue(board.getPiece(from).isEmpty());
        Piece movedPiece = board.getPiece(to).orElseThrow();
        assertEquals(Pawn.class, movedPiece.getClass());
        assertEquals(WHITE, movedPiece.getColor());

        // Turn passes to Black, move recorded, nothing captured
        assertEquals("Black", gameState.getActivePlayerName());
        assertEquals(List.of(appliedMove), gameState.getMoveHistory());
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
        for (PieceType pieceType : PieceType.values()) {
            assertEquals(0, gameState.getCapturedPieceCount(WHITE, pieceType));
            assertEquals(0, gameState.getCapturedPieceCount(BLACK, pieceType));
        }
    }

    @Test
    void makeMove_ValidMove_Capture() {
        Board board = new Board(false);
        Location from = new Location(4, 4);
        Location to = new Location(3, 5);
        Pawn allyPawn = new Pawn(WHITE);
        Pawn opponentPawn = new Pawn(BLACK);

        board.setPiece(new Location(7, 7), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(from, allyPawn);
        board.setPiece(to, opponentPawn);

        Move appliedMove = new Move(from, to, allyPawn, opponentPawn, null, MoveType.NORMAL);

        GameState gameState = new GameState("White", "Black");

        MoveResult actualMoveResult = gameState.makeMove(board, from, to);

        MoveResult expectedMoveResult = new MoveResult(MoveResult.Status.SUCCESS, appliedMove);
        assertEquals(expectedMoveResult, actualMoveResult);

        // White pawn now stands where the Black pawn was
        assertTrue(board.getPiece(from).isEmpty());
        Piece movedPiece = board.getPiece(to).orElseThrow();
        assertEquals(Pawn.class, movedPiece.getClass());
        assertEquals(WHITE, movedPiece.getColor());

        // Turn passes to Black and the move is recorded
        assertEquals("Black", gameState.getActivePlayerName());
        assertEquals(List.of(appliedMove), gameState.getMoveHistory());
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());

        // GameState.makeMove files a capture under the captured piece's color,
        // so the Black pawn White just took counts toward BLACK
        for (PieceType pieceType : PieceType.values()) {
            int expectedWhiteCount = (pieceType == PieceType.PAWN) ? 1 : 0;
            assertEquals(expectedWhiteCount, gameState.getCapturedPieceCount(WHITE, pieceType));
            assertEquals(0, gameState.getCapturedPieceCount(BLACK, pieceType));
        }
    }

    @Test
    void makeMove_WhiteDoublePawnAdvance_SetsEnPassantTarget() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult result = gameState.makeMove(
                board, new Location(6, 4), new Location(4, 4));

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        assertEquals(Optional.of(new Location(5, 4)), gameState.getEnPassantTarget());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(1, gameState.getFullmoveNumber());
        assertEquals("Bob", gameState.getActivePlayerName());
    }

    @Test
    void makeMove_BlackDoublePawnAdvance_ReplacesEnPassantTarget() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult whiteResult = gameState.makeMove(
                board, new Location(6, 4), new Location(4, 4));

        assertEquals(MoveResult.Status.SUCCESS, whiteResult.getStatus());
        assertEquals(Optional.of(new Location(5, 4)), gameState.getEnPassantTarget());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(1, gameState.getFullmoveNumber());

        MoveResult blackResult = gameState.makeMove(
                board, new Location(1, 4), new Location(3, 4));

        assertEquals(MoveResult.Status.SUCCESS, blackResult.getStatus());
        assertEquals(Optional.of(new Location(2, 4)), gameState.getEnPassantTarget());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertEquals("Alice", gameState.getActivePlayerName());
    }

    @Test
    void makeMove_DoublePawnAdvancesAtFileBoundaries_SetsEnPassantTargets() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult whiteResult = gameState.makeMove(
                board, new Location(6, 0), new Location(4, 0));

        assertEquals(MoveResult.Status.SUCCESS, whiteResult.getStatus());
        assertEquals(Optional.of(new Location(5, 0)), gameState.getEnPassantTarget());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(1, gameState.getFullmoveNumber());

        MoveResult blackResult = gameState.makeMove(
                board, new Location(1, 7), new Location(3, 7));

        assertEquals(MoveResult.Status.SUCCESS, blackResult.getStatus());
        assertEquals(Optional.of(new Location(2, 7)), gameState.getEnPassantTarget());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
    }

    @Test
    void makeMove_WhiteKnightMove_IncrementsHalfmoveClock() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult result = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5));

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        assertEquals(1, gameState.getHalfmoveClock());
        assertEquals(1, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
    }

    @Test
    void makeMove_ConsecutiveQuietMoves_IncrementsMoveCounters() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult firstResult = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5));

        assertEquals(MoveResult.Status.SUCCESS, firstResult.getStatus());
        assertEquals(1, gameState.getHalfmoveClock());
        assertEquals(1, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        MoveResult secondResult = gameState.makeMove(
                board, new Location(0, 6), new Location(2, 5));

        assertEquals(MoveResult.Status.SUCCESS, secondResult.getStatus());
        assertEquals(2, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        MoveResult thirdResult = gameState.makeMove(
                board, new Location(7, 1), new Location(5, 2));

        assertEquals(MoveResult.Status.SUCCESS, thirdResult.getStatus());
        assertEquals(3, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
    }

    @Test
    void makeMove_WhitePawnAdvance_ResetsHalfmoveClock() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult firstResult = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5));
        assertEquals(MoveResult.Status.SUCCESS, firstResult.getStatus());

        MoveResult secondResult = gameState.makeMove(
                board, new Location(0, 6), new Location(2, 5));
        assertEquals(MoveResult.Status.SUCCESS, secondResult.getStatus());

        assertEquals(2, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        MoveResult pawnResult = gameState.makeMove(
                board, new Location(6, 4), new Location(5, 4));

        assertEquals(MoveResult.Status.SUCCESS, pawnResult.getStatus());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
    }

    @Test
    void makeMove_BlackSinglePawnAdvance_ClearsEnPassantTarget() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult whiteResult = gameState.makeMove(
                board, new Location(6, 4), new Location(4, 4));

        assertEquals(MoveResult.Status.SUCCESS, whiteResult.getStatus());
        assertEquals(Optional.of(new Location(5, 4)),
                gameState.getEnPassantTarget());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(1, gameState.getFullmoveNumber());

        MoveResult blackResult = gameState.makeMove(
                board, new Location(1, 4), new Location(2, 4));

        assertEquals(MoveResult.Status.SUCCESS, blackResult.getStatus());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
    }

    @Test
    void makeMove_NonPawnMove_ClearsEnPassantTarget() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult whiteResult = gameState.makeMove(
                board, new Location(6, 4), new Location(4, 4));

        assertEquals(MoveResult.Status.SUCCESS, whiteResult.getStatus());
        assertEquals(Optional.of(new Location(5, 4)),
                gameState.getEnPassantTarget());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(1, gameState.getFullmoveNumber());

        MoveResult blackResult = gameState.makeMove(
                board, new Location(0, 6), new Location(2, 5));

        assertEquals(MoveResult.Status.SUCCESS, blackResult.getStatus());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
        assertEquals(1, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
    }

    @Test
    void makeMove_DoublePawnAdvance_ResetsHalfmoveClock() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult firstResult = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5));
        assertEquals(MoveResult.Status.SUCCESS, firstResult.getStatus());

        MoveResult secondResult = gameState.makeMove(
                board, new Location(0, 6), new Location(2, 5));
        assertEquals(MoveResult.Status.SUCCESS, secondResult.getStatus());

        assertEquals(2, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        MoveResult pawnResult = gameState.makeMove(
                board, new Location(6, 4), new Location(4, 4));

        assertEquals(MoveResult.Status.SUCCESS, pawnResult.getStatus());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertEquals(Optional.of(new Location(5, 4)),
                gameState.getEnPassantTarget());
    }

    @Test
    void makeMove_PawnCapture_ResetsHalfmoveClock() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult firstResult = gameState.makeMove(
                board, new Location(6, 4), new Location(4, 4));
        assertEquals(MoveResult.Status.SUCCESS, firstResult.getStatus());

        MoveResult secondResult = gameState.makeMove(
                board, new Location(1, 3), new Location(3, 3));
        assertEquals(MoveResult.Status.SUCCESS, secondResult.getStatus());

        MoveResult thirdResult = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5));
        assertEquals(MoveResult.Status.SUCCESS, thirdResult.getStatus());

        MoveResult fourthResult = gameState.makeMove(
                board, new Location(0, 1), new Location(2, 2));
        assertEquals(MoveResult.Status.SUCCESS, fourthResult.getStatus());

        assertEquals(2, gameState.getHalfmoveClock());
        assertEquals(3, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        MoveResult captureResult = gameState.makeMove(
                board, new Location(4, 4), new Location(3, 3));

        assertEquals(MoveResult.Status.SUCCESS, captureResult.getStatus());
        assertTrue(captureResult.getMove().orElseThrow()
                .getCapturedPiece().isPresent());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(3, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
    }

    @Test
    void makeMove_WhiteNonPawnCapture_ResetsHalfmoveClock() {
        Board board = new Board(false);
        GameState gameState = new GameState("Alice", "Bob");

        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(7, 6), new Knight(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));
        board.setPiece(new Location(0, 1), new Knight(BLACK));
        board.setPiece(new Location(3, 4), new Pawn(BLACK));

        MoveResult whiteResult = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5));
        assertEquals(MoveResult.Status.SUCCESS, whiteResult.getStatus());

        MoveResult blackResult = gameState.makeMove(
                board, new Location(0, 1), new Location(2, 2));
        assertEquals(MoveResult.Status.SUCCESS, blackResult.getStatus());

        assertEquals(2, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        MoveResult captureResult = gameState.makeMove(
                board, new Location(5, 5), new Location(3, 4));

        assertEquals(MoveResult.Status.SUCCESS, captureResult.getStatus());
        assertTrue(captureResult.getMove().orElseThrow()
                .getCapturedPiece().isPresent());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
    }

    @Test
    void makeMove_BlackNonPawnCapture_UpdatesMoveCounters() {
        Board board = new Board(false);
        GameState gameState = new GameState("Alice", "Bob");

        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(7, 6), new Knight(WHITE));
        board.setPiece(new Location(4, 3), new Pawn(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));
        board.setPiece(new Location(0, 1), new Knight(BLACK));

        MoveResult firstResult = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5));
        assertEquals(MoveResult.Status.SUCCESS, firstResult.getStatus());

        MoveResult secondResult = gameState.makeMove(
                board, new Location(0, 1), new Location(2, 2));
        assertEquals(MoveResult.Status.SUCCESS, secondResult.getStatus());

        MoveResult thirdResult = gameState.makeMove(
                board, new Location(5, 5), new Location(3, 6));
        assertEquals(MoveResult.Status.SUCCESS, thirdResult.getStatus());

        assertEquals(3, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        MoveResult captureResult = gameState.makeMove(
                board, new Location(2, 2), new Location(4, 3));

        assertEquals(MoveResult.Status.SUCCESS, captureResult.getStatus());
        assertTrue(captureResult.getMove().orElseThrow()
                .getCapturedPiece().isPresent());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(3, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
        assertEquals("Alice", gameState.getActivePlayerName());
    }

    @Test
    void makeMove_BlackPawnAdvance_ResetsHalfmoveClock() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult firstResult = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5));
        assertEquals(MoveResult.Status.SUCCESS, firstResult.getStatus());

        MoveResult secondResult = gameState.makeMove(
                board, new Location(0, 6), new Location(2, 5));
        assertEquals(MoveResult.Status.SUCCESS, secondResult.getStatus());

        MoveResult thirdResult = gameState.makeMove(
                board, new Location(7, 1), new Location(5, 2));
        assertEquals(MoveResult.Status.SUCCESS, thirdResult.getStatus());

        assertEquals(3, gameState.getHalfmoveClock());
        assertEquals(2, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        MoveResult pawnResult = gameState.makeMove(
                board, new Location(1, 4), new Location(2, 4));

        assertEquals(MoveResult.Status.SUCCESS, pawnResult.getStatus());
        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(3, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());
    }

    @Test
    void makeMove_EmptySource_PreservesBookkeeping() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);
        assertSuccessfulMove(board, gameState, 1, 4, 3, 4);

        assertBookkeeping(gameState, 0, 2,
                Optional.of(new Location(2, 4)));

        assertRejectedMovePreservesState(
                board, gameState,
                new Location(5, 4),
                new Location(4, 4),
                MoveResult.Status.NO_PIECE);
    }

    @Test
    void makeMove_WrongColorPiece_PreservesBookkeeping() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);
        assertSuccessfulMove(board, gameState, 1, 4, 3, 4);

        assertBookkeeping(gameState, 0, 2,
                Optional.of(new Location(2, 4)));
        assertEquals("Alice", gameState.getActivePlayerName());

        assertRejectedMovePreservesState(
                board, gameState,
                new Location(0, 6),
                new Location(2, 5),
                MoveResult.Status.NOT_YOUR_PIECE);
    }

    @Test
    void makeMove_ThreeRankPawnAdvance_PreservesBookkeeping() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);
        assertSuccessfulMove(board, gameState, 1, 4, 3, 4);

        assertBookkeeping(gameState, 0, 2,
                Optional.of(new Location(2, 4)));

        assertRejectedMovePreservesState(
                board, gameState,
                new Location(6, 3),
                new Location(3, 3),
                MoveResult.Status.ILLEGAL_MOVE);
    }

    @Test
    void makeMove_LeavesKingAttacked_PreservesBookkeeping() {
        Board board = new Board(false);
        GameState gameState = new GameState("Alice", "Bob");

        board.setPiece(new Location(7, 7), new King(WHITE));
        board.setPiece(new Location(7, 4), new Rook(WHITE));
        board.setPiece(new Location(6, 0), new Pawn(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));

        Rook blackRook = new Rook(BLACK);
        Location from = new Location(1, 4);
        Location to = new Location(1, 5);

        board.setPiece(from, blackRook);

        assertSuccessfulMove(board, gameState, 6, 0, 4, 0);

        assertBookkeeping(gameState, 0, 1,
                Optional.of(new Location(5, 0)));

        assertEquals("Bob", gameState.getActivePlayerName());
        assertFalse(board.isKingAttacked(BLACK));

        assertTrue(blackRook.getPseudoLegalDestinations(board, from)
                .contains(to));

        assertRejectedMovePreservesState(
                board, gameState, from, to,
                MoveResult.Status.ILLEGAL_MOVE);
    }

    @Test
    void makeMove_CompletedGame_PreservesBookkeeping() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);
        assertSuccessfulMove(board, gameState, 1, 4, 3, 4);

        assertBookkeeping(gameState, 0, 2,
                Optional.of(new Location(2, 4)));

        gameState.setStatus(Status.COMPLETE);

        assertRejectedMovePreservesState(
                board, gameState,
                new Location(7, 6),
                new Location(5, 5),
                MoveResult.Status.GAME_OVER);
    }

    @Test
    void makeMove_ZeroDistanceMove_PreservesPositiveHalfmoveClock() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        assertSuccessfulMove(board, gameState, 7, 6, 5, 5);
        assertSuccessfulMove(board, gameState, 0, 6, 2, 5);

        assertBookkeeping(gameState, 2, 2, Optional.empty());

        assertRejectedMovePreservesState(
                board, gameState,
                new Location(6, 3),
                new Location(6, 3),
                MoveResult.Status.ILLEGAL_MOVE);
    }

    @Test
    void updateCountersAndEnPassant_EnPassantCapture_ClearsTarget() {
        Board board = new Board(false);
        GameState gameState = new GameState("Alice", "Bob");

        Pawn whitePawn = new Pawn(WHITE);
        Pawn blackPawn = new Pawn(BLACK);

        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(3, 4), whitePawn);
        board.setPiece(new Location(7, 6), new Knight(WHITE));

        board.setPiece(new Location(0, 4), new King(BLACK));
        board.setPiece(new Location(1, 3), blackPawn);

        assertSuccessfulMove(board, gameState, 7, 6, 5, 5);
        assertSuccessfulMove(board, gameState, 1, 3, 3, 3);

        assertBookkeeping(gameState, 0, 2,
                Optional.of(new Location(2, 3)));
        assertEquals("Alice", gameState.getActivePlayerName());

        Move enPassantMove = new Move(
                new Location(3, 4),
                new Location(2, 3),
                whitePawn,
                blackPawn,
                null,
                MoveType.EN_PASSANT,
                null,
                new Location(3, 3));

        gameState.updateCountersAndEnPassant(enPassantMove);

        assertBookkeeping(gameState, 0, 2, Optional.empty());
        assertEquals("Alice", gameState.getActivePlayerName());
    }

    @Test
    void updateCountersAndEnPassant_Castling_IncrementsHalfmoveClock() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        assertSuccessfulMove(board, gameState, 7, 6, 5, 5);
        assertSuccessfulMove(board, gameState, 0, 6, 2, 5);

        assertSuccessfulMove(board, gameState, 6, 4, 5, 4);
        assertSuccessfulMove(board, gameState, 1, 4, 2, 4);

        assertSuccessfulMove(board, gameState, 7, 5, 6, 4);
        assertSuccessfulMove(board, gameState, 0, 5, 1, 4);

        assertBookkeeping(gameState, 2, 4, Optional.empty());
        assertEquals("Alice", gameState.getActivePlayerName());

        Location kingFrom = new Location(7, 4);
        Location kingTo = new Location(7, 6);

        Piece whiteKing = board.getPiece(kingFrom).orElseThrow();

        RookMovement rookMovement = new RookMovement(
                new Location(7, 7),
                new Location(7, 5));

        Move castleMove = new Move(
                kingFrom,
                kingTo,
                whiteKing,
                null,
                null,
                MoveType.CASTLE,
                rookMovement);

        gameState.updateCountersAndEnPassant(castleMove);

        assertBookkeeping(gameState, 3, 4, Optional.empty());
        assertEquals("Alice", gameState.getActivePlayerName());
    }

    @Test
    void makeMove23_SuccessfulMoveUpdatesStatus() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(6, 4); // e2
        Location to = new Location(4, 4);   // e4
        Pawn pawn = (Pawn) board.getPiece(from).orElseThrow();

        Move expectedMove = new Move(
                from, to, pawn, null, null, MoveType.NORMAL
        );

        MoveResult actual = gameState.makeMove(board, from, to);

        assertEquals(new MoveResult(MoveResult.Status.SUCCESS, expectedMove), actual);
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
        assertEquals("Black", gameState.getActivePlayerName());
    }

    @Test
    void makeMove24_SuccessfulMoveResultsInCheck() {
        Board board = new Board(false);

        King whiteKing = new King(WHITE);
        Rook whiteRook = new Rook(WHITE);
        King blackKing = new King(BLACK);
        Rook blackRook = new Rook(BLACK);

        board.setPiece(new Location(7, 4), whiteKing); // e1
        board.setPiece(new Location(7, 0), whiteRook); // a1
        board.setPiece(new Location(0, 4), blackKing); // e8
        board.setPiece(new Location(0, 7), blackRook); // h8

        GameState gameState = new GameState("White", "Black");

        Location from = new Location(7, 0); // a1
        Location to = new Location(0, 0);   // a8

        Move expectedMove = new Move(
                from, to, whiteRook, null, null, MoveType.NORMAL
        );

        MoveResult actual = gameState.makeMove(board, from, to);

        assertEquals(new MoveResult(MoveResult.Status.SUCCESS, expectedMove), actual);
        assertTrue(board.isKingAttacked(BLACK));
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
        assertEquals("Black", gameState.getActivePlayerName());
    }

    @Test
    void makeMove25_SuccessfulMoveResultsInCheckmate() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");

        // White f2-f3
        assertEquals(
                MoveResult.Status.SUCCESS,
                gameState.makeMove(board, new Location(6, 5), new Location(5, 5))
                        .getStatus()
        );

        // Black e7-e5
        assertEquals(
                MoveResult.Status.SUCCESS,
                gameState.makeMove(board, new Location(1, 4), new Location(3, 4))
                        .getStatus()
        );

        // White g2-g4
        assertEquals(
                MoveResult.Status.SUCCESS,
                gameState.makeMove(board, new Location(6, 6), new Location(4, 6))
                        .getStatus()
        );

        // Black Qd8-h4
        MoveResult actual = gameState.makeMove(
                board, new Location(0, 3), new Location(4, 7)
        );

        assertEquals(MoveResult.Status.SUCCESS, actual.getStatus());
        assertEquals(Status.CHECKMATE, gameState.getStatus());
        assertEquals("White", gameState.getActivePlayerName());
    }

    @Test
    void makeMove26_SuccessfulMoveResultsInStalemate() {
        Board board = new Board(false);

        King blackKing = new King(BLACK);
        King whiteKing = new King(WHITE);
        Queen whiteQueen = new Queen(WHITE);

        board.setPiece(new Location(0, 0), blackKing);
        board.setPiece(new Location(2, 2), whiteKing);
        board.setPiece(new Location(2, 1), whiteQueen);

        GameState gameState = new GameState("White", "Black");

        Location from = new Location(2, 1);
        Location to = new Location(1, 2);

        Move expectedMove = new Move(
                from, to, whiteQueen, null, null, MoveType.NORMAL
        );

        MoveResult actual = gameState.makeMove(board, from, to);

        assertEquals(new MoveResult(MoveResult.Status.SUCCESS, expectedMove), actual);
        assertEquals(Status.STALEMATE, gameState.getStatus());
        assertEquals("Black", gameState.getActivePlayerName());
    }

    @Test
    void makeMove27_RejectedMovePreservesStatus() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");

        Piece[][] before = board.getSnapshot();

        // White e2-e5 is an illegal three-rank pawn advance.
        MoveResult actual = gameState.makeMove(
                board, new Location(6, 4), new Location(3, 4)
        );

        assertEquals(
                new MoveResult(MoveResult.Status.ILLEGAL_MOVE, null),
                actual
        );
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void makeMove28_CheckmatedPlayerCannotMakeMove() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");

        // Set up Fool's Mate.
        gameState.makeMove(board, new Location(6, 5), new Location(5, 5));
        gameState.makeMove(board, new Location(1, 4), new Location(3, 4));
        gameState.makeMove(board, new Location(6, 6), new Location(4, 6));
        gameState.makeMove(board, new Location(0, 3), new Location(4, 7));

        assertEquals(Status.CHECKMATE, gameState.getStatus());

        Piece[][] before = board.getSnapshot();
        List<Move> historyBefore = new ArrayList<>(gameState.getMoveHistory());

        // White attempts to move after being checkmated.
        MoveResult actual = gameState.makeMove(
                board, new Location(6, 7), new Location(5, 7)
        );

        assertEquals(
                new MoveResult(MoveResult.Status.GAME_OVER, null),
                actual
        );
        assertEquals(Status.CHECKMATE, gameState.getStatus());
        assertEquals("White", gameState.getActivePlayerName());
        assertEquals(historyBefore, gameState.getMoveHistory());
        assertBoardUnchanged(before, board.getSnapshot());
    }

    @Test
    void makeMove29_StalematedPlayerCannotMakeMove() {
        Board board = new Board(false);

        King blackKing = new King(BLACK);
        King whiteKing = new King(WHITE);
        Queen whiteQueen = new Queen(WHITE);

        board.setPiece(new Location(0, 0), blackKing);
        board.setPiece(new Location(2, 2), whiteKing);
        board.setPiece(new Location(2, 1), whiteQueen);

        GameState gameState = new GameState("White", "Black");

        // White's move creates stalemate.
        gameState.makeMove(board, new Location(2, 1), new Location(1, 2));

        assertEquals(Status.STALEMATE, gameState.getStatus());

        Piece[][] before = board.getSnapshot();
        List<Move> historyBefore = new ArrayList<>(gameState.getMoveHistory());

        // Black attempts to move after being stalemated.
        MoveResult actual = gameState.makeMove(
                board, new Location(0, 0), new Location(0, 1)
        );

        assertEquals(
                new MoveResult(MoveResult.Status.GAME_OVER, null),
                actual
        );
        assertEquals(Status.STALEMATE, gameState.getStatus());
        assertEquals("Black", gameState.getActivePlayerName());
        assertEquals(historyBefore, gameState.getMoveHistory());
        assertBoardUnchanged(before, board.getSnapshot());
    }

    @Test
    void makeMove_WhiteLegalMove_SwitchesInjectedClock() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        setTime(timeSource, 2_000_000_000L);

        Location from = new Location(6, 4);
        Location to = new Location(4, 4);

        MoveResult result = gameState.makeMove(board, from, to);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        assertEquals("Bob", gameState.getActivePlayerName());
        assertEquals(List.of(result.getMove().orElseThrow()),
                gameState.getMoveHistory());

        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 5_000_000_000L);

        assertRemaining(clock, 178L, 177L);
    }

    @Test
    void makeMove_BlackLegalMove_SwitchesClockBackToWhite() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);

        setTime(timeSource, 5_000_000_000L);
        assertSuccessfulMove(board, gameState, 1, 4, 3, 4);

        assertEquals("Alice", gameState.getActivePlayerName());
        assertEquals(2, gameState.getMoveHistory().size());
        assertRemaining(clock, 178L, 177L);

        setTime(timeSource, 6_000_000_000L);

        assertRemaining(clock, 177L, 177L);
    }

    @Test
    void makeMove_LegalCapture_SwitchesClock() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);

        setTime(timeSource, 5_000_000_000L);
        assertSuccessfulMove(board, gameState, 1, 3, 3, 3);

        setTime(timeSource, 9_000_000_000L);

        MoveResult result = gameState.makeMove(
                board, new Location(4, 4), new Location(3, 3));

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        assertEquals("Bob", gameState.getActivePlayerName());
        assertEquals(3, gameState.getMoveHistory().size());

        Move move = result.getMove().orElseThrow();
        Piece captured = move.getCapturedPiece().orElseThrow();

        assertEquals(PieceType.PAWN, captured.getType());
        assertEquals(BLACK, captured.getColor());
        assertEquals(1,
                gameState.getCapturedPieceCount(WHITE, PieceType.PAWN));

        assertRemaining(clock, 174L, 177L);

        setTime(timeSource, 10_000_000_000L);

        assertRemaining(clock, 174L, 176L);
    }

    @Test
    void makeMove_PausedClock_SwitchesWithoutResuming() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        clock.pause();

        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);

        assertEquals("Bob", gameState.getActivePlayerName());
        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 7_000_000_000L);

        assertRemaining(clock, 178L, 180L);

        clock.start();

        setTime(timeSource, 10_000_000_000L);

        assertRemaining(clock, 178L, 177L);
    }

    @Test
    void makeMove_UntimedGame_PreservesUnlimitedTime() {
        LongSupplier timeSource = EasyMock.mock(LongSupplier.class);
        EasyMock.replay(timeSource);

        GameClock clock = new GameClock(0, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        assertRemaining(clock, -1L, -1L);

        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);

        assertEquals("Bob", gameState.getActivePlayerName());
        assertRemaining(clock, -1L, -1L);

        assertSuccessfulMove(board, gameState, 1, 4, 3, 4);

        assertEquals("Alice", gameState.getActivePlayerName());
        assertEquals(2, gameState.getMoveHistory().size());
        assertRemaining(clock, -1L, -1L);
        assertFalse(clock.isTimed());

        EasyMock.verify(timeSource);
    }

    @Test
    void makeMove_LegacyConstructor_AllowsLegalMove() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);

        assertEquals("Bob", gameState.getActivePlayerName());
        assertEquals(1, gameState.getMoveHistory().size());
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
    }

    @Test
    void constructor_NullClock_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new GameState("Alice", "Bob", null));
    }

    @Test
    void makeMove_EmptySource_DoesNotSwitchClock() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        assertRejectedMovePreservesClock(
                board, gameState, clock, timeSource,
                new Location(5, 4),
                new Location(4, 4),
                MoveResult.Status.NO_PIECE,
                2_000_000_000L);

        assertRemaining(clock, 178L, 180L);
        assertEquals("Alice", gameState.getActivePlayerName());
        assertTrue(gameState.getMoveHistory().isEmpty());

        setTime(timeSource, 5_000_000_000L);

        assertRemaining(clock, 175L, 180L);
    }

    @Test
    void makeMove_WrongColor_DoesNotSwitchClock() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        assertRejectedMovePreservesClock(
                board, gameState, clock, timeSource,
                new Location(1, 4),
                new Location(3, 4),
                MoveResult.Status.NOT_YOUR_PIECE,
                2_000_000_000L);

        assertRemaining(clock, 178L, 180L);
        assertEquals("Alice", gameState.getActivePlayerName());
        assertTrue(gameState.getMoveHistory().isEmpty());

        setTime(timeSource, 5_000_000_000L);

        assertRemaining(clock, 175L, 180L);
    }

    @Test
    void makeMove_IllegalDestination_DoesNotSwitchClock() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        assertRejectedMovePreservesClock(
                board, gameState, clock, timeSource,
                new Location(6, 4),
                new Location(3, 4),
                MoveResult.Status.ILLEGAL_MOVE,
                2_000_000_000L);

        assertRemaining(clock, 178L, 180L);
        assertEquals("Alice", gameState.getActivePlayerName());
        assertTrue(gameState.getMoveHistory().isEmpty());

        setTime(timeSource, 5_000_000_000L);

        assertRemaining(clock, 175L, 180L);
    }

    @Test
    void makeMove_ExposesOwnKing_DoesNotSwitchClock() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(false);
        GameState gameState = new GameState("Alice", "Bob", clock);

        board.setPiece(new Location(7, 7), new King(WHITE));
        board.setPiece(new Location(7, 4), new Rook(WHITE));
        board.setPiece(new Location(6, 0), new Pawn(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));
        board.setPiece(new Location(1, 4), new Rook(BLACK));

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        assertSuccessfulMove(board, gameState, 6, 0, 4, 0);

        Location from = new Location(1, 4);
        Location to = new Location(1, 5);

        Piece blackRook = board.getPiece(from).orElseThrow();

        assertTrue(blackRook.getPseudoLegalDestinations(board, from)
                .contains(to));

        assertRejectedMovePreservesClock(
                board, gameState, clock, timeSource,
                from, to,
                MoveResult.Status.ILLEGAL_MOVE,
                5_000_000_000L);

        assertEquals("Bob", gameState.getActivePlayerName());
        assertEquals(1, gameState.getMoveHistory().size());
        assertRemaining(clock, 178L, 177L);

        setTime(timeSource, 6_000_000_000L);

        assertRemaining(clock, 178L, 176L);
    }

    @Test
    void makeMove_CompletedGame_DoesNotTouchClock() {
        assertGameOverPreservesClock(Status.COMPLETE);
    }

    @Test
    void makeMove_CheckmatedGame_DoesNotTouchClock() {
        assertGameOverPreservesClock(Status.CHECKMATE);
    }

    @Test
    void makeMove_StalematedGame_DoesNotTouchClock() {
        assertGameOverPreservesClock(Status.STALEMATE);
    }

    @Test
    void makeMove_SuccessfulMove_SamplesBeforeApplyingAndRecording() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        Location from = new Location(6, 4);
        Location to = new Location(4, 4);

        clock.start();

        EasyMock.reset(timeSource);

        EasyMock.expect(timeSource.getAsLong()).andAnswer(() -> {
            assertEquals(new Pawn(WHITE), board.getPiece(from).orElseThrow());
            assertTrue(board.getPiece(to).isEmpty());
            assertTrue(gameState.getMoveHistory().isEmpty());
            assertEquals("Alice", gameState.getActivePlayerName());
            return 2_000_000_000L;
        }).times(2);

        EasyMock.replay(timeSource);

        MoveResult result = gameState.makeMove(board, from, to);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        EasyMock.verify(timeSource);
        assertTrue(board.getPiece(from).isEmpty());
        assertEquals(new Pawn(WHITE), board.getPiece(to).orElseThrow());
        assertEquals(1, gameState.getMoveHistory().size());
        Move recordedMove = gameState.getMoveHistory().get(0);
        assertEquals(from, recordedMove.getFrom());
        assertEquals(to, recordedMove.getTo());
        assertEquals(MoveType.NORMAL, recordedMove.getMoveType());

        assertEquals(result.getMove().orElseThrow(),
                gameState.getMoveHistory().get(0));

        assertEquals("Bob", gameState.getActivePlayerName());

        setTime(timeSource, 5_000_000_000L);

        assertRemaining(clock, 178L, 177L);
    }

    @Test
    void getLegalDestinations_WhitePawnStart() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        List<Location> actualLegalDestinations = gameState.getLegalDestinations(board, new Location(6, 0));
        List<Location> expectedLegalDestinations = new ArrayList<>(List.of(new Location(5, 0), new Location(4, 0)));

        assertEquals(expectedLegalDestinations, actualLegalDestinations);
    }

    @Test
    void getLegalDestinations_WhiteRookStart() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        List<Location> actualLegalDestinations = gameState.getLegalDestinations(board, new Location(7, 0));

        assertEquals(0, actualLegalDestinations.size());
    }

    @Test
    void getLegalDestinations_WhiteBishopStart() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        List<Location> actualLegalDestinations = gameState.getLegalDestinations(board, new Location(7, 2));

        assertEquals(0, actualLegalDestinations.size());
    }

    @Test
    void getLegalDestinations_WhiteQueenStart() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        List<Location> actualLegalDestinations = gameState.getLegalDestinations(board, new Location(7, 3));

        assertEquals(0, actualLegalDestinations.size());
    }

    @Test
    void getLegalDestinations_WhiteKingStart() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        List<Location> actualLegalDestinations = gameState.getLegalDestinations(board, new Location(7, 4));

        assertEquals(0, actualLegalDestinations.size());
    }

    @Test
    void getLegalDestinations_BlackPieceStart() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        List<Location> actualLegalDestinations = gameState.getLegalDestinations(board, new Location(1, 0));

        assertEquals(0, actualLegalDestinations.size());
    }

    @Test
    void getLegalDestinations_EmptySquare() {
        Board board = new Board(true);

        GameState gameState = new GameState("White", "Black");

        List<Location> actualLegalDestinations = gameState.getLegalDestinations(board, new Location(5, 0));

        assertEquals(0, actualLegalDestinations.size());
    }

    @Test
    void getLegalDestinations_WhiteRookPinned() {
        Board board = new Board(false);

        King whiteKing = new King(WHITE);
        Bishop whiteBishop = new Bishop(WHITE);
        Rook blackRook = new Rook(BLACK);

        board.setPiece(new Location(7, 4), whiteKing);
        board.setPiece(new Location(4, 4), whiteBishop);
        board.setPiece(new Location(0, 4), blackRook);

        GameState gameState = new GameState("White", "Black");

        List<Location> actualLegalDestinations = gameState.getLegalDestinations(board, new Location(4, 4));

        assertEquals(0, actualLegalDestinations.size());
    }

    @Test
    void createMove_PromotionChoice_RetainsSelectedPiece() {
        Board board = new Board(false);
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Pawn pawn = new Pawn(WHITE);
        board.setPiece(from, pawn);

        Move move = gameState.createMove(
                board, from, to, PieceType.KNIGHT);

        assertEquals(from, move.getFrom());
        assertEquals(to, move.getTo());
        assertSame(pawn, move.getMovedPiece());
        assertEquals(MoveType.NORMAL, move.getMoveType());
        assertEquals(PieceType.KNIGHT, move.getPromotion().orElseThrow());
        assertTrue(move.getCapturedPiece().isEmpty());

        assertSame(pawn, board.getPiece(from).orElseThrow());
        assertTrue(board.getPiece(to).isEmpty());
    }

    @Test
    void createMove_CapturePromotion_RetainsCapturedPiece() {
        Board board = new Board(false);
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 5);

        Pawn pawn = new Pawn(WHITE);
        Rook rook = new Rook(BLACK);

        board.setPiece(from, pawn);
        board.setPiece(to, rook);

        Piece[][] before = board.getSnapshot();

        Move move = gameState.createMove(
                board, from, to, PieceType.BISHOP);

        assertEquals(from, move.getFrom());
        assertEquals(to, move.getTo());

        assertSame(pawn, move.getMovedPiece());
        assertSame(rook, move.getCapturedPiece().orElseThrow());

        assertEquals(PieceType.BISHOP, move.getPromotion().orElseThrow());
        assertEquals(MoveType.NORMAL, move.getMoveType());

        assertInstanceOf(Bishop.class, move.getResultingPiece());
        assertEquals(WHITE, move.getResultingPiece().getColor());

        assertBoardUnchanged(before, board.getSnapshot());
    }

    @Test
    void getLegalDestinations_WhitePromotion_ReturnsUniqueDestinations() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location forward = new Location(0, 4);
        Location capture = new Location(0, 5);

        board.setPiece(from, new Pawn(WHITE));
        board.setPiece(capture, new Rook(BLACK));

        Piece[][] before = board.getSnapshot();

        assertPromotionCandidates(gameState, board, from, forward);
        assertPromotionCandidates(gameState, board, from, capture);

        assertEquals(
                List.of(forward, capture),
                gameState.getLegalDestinations(board, from));

        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void getLegalDestinations_BlackPromotion_ReturnsUniqueDestinations() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(6, 4);
        Location forward = new Location(7, 4);
        Location capture = new Location(7, 3);

        board.setPiece(from, new Pawn(BLACK));
        board.setPiece(capture, new Rook(WHITE));

        assertSuccessfulMove(board, gameState, 5, 0, 4, 0);
        assertEquals("Black", gameState.getActivePlayerName());

        Piece[][] before = board.getSnapshot();

        assertPromotionCandidates(gameState, board, from, forward);
        assertPromotionCandidates(gameState, board, from, capture);

        assertEquals(
                List.of(forward, capture),
                gameState.getLegalDestinations(board, from));

        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(1, gameState.getMoveHistory().size());
        assertEquals("Black", gameState.getActivePlayerName());
    }

    @Test
    void getLegalDestinations_BlockedPromotion_ReturnsEmptyList() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);

        board.setPiece(from, new Pawn(WHITE));

        board.setPiece(new Location(0, 4), new Rook(BLACK));
        board.setPiece(new Location(0, 3), new Bishop(WHITE));
        board.setPiece(new Location(0, 5), new Bishop(WHITE));

        Piece[][] before = board.getSnapshot();

        assertTrue(gameState.getLegalDestinations(board, from).isEmpty());

        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void getLegalDestinations_EdgePromotion_ReturnsValidDestinations() {
        assertEdgePromotionDestinations(WHITE, 1, 0, 0, 1);
        assertEdgePromotionDestinations(BLACK, 6, 7, 7, 6);
    }

    @Test
    void getLegalDestinations_PinnedPromotion_ExcludesIllegalCapture() {
        Board board = new Board(false);
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 5);

        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(from, new Pawn(WHITE));
        board.setPiece(new Location(0, 4), new Rook(BLACK));
        board.setPiece(to, new Knight(BLACK));

        Piece[][] before = board.getSnapshot();

        Move promotion = gameState.createMove(
                board, from, to, PieceType.KNIGHT);

        assertFalse(board.isKingAttacked(WHITE));
        assertTrue(gameState.leavesKingAttacked(
                board, WHITE, promotion));

        assertTrue(gameState.getLegalDestinations(board, from).isEmpty());

        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void getLegalDestinations_PromotionBlocksCheck_ReturnsDestination() {
        Board board = new Board(false);
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        board.setPiece(new Location(0, 7), new King(WHITE));
        board.setPiece(new Location(7, 0), new King(BLACK));
        board.setPiece(new Location(0, 0), new Rook(BLACK));
        board.setPiece(from, new Pawn(WHITE));

        Piece[][] before = board.getSnapshot();

        Move promotion = gameState.createMove(
                board, from, to, PieceType.QUEEN);

        assertTrue(board.isKingAttacked(WHITE));

        assertFalse(gameState.leavesKingAttacked(
                board, WHITE, promotion));

        assertEquals(
                List.of(to),
                gameState.getLegalDestinations(board, from));

        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void hasLegalMove_OnlyPromotionAvailable_ReturnsTrue() {
        Board board = new Board(false);
        GameState gameState = new GameState("White", "Black");

        Location whiteKing = new Location(7, 0);
        Location pawn = new Location(1, 7);
        Location promotion = new Location(0, 7);

        board.setPiece(whiteKing, new King(WHITE));
        board.setPiece(pawn, new Pawn(WHITE));
        board.setPiece(new Location(6, 2), new King(BLACK));
        board.setPiece(new Location(5, 1), new Bishop(BLACK));

        Piece[][] before = board.getSnapshot();

        assertFalse(board.isKingAttacked(WHITE));

        assertTrue(
                gameState.getLegalDestinations(board, whiteKing).isEmpty());

        assertEquals(
                List.of(promotion),
                gameState.getLegalDestinations(board, pawn));

        assertTrue(gameState.hasLegalMove(board, WHITE));

        gameState.evaluatePosition(board);

        assertEquals(Status.IN_PROGRESS, gameState.getStatus());

        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void getLegalDestinations_InvalidPromotionSource_ReturnsEmptyList() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location blackPawn = new Location(6, 4);
        Location emptySource = new Location(1, 4);

        board.setPiece(blackPawn, new Pawn(BLACK));

        Piece[][] before = board.getSnapshot();

        assertEquals("White", gameState.getActivePlayerName());

        assertTrue(
                gameState.getLegalDestinations(board, blackPawn).isEmpty());

        assertTrue(
                gameState.getLegalDestinations(board, emptySource).isEmpty());

        assertBoardUnchanged(before, board.getSnapshot());
        assertNoMoveRecorded(gameState, Status.IN_PROGRESS);
    }

    @Test
    void makeMove_WhitePromotionToQueen_Succeeds() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Pawn pawn = new Pawn(WHITE);
        board.setPiece(from, pawn);

        MoveResult result = gameState.makeMove(
                board, from, to, PieceType.QUEEN);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        Move move = result.getMove().orElseThrow();

        assertSame(pawn, move.getMovedPiece());
        assertEquals(PieceType.QUEEN, move.getPromotion().orElseThrow());
        assertEquals(MoveType.NORMAL, move.getMoveType());
        assertTrue(move.getCapturedPiece().isEmpty());

        assertTrue(board.getPiece(from).isEmpty());

        Piece promotedPiece = board.getPiece(to).orElseThrow();

        assertInstanceOf(Queen.class, promotedPiece);
        assertEquals(WHITE, promotedPiece.getColor());

        assertEquals(List.of(move), gameState.getMoveHistory());
        assertEquals("Black", gameState.getActivePlayerName());
    }

    @Test
    void makeMove_WhiteUnderpromotion_Succeeds() {
        assertSuccessfulPromotion(WHITE, PieceType.ROOK);
        assertSuccessfulPromotion(WHITE, PieceType.BISHOP);
        assertSuccessfulPromotion(WHITE, PieceType.KNIGHT);
    }

    private void assertSuccessfulPromotion(
            PieceColor color, PieceType promotion) {

        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        int fromRow = color == WHITE ? 1 : 6;
        int toRow = color == WHITE ? 0 : 7;

        Location from = new Location(fromRow, 4);
        Location to = new Location(toRow, 4);

        Pawn pawn = new Pawn(color);
        board.setPiece(from, pawn);

        if (color == BLACK) {
            assertSuccessfulMove(board, gameState, 5, 0, 4, 0);
        }

        int previousHistorySize = gameState.getMoveHistory().size();
        int previousFullmoveNumber = gameState.getFullmoveNumber();

        MoveResult result = gameState.makeMove(
                board, from, to, promotion);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        Move move = result.getMove().orElseThrow();

        assertSame(pawn, move.getMovedPiece());
        assertEquals(promotion, move.getPromotion().orElseThrow());

        assertTrue(board.getPiece(from).isEmpty());

        Piece promotedPiece = board.getPiece(to).orElseThrow();

        assertEquals(promotion, promotedPiece.getType());
        assertEquals(color, promotedPiece.getColor());

        assertEquals(previousHistorySize + 1,
                gameState.getMoveHistory().size());

        assertEquals(move,
                gameState.getMoveHistory().get(previousHistorySize));

        assertEquals(color == WHITE ? "Black" : "White",
                gameState.getActivePlayerName());

        assertEquals(previousFullmoveNumber + (color == BLACK ? 1 : 0),
                gameState.getFullmoveNumber());
    }

    @Test
    void makeMove_BlackPromotion_Succeeds() {
        assertSuccessfulPromotion(BLACK, PieceType.QUEEN);
        assertSuccessfulPromotion(BLACK, PieceType.ROOK);
        assertSuccessfulPromotion(BLACK, PieceType.BISHOP);
        assertSuccessfulPromotion(BLACK, PieceType.KNIGHT);
    }

    @Test
    void makeMove_WhiteCapturePromotion_Succeeds() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 5);

        Pawn pawn = new Pawn(WHITE);
        Rook capturedRook = new Rook(BLACK);

        board.setPiece(from, pawn);
        board.setPiece(to, capturedRook);

        MoveResult result = gameState.makeMove(
                board, from, to, PieceType.KNIGHT);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        Move move = result.getMove().orElseThrow();

        assertSame(pawn, move.getMovedPiece());
        assertSame(capturedRook, move.getCapturedPiece().orElseThrow());
        assertEquals(PieceType.KNIGHT, move.getPromotion().orElseThrow());

        assertTrue(board.getPiece(from).isEmpty());

        Piece promotedPiece = board.getPiece(to).orElseThrow();

        assertInstanceOf(Knight.class, promotedPiece);
        assertEquals(WHITE, promotedPiece.getColor());

        assertEquals(List.of(move), gameState.getMoveHistory());
        assertEquals("e7xf8=N", move.toAlgebraicNotation());
        assertEquals("Black", gameState.getActivePlayerName());
        assertEquals(0, gameState.getHalfmoveClock());

        for (PieceType type : PieceType.values()) {
            assertEquals(type == PieceType.ROOK ? 1 : 0,
                    gameState.getCapturedPieceCount(WHITE, type));

            assertEquals(0,
                    gameState.getCapturedPieceCount(BLACK, type));
        }
    }

    @Test
    void makeMove_BlackCapturePromotion_Succeeds() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(6, 4);
        Location to = new Location(7, 3);

        Pawn pawn = new Pawn(BLACK);
        Knight capturedKnight = new Knight(WHITE);

        board.setPiece(from, pawn);
        board.setPiece(to, capturedKnight);

        assertSuccessfulMove(board, gameState, 5, 0, 4, 0);

        int previousFullmoveNumber = gameState.getFullmoveNumber();

        MoveResult result = gameState.makeMove(
                board, from, to, PieceType.BISHOP);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        Move move = result.getMove().orElseThrow();

        assertSame(pawn, move.getMovedPiece());
        assertSame(capturedKnight, move.getCapturedPiece().orElseThrow());
        assertEquals(PieceType.BISHOP, move.getPromotion().orElseThrow());

        assertTrue(board.getPiece(from).isEmpty());

        Piece promotedPiece = board.getPiece(to).orElseThrow();

        assertInstanceOf(Bishop.class, promotedPiece);
        assertEquals(BLACK, promotedPiece.getColor());

        assertEquals(2, gameState.getMoveHistory().size());
        assertEquals(move, gameState.getMoveHistory().get(1));
        assertEquals("e2xd1=B", move.toAlgebraicNotation());

        assertEquals("White", gameState.getActivePlayerName());
        assertEquals(0, gameState.getHalfmoveClock());

        assertEquals(previousFullmoveNumber + 1,
                gameState.getFullmoveNumber());

        for (PieceType type : PieceType.values()) {
            assertEquals(type == PieceType.KNIGHT ? 1 : 0,
                    gameState.getCapturedPieceCount(BLACK, type));

            assertEquals(0,
                    gameState.getCapturedPieceCount(WHITE, type));
        }
    }

    @Test
    void makeMove_MissingPromotionChoice_RejectsWithoutMutation() {
        for (PieceColor color : PieceColor.values()) {
            Board board = createPromotionBoard();
            GameState gameState = new GameState("White", "Black");

            Location from = new Location(
                    color == WHITE ? 1 : 6, 4);

            Location to = new Location(
                    color == WHITE ? 0 : 7, 4);

            board.setPiece(from, new Pawn(color));

            if (color == BLACK) {
                assertSuccessfulMove(board, gameState, 5, 0, 4, 0);
            }

            assertRejectedPromotionPreservesState(
                    board, gameState, MoveResult.Status.ILLEGAL_MOVE,
                    () -> gameState.makeMove(board, from, to));

            assertIllegalPromotion(board, gameState, from, to, null);
        }
    }

    @Test
    void makeMove_InvalidPromotionType_RejectsWithoutMutation() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        board.setPiece(from, new Pawn(WHITE));

        assertIllegalPromotion(
                board, gameState, from, to, PieceType.KING);

        assertIllegalPromotion(
                board, gameState, from, to, PieceType.PAWN);
    }

    @Test
    void makeMove_PrematurePromotion_RejectsWithoutMutation() {
        for (PieceColor color : PieceColor.values()) {
            Board board = createPromotionBoard();
            GameState gameState = new GameState("White", "Black");

            Location from = new Location(
                    color == WHITE ? 2 : 5, 4);

            Location to = new Location(
                    color == WHITE ? 1 : 6, 4);

            board.setPiece(from, new Pawn(color));

            if (color == BLACK) {
                assertSuccessfulMove(board, gameState, 5, 0, 4, 0);
            }

            assertIllegalPromotion(
                    board, gameState, from, to, PieceType.QUEEN);
        }
    }

    @Test
    void makeMove_NonPawnPromotion_RejectsWithoutMutation() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        board.setPiece(from, new Rook(WHITE));

        assertIllegalPromotion(
                board, gameState, from, to, PieceType.QUEEN);
    }

    @Test
    void makeMove_IllegalPromotionDestination_RejectsWithoutMutation() {
        // Empty diagonal
        assertIllegalPromotionDestination(
                new Location(1, 4),
                new Location(0, 5),
                null);

        // Occupied forward square
        assertIllegalPromotionDestination(
                new Location(1, 4),
                new Location(0, 4),
                new Rook(BLACK));

        // Friendly diagonal
        assertIllegalPromotionDestination(
                new Location(1, 4),
                new Location(0, 5),
                new Bishop(WHITE));

        // Wrong end of board
        assertIllegalPromotionDestination(
                new Location(6, 4),
                new Location(7, 4),
                null);

        // Skipped rank
        assertIllegalPromotionDestination(
                new Location(2, 4),
                new Location(0, 4),
                null);
    }

    @Test
    void makeMove_PromotionExposesKing_RejectsWithoutMutation() {
        Board board = new Board(false);
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 5);

        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));

        board.setPiece(from, new Pawn(WHITE));
        board.setPiece(new Location(0, 4), new Rook(BLACK));
        board.setPiece(to, new Knight(BLACK));

        assertFalse(board.isKingAttacked(WHITE));

        assertTrue(board.getPiece(from).orElseThrow()
                .getPseudoLegalDestinations(board, from)
                .contains(to));

        assertIllegalPromotion(
                board, gameState, from, to, PieceType.KNIGHT);

        assertFalse(board.isKingAttacked(WHITE));
    }

    @Test
    void makeMove_InvalidPromotionContext_ReturnsCorrectStatus() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location blackFrom = new Location(6, 4);
        Location blackTo = new Location(7, 4);

        Location whiteFrom = new Location(1, 4);
        Location whiteTo = new Location(0, 4);

        board.setPiece(blackFrom, new Pawn(BLACK));

        // Wrong player
        assertRejectedPromotionPreservesState(
                board, gameState,
                MoveResult.Status.NOT_YOUR_PIECE,
                () -> gameState.makeMove(
                        board, blackFrom, blackTo, PieceType.QUEEN));

        // Empty source
        assertRejectedPromotionPreservesState(
                board, gameState,
                MoveResult.Status.NO_PIECE,
                () -> gameState.makeMove(
                        board, whiteFrom, whiteTo, PieceType.QUEEN));

        board.setPiece(whiteFrom, new Pawn(WHITE));

        // Terminal game states
        for (Status status : List.of(
                Status.COMPLETE,
                Status.CHECKMATE,
                Status.STALEMATE)) {

            gameState.setStatus(status);

            assertRejectedPromotionPreservesState(
                    board, gameState,
                    MoveResult.Status.GAME_OVER,
                    () -> gameState.makeMove(
                            board, whiteFrom, whiteTo, PieceType.QUEEN));
        }
    }

    @Test
    void makeMove_OrdinaryMovesWithBothOverloads_Succeed() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");

        // White pawn: three-argument overload
        MoveResult whitePawn = gameState.makeMove(
                board, new Location(6, 4), new Location(4, 4));

        // Black pawn: four-argument overload
        MoveResult blackPawn = gameState.makeMove(
                board, new Location(1, 4), new Location(3, 4), null);

        // White knight: four-argument overload
        MoveResult whiteKnight = gameState.makeMove(
                board, new Location(7, 6), new Location(5, 5), null);

        // Black knight: three-argument overload
        MoveResult blackKnight = gameState.makeMove(
                board, new Location(0, 6), new Location(2, 5));

        List<MoveResult> results = List.of(
                whitePawn, blackPawn, whiteKnight, blackKnight);

        for (MoveResult result : results) {
            assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

            Move move = result.getMove().orElseThrow();

            assertTrue(move.getPromotion().isEmpty());
            assertEquals(MoveType.NORMAL, move.getMoveType());
        }

        assertEquals(new Pawn(WHITE),
                board.getPiece(new Location(4, 4)).orElseThrow());

        assertEquals(new Pawn(BLACK),
                board.getPiece(new Location(3, 4)).orElseThrow());

        assertEquals(new Knight(WHITE),
                board.getPiece(new Location(5, 5)).orElseThrow());

        assertEquals(new Knight(BLACK),
                board.getPiece(new Location(2, 5)).orElseThrow());

        assertEquals(List.of(
                        whitePawn.getMove().orElseThrow(),
                        blackPawn.getMove().orElseThrow(),
                        whiteKnight.getMove().orElseThrow(),
                        blackKnight.getMove().orElseThrow()),
                gameState.getMoveHistory());

        assertEquals("White", gameState.getActivePlayerName());
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());

        assertBookkeeping(gameState, 2, 3, Optional.empty());
    }

    @Test
    void makeMove_QueenPromotionResultsInCheckmate() {
        Board board = createPromotionEndgameBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 2);
        Location to = new Location(0, 2);

        assertFalse(board.isKingAttacked(BLACK));
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());

        MoveResult result = gameState.makeMove(
                board, from, to, PieceType.QUEEN);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        Move move = result.getMove().orElseThrow();

        assertEquals(PieceType.QUEEN, move.getPromotion().orElseThrow());
        assertEquals(new Queen(WHITE), board.getPiece(to).orElseThrow());
        assertTrue(board.getPiece(from).isEmpty());

        assertTrue(board.isKingAttacked(BLACK));
        assertFalse(gameState.hasLegalMove(board, BLACK));

        assertEquals(Status.CHECKMATE, gameState.getStatus());
        assertEquals("Black", gameState.getActivePlayerName());
        assertEquals(List.of(move), gameState.getMoveHistory());
    }

    @Test
    void makeMove_BishopPromotionResultsInStalemate() {
        Board board = createPromotionEndgameBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 2);
        Location to = new Location(0, 2);

        assertFalse(board.isKingAttacked(BLACK));
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());

        MoveResult result = gameState.makeMove(
                board, from, to, PieceType.BISHOP);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        Move move = result.getMove().orElseThrow();

        assertEquals(PieceType.BISHOP, move.getPromotion().orElseThrow());
        assertEquals(new Bishop(WHITE), board.getPiece(to).orElseThrow());
        assertTrue(board.getPiece(from).isEmpty());

        assertFalse(board.isKingAttacked(BLACK));
        assertFalse(gameState.hasLegalMove(board, BLACK));

        assertEquals(Status.STALEMATE, gameState.getStatus());
        assertEquals("Black", gameState.getActivePlayerName());
        assertEquals(List.of(move), gameState.getMoveHistory());
    }

    @Test
    void makeMove_WhitePromotion_UpdatesBookkeeping() {
        assertWhitePromotionBookkeeping(false);
        assertWhitePromotionBookkeeping(true);
    }

    private void assertWhitePromotionBookkeeping(
            boolean existingEnPassantTarget) {

        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        board.setPiece(from, new Pawn(WHITE));
        board.setPiece(new Location(7, 1), new Knight(WHITE));

        if (existingEnPassantTarget) {
            board.setPiece(new Location(1, 3), new Pawn(BLACK));
        } else {
            board.setPiece(new Location(0, 1), new Knight(BLACK));
        }

        // White plays Nb1-c3.
        assertSuccessfulMove(board, gameState, 7, 1, 5, 2);

        if (existingEnPassantTarget) {
            // Black plays d7-d5, setting the en passant target.
            assertSuccessfulMove(board, gameState, 1, 3, 3, 3);

            assertBookkeeping(gameState, 0, 2,
                    Optional.of(new Location(2, 3)));
        } else {
            // Black plays Nb8-c6, increasing the halfmove clock.
            assertSuccessfulMove(board, gameState, 0, 1, 2, 2);

            assertBookkeeping(gameState, 2, 2, Optional.empty());
        }

        assertEquals("White", gameState.getActivePlayerName());

        List<Move> previousHistory = gameState.getMoveHistory();

        MoveResult result = gameState.makeMove(
                board, from, to, PieceType.QUEEN);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        Move promotion = result.getMove().orElseThrow();

        assertBookkeeping(gameState, 0, 2, Optional.empty());

        List<Move> history = gameState.getMoveHistory();

        assertEquals(previousHistory.size() + 1, history.size());
        assertEquals(previousHistory,
                history.subList(0, previousHistory.size()));

        assertEquals(promotion, history.get(previousHistory.size()));

        assertEquals(PieceType.PAWN,
                promotion.getMovedPiece().getType());

        assertEquals(PieceType.QUEEN,
                promotion.getPromotion().orElseThrow());

        assertEquals("Black", gameState.getActivePlayerName());
        assertEquals(new Queen(WHITE), board.getPiece(to).orElseThrow());
        assertTrue(board.getPiece(from).isEmpty());
    }

    @Test
    void makeMove_BlackPromotion_UpdatesBookkeeping() {
        assertBlackPromotionBookkeeping(false);
        assertBlackPromotionBookkeeping(true);
    }

    private void assertBlackPromotionBookkeeping(
            boolean existingEnPassantTarget) {

        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(6, 4);
        Location to = new Location(7, 4);

        board.setPiece(from, new Pawn(BLACK));

        if (existingEnPassantTarget) {
            board.setPiece(new Location(6, 3), new Pawn(WHITE));

            // White plays d2-d4.
            assertSuccessfulMove(board, gameState, 6, 3, 4, 3);

            assertBookkeeping(gameState, 0, 1,
                    Optional.of(new Location(5, 3)));
        } else {
            board.setPiece(new Location(7, 1), new Knight(WHITE));

            // White plays Nb1-c3.
            assertSuccessfulMove(board, gameState, 7, 1, 5, 2);

            assertBookkeeping(gameState, 1, 1, Optional.empty());
        }

        assertEquals("Black", gameState.getActivePlayerName());

        List<Move> previousHistory = gameState.getMoveHistory();

        MoveResult result = gameState.makeMove(
                board, from, to, PieceType.ROOK);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        Move promotion = result.getMove().orElseThrow();

        assertBookkeeping(gameState, 0, 2, Optional.empty());

        List<Move> history = gameState.getMoveHistory();

        assertEquals(previousHistory.size() + 1, history.size());
        assertEquals(previousHistory,
                history.subList(0, previousHistory.size()));

        assertEquals(promotion, history.get(previousHistory.size()));

        assertEquals(PieceType.PAWN,
                promotion.getMovedPiece().getType());

        assertEquals(PieceType.ROOK,
                promotion.getPromotion().orElseThrow());

        assertEquals("White", gameState.getActivePlayerName());
        assertEquals(new Rook(BLACK), board.getPiece(to).orElseThrow());
        assertTrue(board.getPiece(from).isEmpty());
    }

    @Test
    void makeMove_SuccessfulPromotion_SwitchesClockExactlyOnce() {
        LongSupplier timeSource = mockTimeSource(0L);

        GameClock clock = new GameClock(3, timeSource);
        Board board = createPromotionBoard();

        GameState gameState = new GameState("White", "Black", clock);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        board.setPiece(from, new Pawn(WHITE));

        clock.start();

        assertRemaining(clock, 180L, 180L);

        EasyMock.reset(timeSource);

        EasyMock.expect(timeSource.getAsLong()).andAnswer(() -> {
            assertEquals(new Pawn(WHITE), board.getPiece(from).orElseThrow());
            assertTrue(board.getPiece(to).isEmpty());
            assertTrue(gameState.getMoveHistory().isEmpty());
            assertEquals("White", gameState.getActivePlayerName());
            assertBookkeeping(gameState, 0, 1, Optional.empty());
            return 2_000_000_000L;
        }).times(2);

        EasyMock.replay(timeSource);

        MoveResult result = gameState.makeMove(
                board, from, to, PieceType.QUEEN);

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

        EasyMock.verify(timeSource);
        assertTrue(board.getPiece(from).isEmpty());
        assertEquals(new Queen(WHITE), board.getPiece(to).orElseThrow());
        assertEquals(1, gameState.getMoveHistory().size());
        Move recordedMove = gameState.getMoveHistory().get(0);
        assertEquals(from, recordedMove.getFrom());
        assertEquals(to, recordedMove.getTo());
        assertEquals(PieceType.QUEEN, recordedMove.getPromotion().orElseThrow());
        assertEquals(PieceType.PAWN, recordedMove.getMovedPiece().getType());
        assertBookkeeping(gameState, 0, 1, Optional.empty());

        assertEquals(result.getMove().orElseThrow(),
                gameState.getMoveHistory().get(0));

        assertEquals("Black", gameState.getActivePlayerName());

        setTime(timeSource, 2_000_000_000L);

        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 5_000_000_000L);

        assertRemaining(clock, 178L, 177L);
    }

    @Test
    void makeMove_RejectedPromotion_DoesNotSwitchClock() {
        LongSupplier timeSource = mockTimeSource(0L);

        GameClock clock = new GameClock(3, timeSource);
        Board board = createPromotionBoard();

        GameState gameState = new GameState("White", "Black", clock);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        board.setPiece(from, new Pawn(WHITE));

        clock.start();

        setTime(timeSource, 2_000_000_000L);

        assertRemaining(clock, 178L, 180L);

        // One entry checkpoint per rejected attempt; no clock switch.
        EasyMock.reset(timeSource);
        EasyMock.expect(timeSource.getAsLong()).andReturn(2_000_000_000L).times(4);
        EasyMock.replay(timeSource);

        // Missing choice through the original API.
        assertRejectedPromotionPreservesState(
                board, gameState, MoveResult.Status.ILLEGAL_MOVE,
                () -> gameState.makeMove(board, from, to));

        // Missing choice through the overloaded API.
        assertIllegalPromotion(
                board, gameState, from, to, null);

        // Invalid promotion targets.
        assertIllegalPromotion(
                board, gameState, from, to, PieceType.KING);

        assertIllegalPromotion(
                board, gameState, from, to, PieceType.PAWN);

        EasyMock.verify(timeSource);

        assertEquals("White", gameState.getActivePlayerName());
        assertTrue(gameState.getMoveHistory().isEmpty());

        // Verify that rejection did not change the remaining time
        // at the same timestamp.
        setTime(timeSource, 2_000_000_000L);

        assertRemaining(clock, 178L, 180L);

        // Verify that White's clock is still running.
        setTime(timeSource, 5_000_000_000L);

        assertRemaining(clock, 175L, 180L);
    }

    private Board createPromotionEndgameBoard() {
        Board board = new Board(false);

        board.setPiece(new Location(2, 1), new King(WHITE));
        board.setPiece(new Location(1, 2), new Pawn(WHITE));
        board.setPiece(new Location(1, 3), new Knight(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));

        return board;
    }

    private void assertIllegalPromotionDestination(
            Location from, Location to, Piece occupant) {

        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        board.setPiece(from, new Pawn(WHITE));

        if (occupant != null) {
            board.setPiece(to, occupant);
        }

        assertIllegalPromotion(
                board, gameState, from, to, PieceType.QUEEN);
    }

    private void assertRejectedPromotionPreservesState(
            Board board,
            GameState gameState,
            MoveResult.Status expectedStatus,
            Supplier<MoveResult> attempt) {

        Piece[][] before = board.getSnapshot();

        List<Move> history = gameState.getMoveHistory();
        String activePlayer = gameState.getActivePlayerName();
        Status status = gameState.getStatus();

        int halfmoveClock = gameState.getHalfmoveClock();
        int fullmoveNumber = gameState.getFullmoveNumber();

        Optional<Location> enPassantTarget =
                gameState.getEnPassantTarget();

        Map<PieceType, Integer> whiteCaptures =
                gameState.getPiecesCapturedByWhitePlayer();

        Map<PieceType, Integer> blackCaptures =
                gameState.getPiecesCapturedByBlackPlayer();

        MoveResult result = attempt.get();

        assertEquals(expectedStatus, result.getStatus());
        assertTrue(result.getMove().isEmpty());

        assertBoardUnchanged(before, board.getSnapshot());

        assertEquals(history, gameState.getMoveHistory());
        assertEquals(activePlayer, gameState.getActivePlayerName());
        assertEquals(status, gameState.getStatus());

        assertBookkeeping(gameState, halfmoveClock,
                fullmoveNumber, enPassantTarget);

        assertEquals(whiteCaptures,
                gameState.getPiecesCapturedByWhitePlayer());

        assertEquals(blackCaptures,
                gameState.getPiecesCapturedByBlackPlayer());
    }

    private void assertIllegalPromotion(
            Board board, GameState gameState,
            Location from, Location to,
            PieceType promotion) {

        assertRejectedPromotionPreservesState(
                board, gameState, MoveResult.Status.ILLEGAL_MOVE,
                () -> gameState.makeMove(board, from, to, promotion));
    }

    private void assertEdgePromotionDestinations(
            PieceColor color,
            int fromRow, int fromCol,
            int toRow, int captureCol) {

        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(fromRow, fromCol);
        Location forward = new Location(toRow, fromCol);
        Location capture = new Location(toRow, captureCol);

        PieceColor opponent = color == WHITE ? BLACK : WHITE;

        board.setPiece(from, new Pawn(color));
        board.setPiece(capture, new Rook(opponent));

        if (color == BLACK) {
            assertSuccessfulMove(board, gameState, 5, 0, 4, 0);
        }

        Piece[][] before = board.getSnapshot();

        assertPromotionCandidates(gameState, board, from, forward);
        assertPromotionCandidates(gameState, board, from, capture);

        assertEquals(
                List.of(forward, capture),
                gameState.getLegalDestinations(board, from));

        assertBoardUnchanged(before, board.getSnapshot());
    }

    /** Asserts that a rejected move left the game state exactly as a fresh game would have it. */
    @Test
    void makeMove_ValidWhiteEnPassant_CapturesAdjacentPawn() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        GameState gameState = new GameState("Alice", "Bob", clock);
        Board board = createEnPassantBoard();
        board.setPiece(new Location(3, 4), new Pawn(WHITE));
        clock.start();
        prepareWhiteEnPassant(board, gameState, 3);

        EasyMock.reset(timeSource);
        EasyMock.expect(timeSource.getAsLong())
                .andReturn(2_000_000_000L).times(2);
        EasyMock.replay(timeSource);

        assertSuccessfulEnPassant(board, gameState, WHITE,
                new Location(3, 4), new Location(2, 3), "e5xd6");
        EasyMock.verify(timeSource);

        setTime(timeSource, 2_000_000_000L);
        assertRemaining(clock, 178L, 180L);
        setTime(timeSource, 5_000_000_000L);
        assertRemaining(clock, 178L, 177L);
    }

    private static Board createEnPassantBoard() {
        Board board = new Board(false);
        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 7), new King(BLACK));
        return board;
    }

    private static void prepareWhiteEnPassant(
            Board board, GameState gameState, int targetCol) {
        board.setPiece(new Location(1, targetCol), new Pawn(BLACK));
        assertSuccessfulMove(board, gameState, 7, 4, 7, 5);
        assertSuccessfulMove(board, gameState, 1, targetCol, 3, targetCol);
    }

    private static void assertSuccessfulEnPassant(
            Board board, GameState gameState, PieceColor mover,
            Location from, Location to, String notation) {
        Location capturedLocation = new Location(from.getRow(), to.getCol());
        Piece pawn = board.getPiece(from).orElseThrow();
        Piece capturedPawn = board.getPiece(capturedLocation).orElseThrow();
        PieceColor opponent = mover == WHITE ? BLACK : WHITE;
        Piece[][] before = board.getSnapshot();
        List<Move> history = new ArrayList<>(gameState.getMoveHistory());
        Map<PieceType, Integer> whiteCaptures = gameState.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> blackCaptures = gameState.getPiecesCapturedByBlackPlayer();
        String activePlayer = gameState.getActivePlayerName();
        int fullmove = gameState.getFullmoveNumber();
        Status status = gameState.getStatus();

        assertBookkeeping(gameState, 0, fullmove, Optional.of(to));
        assertTrue(board.getPiece(to).isEmpty());
        List<Location> destinations = gameState.getLegalDestinations(board, from);
        assertEquals(1L, destinations.stream().filter(to::equals).count());
        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(history, gameState.getMoveHistory());
        assertEquals(activePlayer, gameState.getActivePlayerName());
        assertEquals(status, gameState.getStatus());
        assertEquals(whiteCaptures, gameState.getPiecesCapturedByWhitePlayer());
        assertEquals(blackCaptures, gameState.getPiecesCapturedByBlackPlayer());
        assertBookkeeping(gameState, 0, fullmove, Optional.of(to));

        MoveResult result = gameState.makeMove(board, from, to);
        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        Move move = result.getMove().orElseThrow();
        assertEquals(MoveType.EN_PASSANT, move.getMoveType());
        assertEquals(from, move.getFrom());
        assertEquals(to, move.getTo());
        assertSame(pawn, move.getMovedPiece());
        assertSame(capturedPawn, move.getCapturedPiece().orElseThrow());
        assertEquals(Optional.of(capturedLocation), move.getCapturedLocation());
        assertTrue(move.getPromotion().isEmpty());
        assertEquals(notation, move.toAlgebraicNotation());

        before[from.getRow()][from.getCol()] = null;
        before[capturedLocation.getRow()][capturedLocation.getCol()] = null;
        before[to.getRow()][to.getCol()] = pawn;
        assertBoardUnchanged(before, board.getSnapshot());
        assertSame(pawn, board.getPiece(to).orElseThrow());

        history.add(move);
        assertEquals(history, gameState.getMoveHistory());
        for (PieceType type : PieceType.values()) {
            int whiteIncrement = mover == WHITE && type == PieceType.PAWN ? 1 : 0;
            int blackIncrement = mover == BLACK && type == PieceType.PAWN ? 1 : 0;
            assertEquals(whiteCaptures.get(type) + whiteIncrement,
                    gameState.getCapturedPieceCount(WHITE, type));
            assertEquals(blackCaptures.get(type) + blackIncrement,
                    gameState.getCapturedPieceCount(BLACK, type));
        }
        assertBookkeeping(gameState, 0, fullmove + (mover == BLACK ? 1 : 0),
                Optional.empty());
        assertEquals(opponent == WHITE ? "Alice" : "Bob", gameState.getActivePlayerName());
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
    }

    @Test
    void makeMove_ValidBlackEnPassant_CapturesAdjacentPawn() {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        board.setPiece(new Location(4, 3), new Pawn(BLACK));
        board.setPiece(new Location(6, 4), new Pawn(WHITE));
        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);

        assertSuccessfulEnPassant(board, gameState, BLACK,
                new Location(4, 3), new Location(5, 4), "d4xe3");
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 3, 0, 2, 1, a5xb6", "BLACK, 4, 7, 5, 6, h4xg3"})
    void makeMove_EnPassantAtFileBoundary_CapturesAdjacentPawn(
            PieceColor color, int fromRow, int fromCol, int toRow, int toCol, String notation) {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(fromRow, fromCol);
        Location to = new Location(toRow, toCol);
        board.setPiece(from, new Pawn(color));

        if (color == WHITE) {
            prepareWhiteEnPassant(board, gameState, toCol);
        } else {
            board.setPiece(new Location(6, toCol), new Pawn(WHITE));
            assertSuccessfulMove(board, gameState, 6, toCol, 4, toCol);
        }

        assertSuccessfulEnPassant(board, gameState, color, from, to, notation);
    }

    @Test
    void makeMove_AfterSinglePawnAdvance_RejectsEnPassant() {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        board.setPiece(from, new Pawn(WHITE));
        board.setPiece(to, new Pawn(BLACK));
        assertSuccessfulMove(board, gameState, 7, 4, 7, 5);
        assertSuccessfulMove(board, gameState, 2, 3, 3, 3);

        assertTrue(gameState.getEnPassantTarget().isEmpty());
        assertIllegalEnPassant(board, gameState, from, to);
    }

    private static void assertIllegalEnPassant(
            Board board, GameState gameState, Location from, Location to) {
        Piece[][] before = board.getSnapshot();
        Optional<Location> target = gameState.getEnPassantTarget();
        assertFalse(gameState.getLegalDestinations(board, from).contains(to));
        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(target, gameState.getEnPassantTarget());
        assertRejectedMovePreservesState(board, gameState, from, to,
                MoveResult.Status.ILLEGAL_MOVE);
    }

    @Test
    void makeMove_ExpiredEnPassantTarget_RejectsCapture() {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        board.setPiece(from, new Pawn(WHITE));
        prepareWhiteEnPassant(board, gameState, 3);
        assertTrue(gameState.getLegalDestinations(board, from).contains(to));

        assertSuccessfulMove(board, gameState, 7, 5, 7, 4);
        assertTrue(gameState.getEnPassantTarget().isEmpty());
        assertSuccessfulMove(board, gameState, 0, 7, 0, 6);

        assertIllegalEnPassant(board, gameState, from, to);
    }

    @ParameterizedTest
    @CsvSource({"3, 4, 5", "3, 5, 3", "4, 4, 3", "1, 4, 3"})
    void makeMove_InvalidEnPassantGeometry_RejectsCapture(
            int fromRow, int fromCol, int toCol) {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(fromRow, fromCol);
        Location to = new Location(2, toCol);
        board.setPiece(from, new Pawn(WHITE));
        prepareWhiteEnPassant(board, gameState, 3);

        // Supply a matching adjacent enemy pawn so that geometry/target checks,
        // rather than a missing captured piece, determine these outcomes.
        board.setPiece(new Location(fromRow, toCol), new Pawn(BLACK));
        assertIllegalEnPassant(board, gameState, from, to);
        Move candidate = gameState.createMove(board, from, to);
        assertEquals(MoveType.NORMAL, candidate.getMoveType());
        assertTrue(candidate.getCapturedPiece().isEmpty());

        if (fromRow == 3) {
            Location forward = new Location(2, fromCol);
            MoveResult result = gameState.makeMove(board, from, forward);
            assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
            assertEquals(MoveType.NORMAL, result.getMove().orElseThrow().getMoveType());
        }
    }

    @ParameterizedTest
    @CsvSource({"KNIGHT, 5", "BISHOP, 2"})
    void makeMove_NonPawnMovesToEnPassantTarget_AppliesNormalMove(
            PieceType type, int fromCol) {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(3, fromCol);
        Location to = new Location(2, 3);
        Location capturedLocation = new Location(3, 3);
        Piece piece = type == PieceType.KNIGHT ? new Knight(WHITE) : new Bishop(WHITE);
        board.setPiece(from, piece);
        prepareWhiteEnPassant(board, gameState, 3);
        Piece pawn = board.getPiece(capturedLocation).orElseThrow();

        assertEquals(1L, gameState.getLegalDestinations(board, from)
                .stream().filter(to::equals).count());
        MoveResult result = gameState.makeMove(board, from, to);
        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        Move move = result.getMove().orElseThrow();
        assertEquals(MoveType.NORMAL, move.getMoveType());
        assertTrue(move.getCapturedPiece().isEmpty());
        assertSame(piece, board.getPiece(to).orElseThrow());
        assertSame(pawn, board.getPiece(capturedLocation).orElseThrow());
        assertEquals(0, gameState.getCapturedPieceCount(WHITE, PieceType.PAWN));
        assertBookkeeping(gameState, 1, 2, Optional.empty());
    }

    @ParameterizedTest
    @CsvSource({",", "PAWN, WHITE", "KNIGHT, BLACK"})
    void makeMove_InvalidEnPassantCapturedPiece_RejectsCapture(
            PieceType type, PieceColor color) {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        Location capturedLocation = new Location(3, 3);
        board.setPiece(from, new Pawn(WHITE));
        prepareWhiteEnPassant(board, gameState, 3);

        Piece replacement = null;
        if (type == PieceType.PAWN) {
            replacement = new Pawn(color);
        } else if (type == PieceType.KNIGHT) {
            replacement = new Knight(color);
        }
        board.setPiece(capturedLocation, replacement);

        assertEquals(Optional.of(to), gameState.getEnPassantTarget());
        assertIllegalEnPassant(board, gameState, from, to);
        Move candidate = gameState.createMove(board, from, to);
        assertEquals(MoveType.NORMAL, candidate.getMoveType());
        assertTrue(candidate.getCapturedPiece().isEmpty());
    }

    @Test
    void makeMove_EnPassantTargetOccupiedByEnemy_AppliesNormalCapture() {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        Location capturedLocation = new Location(3, 3);
        Piece pawn = new Pawn(WHITE);
        board.setPiece(from, pawn);
        prepareWhiteEnPassant(board, gameState, 3);
        Piece adjacentPawn = board.getPiece(capturedLocation).orElseThrow();
        Piece knight = new Knight(BLACK);
        board.setPiece(to, knight);

        assertBookkeeping(gameState, 0, 2, Optional.of(to));
        Piece[][] before = board.getSnapshot();
        List<Move> history = new ArrayList<>(gameState.getMoveHistory());
        Map<PieceType, Integer> blackCaptures = gameState.getPiecesCapturedByBlackPlayer();
        assertEquals(1L, gameState.getLegalDestinations(board, from)
                .stream().filter(to::equals).count());
        assertBoardUnchanged(before, board.getSnapshot());

        MoveResult result = gameState.makeMove(board, from, to);
        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        Move move = result.getMove().orElseThrow();
        assertEquals(MoveType.NORMAL, move.getMoveType());
        assertSame(knight, move.getCapturedPiece().orElseThrow());
        assertSame(pawn, move.getMovedPiece());
        assertEquals(from, move.getFrom());
        assertEquals(to, move.getTo());
        assertEquals("e5xd6", move.toAlgebraicNotation());

        before[from.getRow()][from.getCol()] = null;
        before[to.getRow()][to.getCol()] = pawn;
        assertBoardUnchanged(before, board.getSnapshot());
        assertSame(adjacentPawn, board.getPiece(capturedLocation).orElseThrow());
        assertSame(pawn, board.getPiece(to).orElseThrow());
        history.add(move);
        assertEquals(history, gameState.getMoveHistory());
        for (PieceType type : PieceType.values()) {
            assertEquals(type == PieceType.KNIGHT ? 1 : 0,
                    gameState.getCapturedPieceCount(WHITE, type));
        }
        assertEquals(blackCaptures, gameState.getPiecesCapturedByBlackPlayer());
        assertBookkeeping(gameState, 0, 2, Optional.empty());
        assertEquals("Bob", gameState.getActivePlayerName());
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
    }

    @Test
    void makeMove_EnPassantTargetOccupiedByFriendlyPiece_RejectsMove() {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        board.setPiece(from, new Pawn(WHITE));
        prepareWhiteEnPassant(board, gameState, 3);
        board.setPiece(to, new Knight(WHITE));

        assertEquals(Optional.of(to), gameState.getEnPassantTarget());
        assertIllegalEnPassant(board, gameState, from, to);
        assertEquals(MoveType.NORMAL, gameState.createMove(board, from, to).getMoveType());
    }

    @Test
    void makeMove_EnPassantExposesKingToCheck_RejectsCapture() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        GameState gameState = new GameState("Alice", "Bob", clock);
        Board board = new Board(false);
        Location from = new Location(3, 6);
        Location to = new Location(2, 5);
        board.setPiece(new Location(4, 7), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(new Location(3, 0), new Rook(BLACK));
        board.setPiece(new Location(1, 5), new Pawn(BLACK));
        board.setPiece(from, new Pawn(WHITE));
        clock.start();
        assertSuccessfulMove(board, gameState, 4, 7, 3, 7);
        assertSuccessfulMove(board, gameState, 1, 5, 3, 5);

        assertFalse(board.isKingAttacked(WHITE));
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
        assertEquals(Optional.of(to), gameState.getEnPassantTarget());
        Piece[][] before = board.getSnapshot();
        Move candidate = gameState.createMove(board, from, to);
        assertEquals(MoveType.EN_PASSANT, candidate.getMoveType());
        assertEquals(Optional.of(new Location(3, 5)), candidate.getCapturedLocation());
        assertTrue(gameState.leavesKingAttacked(board, WHITE, candidate));
        assertTrue(gameState.filterLegal(board, WHITE, List.of(candidate)).isEmpty());
        assertFalse(gameState.getLegalDestinations(board, from).contains(to));
        assertTrue(gameState.getLegalDestinations(board, from).contains(new Location(2, 6)));
        assertBoardUnchanged(before, board.getSnapshot());

        assertRejectedMovePreservesClock(board, gameState, clock, timeSource,
                from, to, MoveResult.Status.ILLEGAL_MOVE, 2_000_000_000L);
        assertRemaining(clock, 178L, 180L);
        setTime(timeSource, 5_000_000_000L);
        assertRemaining(clock, 175L, 180L);
        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(Optional.of(to), gameState.getEnPassantTarget());
    }

    @Test
    void leavesKingAttacked_EnPassantWithoutCapturedLocation_Throws() {
        Board board = createEnPassantBoard();
        GameState gameState = new GameState("Alice", "Bob");
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        Piece pawn = new Pawn(WHITE);
        Piece capturedPawn = new Pawn(BLACK);
        board.setPiece(from, pawn);
        board.setPiece(new Location(3, 3), capturedPawn);
        Move move = new Move(from, to, pawn, capturedPawn, null, MoveType.EN_PASSANT);
        Piece[][] before = board.getSnapshot();

        assertThrows(IllegalArgumentException.class,
                () -> gameState.leavesKingAttacked(board, WHITE, move));
        assertBoardUnchanged(before, board.getSnapshot());
    }

    @Test
    void evaluatePosition_EnPassantIsOnlyCheckEvasion_RemainsInProgress() {
        Board board = new Board(false);
        GameState gameState = new GameState("Alice", "Bob");

        Location king = new Location(4, 4);
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);

        board.setPiece(new Location(5, 4), new King(WHITE));
        board.setPiece(from, new Pawn(WHITE));
        board.setPiece(new Location(4, 2), new King(BLACK));
        board.setPiece(new Location(0, 5), new Rook(BLACK));
        board.setPiece(new Location(2, 7), new Bishop(BLACK));
        board.setPiece(new Location(1, 3), new Pawn(BLACK));

        assertSuccessfulMove(board, gameState, 5, 4, 4, 4);
        assertFalse(board.isKingAttacked(WHITE));
        assertSuccessfulMove(board, gameState, 1, 3, 3, 3);

        assertTrue(board.isKingAttacked(WHITE));
        assertOnlyEnPassantAvailable(board, gameState, king, from, to);
        assertSuccessfulEnPassant(board, gameState, WHITE, from, to, "e5xd6");
        assertFalse(board.isKingAttacked(WHITE));
    }

    private static void assertOnlyEnPassantAvailable(
            Board board, GameState gameState,
            Location king, Location from, Location to) {
        assertEquals(Optional.of(to), gameState.getEnPassantTarget());
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
        assertTrue(gameState.getLegalDestinations(board, king).isEmpty());
        assertEquals(List.of(to), gameState.getLegalDestinations(board, from));
        assertTrue(gameState.hasLegalMove(board, WHITE));

        Piece[][] before = board.getSnapshot();
        gameState.evaluatePosition(board);
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());
        assertBoardUnchanged(before, board.getSnapshot());
    }

    @Test
    void evaluatePosition_EnPassantIsOnlyLegalMove_RemainsInProgress() {
        Board board = new Board(false);
        GameState gameState = new GameState("Alice", "Bob");

        Location king = new Location(7, 0);
        Location from = new Location(3, 4);
        Location to = new Location(2, 3);

        board.setPiece(new Location(6, 0), new King(WHITE));
        board.setPiece(from, new Pawn(WHITE));
        board.setPiece(new Location(6, 2), new King(BLACK));
        board.setPiece(new Location(5, 1), new Bishop(BLACK));
        board.setPiece(new Location(2, 4), new Pawn(BLACK));
        board.setPiece(new Location(1, 3), new Pawn(BLACK));

        assertSuccessfulMove(board, gameState, 6, 0, 7, 0);
        assertSuccessfulMove(board, gameState, 1, 3, 3, 3);

        assertFalse(board.isKingAttacked(WHITE));
        assertOnlyEnPassantAvailable(board, gameState, king, from, to);
        assertSuccessfulEnPassant(board, gameState, WHITE, from, to, "e5xd6");
    }

    @Test
    void hasCastlingRight_NewGame_ReturnsTrueForBothPlayers() {
        assertCastlingRights(new GameState("Alice", "Bob"), true, true, true, true);
        assertCastlingRights(new GameState("Alice", "Bob", new GameClock(0)),
                true, true, true, true);
    }

    private static void assertCastlingRights(GameState state,
                                             boolean whiteKingside, boolean whiteQueenside,
                                             boolean blackKingside, boolean blackQueenside) {
        assertEquals(whiteKingside, state.hasCastlingRight(WHITE, true));
        assertEquals(whiteQueenside, state.hasCastlingRight(WHITE, false));
        assertEquals(blackKingside, state.hasCastlingRight(BLACK, true));
        assertEquals(blackQueenside, state.hasCastlingRight(BLACK, false));
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, -1", "BLACK, 0, 1"})
    void makeMove_KingMovesAndReturns_RevokesBothRights(PieceColor color, int row, int direction) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        startCastlingRightsTurn(board, state, color);

        assertSuccessfulMove(board, state, row, 4, row + direction, 4);
        assertRightsForColor(state, color, false, false);
        playCastlingRightsWaitingMove(board, state, oppositeCastlingColor(color), color == BLACK);
        assertSuccessfulMove(board, state, row + direction, 4, row, 4);
        assertRightsForColor(state, color, false, false);
        assertCastlingRights(new GameState("Alice", "Bob"), true, true, true, true);
        assertRightsForColor(state, color, false, false);
    }

    private static Board createCastlingRightsBoard() {
        Board board = new Board(false);
        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));
        board.setPiece(new Location(7, 0), new Rook(WHITE));
        board.setPiece(new Location(7, 7), new Rook(WHITE));
        board.setPiece(new Location(0, 0), new Rook(BLACK));
        board.setPiece(new Location(0, 7), new Rook(BLACK));
        board.setPiece(new Location(6, 2), new Knight(WHITE));
        board.setPiece(new Location(1, 2), new Knight(BLACK));
        return board;
    }

    private static PieceColor oppositeCastlingColor(PieceColor color) {
        return color == WHITE ? BLACK : WHITE;
    }

    private static void startCastlingRightsTurn(Board board, GameState state, PieceColor color) {
        if (color == BLACK) {
            playCastlingRightsWaitingMove(board, state, WHITE, false);
        }
        assertCastlingRights(state, true, true, true, true);
    }

    private static void playCastlingRightsWaitingMove(Board board, GameState state,
                                                       PieceColor color, boolean returning) {
        int fromRow = color == WHITE ? 6 : 1;
        int toRow = color == WHITE ? 4 : 3;
        if (returning) {
            assertSuccessfulMove(board, state, toRow, 3, fromRow, 2);
        } else {
            assertSuccessfulMove(board, state, fromRow, 2, toRow, 3);
        }
    }

    private static void assertRightsForColor(GameState state, PieceColor color,
                                             boolean kingside, boolean queenside) {
        if (color == WHITE) {
            assertCastlingRights(state, kingside, queenside, true, true);
        } else {
            assertCastlingRights(state, true, true, kingside, queenside);
        }
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, -1, 7", "WHITE, 7, -1, 0",
                "BLACK, 0, 1, 7", "BLACK, 0, 1, 0"})
    void makeMove_EligibleRookMovesAndReturns_RevokesMatchingRight(
            PieceColor color, int row, int direction, int col) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        startCastlingRightsTurn(board, state, color);

        assertSuccessfulMove(board, state, row, col, row + direction, col);
        assertRightsForColor(state, color, col != 7, col != 0);
        playCastlingRightsWaitingMove(board, state, oppositeCastlingColor(color), color == BLACK);
        assertSuccessfulMove(board, state, row + direction, col, row, col);
        assertRightsForColor(state, color, col != 7, col != 0);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 1, 6, 1, ROOK", "BLACK, 0, 1, 1, 1, ROOK",
                "WHITE, 5, 0, 5, 1, ROOK", "BLACK, 2, 7, 2, 6, ROOK",
                "WHITE, 7, 0, 5, 1, KNIGHT", "BLACK, 0, 7, 2, 6, KNIGHT",
                "WHITE, 6, 2, 4, 3, KNIGHT", "BLACK, 1, 2, 3, 3, KNIGHT"})
    void makeMove_UnrelatedPieceMoves_PreservesRights(
            PieceColor color, int fromRow, int fromCol, int toRow, int toCol, PieceType type) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        // Corner knights deliberately model an inconsistent board with unused rights.
        Piece piece = type == PieceType.ROOK ? new Rook(color) : new Knight(color);
        board.setPiece(new Location(fromRow, fromCol), piece);
        startCastlingRightsTurn(board, state, color);

        assertSuccessfulMove(board, state, fromRow, fromCol, toRow, toCol);
        assertCastlingRights(state, true, true, true, true);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, -1, 7", "WHITE, 7, -1, 0",
                "BLACK, 0, 1, 7", "BLACK, 0, 1, 0"})
    void makeMove_EligibleRookCaptured_RevokesMatchingRight(
            PieceColor victim, int row, int direction, int col) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        PieceColor attacker = oppositeCastlingColor(victim);
        int adjacentCol = col == 0 ? 1 : 6;
        board.setPiece(new Location(row + direction, adjacentCol), new Bishop(attacker));
        board.setPiece(new Location(row, adjacentCol), new Rook(victim));
        startCastlingRightsTurn(board, state, attacker);

        assertSuccessfulMove(board, state, row + direction, adjacentCol, row, col);
        assertRightsForColor(state, victim, col != 7, col != 0);
        playCastlingRightsWaitingMove(board, state, victim, attacker == BLACK);
        assertSuccessfulMove(board, state, row, col, row + direction, adjacentCol);
        assertSuccessfulMove(board, state, row, adjacentCol, row, col);
        assertRightsForColor(state, victim, col != 7, col != 0);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 0, 6, 1, KNIGHT", "BLACK, 0, 7, 1, 6, KNIGHT",
                "WHITE, 5, 0, 6, 1, ROOK", "BLACK, 2, 7, 1, 6, ROOK",
                "WHITE, 7, 1, 6, 0, ROOK", "BLACK, 0, 6, 1, 7, ROOK"})
    void makeMove_IneligiblePieceCaptured_PreservesRights(
            PieceColor victim, int toRow, int toCol, int fromRow, int fromCol, PieceType type) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        PieceColor attacker = oppositeCastlingColor(victim);
        // A corner knight isolates piece-type validation without changing historical rights.
        Piece piece = type == PieceType.ROOK ? new Rook(victim) : new Knight(victim);
        board.setPiece(new Location(toRow, toCol), piece);
        board.setPiece(new Location(fromRow, fromCol), new Bishop(attacker));
        startCastlingRightsTurn(board, state, attacker);

        assertSuccessfulMove(board, state, fromRow, fromCol, toRow, toCol);
        assertCastlingRights(state, true, true, true, true);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 0, 7", "WHITE, 7, 0, 0",
                "BLACK, 0, 7, 7", "BLACK, 0, 7, 0"})
    void makeMove_EligibleRookCapturesEligibleRook_RevokesBothRights(
            PieceColor color, int fromRow, int toRow, int col) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        startCastlingRightsTurn(board, state, color);

        assertSuccessfulMove(board, state, fromRow, col, toRow, col);
        assertCastlingRights(state, col != 7, col != 0, col != 7, col != 0);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, KING, 7, 4, 7, 6, CASTLE", "WHITE, KING, 7, 4, 7, 2, CASTLE",
                "BLACK, KING, 0, 4, 0, 6, CASTLE", "BLACK, KING, 0, 4, 0, 2, CASTLE",
                "WHITE, ROOK, 7, 4, 7, 6, NORMAL", "BLACK, ROOK, 0, 4, 0, 2, NORMAL",
                "WHITE, KING, 7, 4, 7, 5, NORMAL", "BLACK, KING, 0, 4, 0, 3, NORMAL",
                "WHITE, KING, 6, 4, 6, 6, NORMAL", "BLACK, KING, 1, 4, 0, 2, NORMAL",
                "WHITE, KING, 7, 3, 7, 2, NORMAL", "BLACK, KING, 0, 5, 0, 6, NORMAL",
                "WHITE, KING, 7, 4, 6, 6, NORMAL", "BLACK, KING, 0, 4, 1, 2, NORMAL",
                "WHITE, KING, 7, 4, 7, 0, NORMAL", "BLACK, KING, 0, 4, 0, 7, NORMAL"})
    void createCandidates_CastlingGeometry_CreatesCorrectMove(
            PieceColor color, PieceType type, int fromRow, int fromCol,
            int toRow, int toCol, MoveType expectedType) {
        Board board = new Board(false);
        GameState state = new GameState("Alice", "Bob");
        Location from = new Location(fromRow, fromCol);
        Location to = new Location(toRow, toCol);
        Piece piece = type == PieceType.KING ? new King(color) : new Rook(color);
        board.setPiece(from, piece);
        if (expectedType == MoveType.CASTLE) {
            board.setPiece(new Location(toRow, toCol == 6 ? 7 : 0), new Rook(color));
        }
        Piece[][] before = board.getSnapshot();
        List<Move> candidates = state.createCandidates(board, from, to);
        assertEquals(1, candidates.size());
        Move move = candidates.get(0);
        assertEquals(expectedType, move.getMoveType());
        assertEquals(from, move.getFrom());
        assertEquals(to, move.getTo());
        assertSame(piece, move.getMovedPiece());
        assertTrue(move.getCapturedPiece().isEmpty());
        assertTrue(move.getPromotion().isEmpty());
        assertTrue(move.getCapturedLocation().isEmpty());
        if (expectedType == MoveType.CASTLE) {
            assertEquals(new RookMovement(new Location(toRow, toCol == 6 ? 7 : 0),
                    new Location(toRow, toCol == 6 ? 5 : 3)), move.getRookMovement().orElseThrow());
        } else {
            assertTrue(move.getRookMovement().isEmpty());
        }
        assertBoardUnchanged(before, board.getSnapshot());
        assertCastlingRights(state, true, true, true, true);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6, 7, 5, 0", "WHITE, 7, 2, 0, 3, 7",
                "BLACK, 0, 6, 7, 5, 0", "BLACK, 0, 2, 0, 3, 7"})
    void leavesKingAttacked_CastlingCandidate_SimulatesBothPieces(
            PieceColor color, int row, int kingCol, int rookFrom, int rookTo, int attackerCol) {
        Board board = new Board(false);
        GameState state = new GameState("Alice", "Bob");
        Location from = new Location(row, 4);
        Location to = new Location(row, kingCol);
        King king = new King(color);
        board.setPiece(from, king);
        board.setPiece(new Location(row, rookFrom), new Rook(color));
        board.setPiece(new Location(row, attackerCol), new Rook(oppositeCastlingColor(color)));
        board.setPiece(new Location(7 - row, 4), new King(oppositeCastlingColor(color)));
        Piece[][] before = board.getSnapshot();
        Move move = new Move(from, to, king, null, null, MoveType.CASTLE,
                new RookMovement(new Location(row, rookFrom), new Location(row, rookTo)));

        // This deliberately starts in check: this method tests the final position only.
        assertTrue(board.isKingAttacked(color));
        assertFalse(state.leavesKingAttacked(board, color, move));
        assertBoardUnchanged(before, board.getSnapshot());
        assertCastlingRights(state, true, true, true, true);
        assertTrue(state.getMoveHistory().isEmpty());
        assertBookkeeping(state, 0, 1, Optional.empty());
        assertEquals("Alice", state.getActivePlayerName());
        assertEquals(Status.IN_PROGRESS, state.getStatus());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6, 7, 5, 1", "WHITE, 7, 2, 0, 3, 1",
                "BLACK, 0, 6, 7, 5, 1", "BLACK, 0, 2, 0, 3, 1",
                "WHITE, 7, 6, 7, 5, 0", "WHITE, 7, 2, 0, 3, 0",
                "BLACK, 0, 6, 7, 5, 0", "BLACK, 0, 2, 0, 3, 0"})
    void makeMove_ValidCastling_UpdatesBoardAndGameState(
            PieceColor color, int row, int kingCol, int rookFrom, int rookTo, int pendingTarget) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        if (pendingTarget == 1) {
            PieceColor opponent = oppositeCastlingColor(color);
            int pawnRow = opponent == WHITE ? 6 : 1;
            int pawnTo = opponent == WHITE ? 4 : 3;
            board.setPiece(new Location(pawnRow, 1), new Pawn(opponent));
            if (color == WHITE) {
                playCastlingRightsWaitingMove(board, state, WHITE, false);
            }
            assertSuccessfulMove(board, state, pawnRow, 1, pawnTo, 1);
            assertBookkeeping(state, 0, color == WHITE ? 2 : 1,
                    Optional.of(new Location((pawnRow + pawnTo) / 2, 1)));
        } else {
            playCastlingRightsWaitingMove(board, state, WHITE, false);
            if (color == WHITE) {
                playCastlingRightsWaitingMove(board, state, BLACK, false);
            }
            assertBookkeeping(state, color == WHITE ? 2 : 1,
                    color == WHITE ? 2 : 1, Optional.empty());
        }

        Location from = new Location(row, 4);
        Location to = new Location(row, kingCol);
        Location rookSource = new Location(row, rookFrom);
        Location rookDestination = new Location(row, rookTo);
        Piece king = board.getPiece(from).orElseThrow();
        Piece rook = board.getPiece(rookSource).orElseThrow();
        Piece[][] expected = board.getSnapshot();
        expected[row][4] = null;
        expected[row][rookFrom] = null;
        expected[row][kingCol] = king;
        expected[row][rookTo] = rook;
        List<Move> history = new ArrayList<>(state.getMoveHistory());
        Map<PieceType, Integer> whiteCaptures = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> blackCaptures = state.getPiecesCapturedByBlackPlayer();
        int halfmove = state.getHalfmoveClock();
        int fullmove = state.getFullmoveNumber();

        assertTrue(state.getLegalDestinations(board, from).contains(to));
        MoveResult result = state.makeMove(board, from, to);
        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        Move move = result.getMove().orElseThrow();
        assertEquals(MoveType.CASTLE, move.getMoveType());
        assertEquals(from, move.getFrom());
        assertEquals(to, move.getTo());
        assertSame(king, move.getMovedPiece());
        assertEquals(new RookMovement(rookSource, rookDestination), move.getRookMovement().orElseThrow());
        assertTrue(move.getCapturedPiece().isEmpty());
        assertTrue(move.getPromotion().isEmpty());
        assertTrue(move.getCapturedLocation().isEmpty());
        assertSame(king, board.getPiece(to).orElseThrow());
        assertSame(rook, board.getPiece(rookDestination).orElseThrow());
        assertBoardUnchanged(expected, board.getSnapshot());
        history.add(move);
        assertEquals(history, state.getMoveHistory());
        assertEquals(whiteCaptures, state.getPiecesCapturedByWhitePlayer());
        assertEquals(blackCaptures, state.getPiecesCapturedByBlackPlayer());
        assertBookkeeping(state, halfmove + 1, fullmove + (color == BLACK ? 1 : 0), Optional.empty());
        assertEquals(color == WHITE ? "Bob" : "Alice", state.getActivePlayerName());
        assertRightsForColor(state, color, false, false);
        assertEquals(Status.IN_PROGRESS, state.getStatus());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, -1, 4, 0", "BLACK, 0, 1, 4, 0",
                "WHITE, 7, -1, 7, 1", "WHITE, 7, -1, 0, 1",
                "BLACK, 0, 1, 7, 1", "BLACK, 0, 1, 0, 1",
                "WHITE, 7, -1, 7, 2", "WHITE, 7, -1, 0, 2",
                "BLACK, 0, 1, 7, 2", "BLACK, 0, 1, 0, 2"})
    void makeMove_CastlingRightsRevoked_RejectsCastle(
            PieceColor color, int row, int direction, int col, int scenario) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        PieceColor opponent = oppositeCastlingColor(color);
        if (scenario == 2) {
            int adjacentCol = col == 0 ? 1 : 6;
            int attackerRow = row + 2 * direction;
            board.setPiece(new Location(attackerRow, col), new Rook(opponent));
            board.setPiece(new Location(row, adjacentCol), new Rook(color));
            startCastlingRightsTurn(board, state, opponent);
            assertSuccessfulMove(board, state, attackerRow, col, row, col);
            playCastlingRightsWaitingMove(board, state, color, opponent == BLACK);
            assertSuccessfulMove(board, state, row, col, attackerRow, col);
            assertSuccessfulMove(board, state, row, adjacentCol, row, col);
            playCastlingRightsWaitingMove(board, state, opponent, false);
        } else {
            startCastlingRightsTurn(board, state, color);
            assertSuccessfulMove(board, state, row, col, row + direction, col);
            playCastlingRightsWaitingMove(board, state, opponent, color == BLACK);
            assertSuccessfulMove(board, state, row + direction, col, row, col);
            playCastlingRightsWaitingMove(board, state, opponent, color == WHITE);
        }
        Location from = new Location(row, 4);
        boolean kingside = scenario != 0 && col != 7;
        boolean queenside = scenario != 0 && col != 0;
        assertRightsForColor(state, color, kingside, queenside);
        assertFalse(board.isKingAttacked(color));
        if (!kingside) {
            assertCastleRejected(board, state, from, new Location(row, 6));
        } else {
            assertTrue(state.getLegalDestinations(board, from).contains(new Location(row, 6)));
        }
        if (!queenside) {
            assertCastleRejected(board, state, from, new Location(row, 2));
        } else {
            assertTrue(state.getLegalDestinations(board, from).contains(new Location(row, 2)));
        }
        assertRightsForColor(state, color, kingside, queenside);
    }

    private static void assertCastleRejected(Board board, GameState state, Location from, Location to) {
        boolean whiteKing = state.hasCastlingRight(WHITE, true);
        boolean whiteQueen = state.hasCastlingRight(WHITE, false);
        boolean blackKing = state.hasCastlingRight(BLACK, true);
        boolean blackQueen = state.hasCastlingRight(BLACK, false);
        assertFalse(state.getPseudoLegalDestinations(board, board.getPiece(from).orElseThrow(), from)
                .contains(to));
        assertFalse(state.getLegalDestinations(board, from).contains(to));
        assertRejectedMovePreservesState(board, state, from, to, MoveResult.Status.ILLEGAL_MOVE);
        assertCastlingRights(state, whiteKing, whiteQueen, blackKing, blackQueen);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6, 4, 6", "WHITE, 7, 7, 3, 5", "WHITE, 7, 7, 5, 3",
                "BLACK, 0, 1, 4, 2", "BLACK, 0, 0, 3, 5", "BLACK, 0, 0, 5, 3"})
    void makeMove_KingOutsideHomeSquare_RejectsCastle(
            PieceColor color, int homeRow, int row, int fromCol, int toCol) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        // Deliberately inconsistent history: an off-home king with rights still available.
        Location home = new Location(homeRow, 4);
        Location from = new Location(row, fromCol);
        board.setPiece(from, board.getPiece(home).orElseThrow());
        board.setPiece(home, null);
        startCastlingRightsTurn(board, state, color);
        assertCastleRejected(board, state, from, new Location(row, toCol));
        assertCastlingRights(state, true, true, true, true);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 7, 0", "WHITE, 7, 0, 0", "BLACK, 0, 7, 0", "BLACK, 0, 0, 0",
                "WHITE, 7, 7, 1", "WHITE, 7, 0, 1", "BLACK, 0, 7, 1", "BLACK, 0, 0, 1",
                "WHITE, 7, 7, 2", "WHITE, 7, 0, 2", "BLACK, 0, 7, 2", "BLACK, 0, 0, 2"})
    void makeMove_InvalidCastlingRook_RejectsCastle(
            PieceColor color, int row, int rookCol, int scenario) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        Piece replacement = null;
        if (scenario == 1) {
            replacement = new Knight(color);
        } else if (scenario == 2) {
            replacement = new Rook(oppositeCastlingColor(color));
        }
        // Defensive fixture: rights are available even though the corner rook is invalid.
        board.setPiece(new Location(row, rookCol), replacement);
        startCastlingRightsTurn(board, state, color);
        Location from = new Location(row, 4);
        assertCastleRejected(board, state, from, new Location(row, rookCol == 7 ? 6 : 2));
        assertCastlingRights(state, true, true, true, true);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 1, WHITE", "WHITE, 7, 1, BLACK",
                "WHITE, 7, 2, WHITE", "WHITE, 7, 2, BLACK",
                "WHITE, 7, 3, WHITE", "WHITE, 7, 3, BLACK",
                "WHITE, 7, 5, WHITE", "WHITE, 7, 5, BLACK",
                "WHITE, 7, 6, WHITE", "WHITE, 7, 6, BLACK",
                "BLACK, 0, 1, BLACK", "BLACK, 0, 1, WHITE",
                "BLACK, 0, 2, BLACK", "BLACK, 0, 2, WHITE",
                "BLACK, 0, 3, BLACK", "BLACK, 0, 3, WHITE",
                "BLACK, 0, 5, BLACK", "BLACK, 0, 5, WHITE",
                "BLACK, 0, 6, BLACK", "BLACK, 0, 6, WHITE"})
    void makeMove_ObstructedCastlingPath_RejectsCastle(
            PieceColor color, int row, int blockedCol, PieceColor blockerColor) {
        Board board = createCastlingRightsBoard();
        GameState state = new GameState("Alice", "Bob");
        // Each invocation blocks exactly one square; use structural query before attack filtering.
        board.setPiece(new Location(row, blockedCol), new Knight(blockerColor));
        startCastlingRightsTurn(board, state, color);
        Location from = new Location(row, 4);
        Location to = new Location(row, blockedCol > 4 ? 6 : 2);
        assertCastleRejected(board, state, from, to);
        assertCastlingRights(state, true, true, true, true);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6, 4", "WHITE, 7, 6, 5", "WHITE, 7, 6, 6",
        "WHITE, 7, 2, 4", "WHITE, 7, 2, 3", "WHITE, 7, 2, 2",
        "BLACK, 0, 6, 4", "BLACK, 0, 6, 5", "BLACK, 0, 6, 6",
        "BLACK, 0, 2, 4", "BLACK, 0, 2, 3", "BLACK, 0, 2, 2"})
    void makeMove_KingPathAttacked_RejectsCastle(
            PieceColor color, int row, int destinationCol, int attackedCol) {
        GameState state = new GameState("Alice", "Bob");
        Board board = createCastleSafetyBoard(state, color, row, destinationCol);
        PieceColor opponent = oppositeCastlingColor(color);
        board.setPiece(new Location(3, attackedCol), new Rook(opponent));
        Location from = new Location(row, 4);
        Location to = new Location(row, destinationCol);
        int transitCol = (4 + destinationCol) / 2;

        for (int col : new int[]{4, transitCol, destinationCol}) {
            assertEquals(col == attackedCol,
                    board.isSquareAttacked(new Location(row, col), opponent));
        }
        assertTrue(state.getPseudoLegalDestinations(board,
                board.getPiece(from).orElseThrow(), from).contains(to));
        Move candidate = state.createCandidates(board, from, to).get(0);
        assertEquals(attackedCol == destinationCol,
                state.leavesKingAttacked(board, color, candidate));
        assertTrue(state.filterLegal(board, color, List.of(candidate)).isEmpty());
        assertFalse(state.getLegalDestinations(board, from).contains(to));
        assertRejectedMovePreservesState(board, state, from, to, MoveResult.Status.ILLEGAL_MOVE);
        assertCastlingRights(state, true, true, true, true);
        state.evaluatePosition(board);
        assertEquals(Status.IN_PROGRESS, state.getStatus());
    }

    private static Board createCastleSafetyBoard(GameState state, PieceColor color,
                                                 int row, int destinationCol) {
        Board board = new Board(false);
        board.setPiece(new Location(row, 4), new King(color));
        board.setPiece(new Location(7 - row, 4), new King(oppositeCastlingColor(color)));
        board.setPiece(new Location(row, destinationCol == 6 ? 7 : 0), new Rook(color));
        if (color == BLACK) {
            board.setPiece(new Location(6, 1), new Knight(WHITE));
            assertSuccessfulMove(board, state, 6, 1, 4, 0);
        }
        return board;
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6, 7", "WHITE, 7, 2, 0", "WHITE, 7, 2, 1",
        "BLACK, 0, 6, 7", "BLACK, 0, 2, 0", "BLACK, 0, 2, 1"})
    void makeMove_OutsideKingPathAttacked_AllowsCastle(
            PieceColor color, int row, int destinationCol, int attackedCol) {
        GameState state = new GameState("Alice", "Bob");
        Board board = createCastleSafetyBoard(state, color, row, destinationCol);
        PieceColor opponent = oppositeCastlingColor(color);
        board.setPiece(new Location(3, attackedCol), new Rook(opponent));
        Location from = new Location(row, 4);
        Location to = new Location(row, destinationCol);
        assertTrue(board.isSquareAttacked(new Location(row, attackedCol), opponent));
        for (int col : new int[]{4, (4 + destinationCol) / 2, destinationCol}) {
            assertFalse(board.isSquareAttacked(new Location(row, col), opponent));
        }
        assertTrue(state.getLegalDestinations(board, from).contains(to));
        int historySize = state.getMoveHistory().size();
        assertSuccessfulMove(board, state, row, 4, row, destinationCol);
        assertEquals(historySize + 1, state.getMoveHistory().size());
        assertEquals(MoveType.CASTLE, state.getMoveHistory().get(historySize).getMoveType());
        assertFalse(board.isKingAttacked(color));
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7", "BLACK, 0"})
    void getLegalDestinations_CastlingQueries_PreserveState(PieceColor color, int row) {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = createCastlingRightsBoard();
        startCastlingRightsTurn(board, state, color);
        clock.start();
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        String active = state.getActivePlayerName();
        int halfmove = state.getHalfmoveClock();
        int fullmove = state.getFullmoveNumber();
        Optional<Location> enPassant = state.getEnPassantTarget();
        Map<PieceType, Integer> whiteCaptures = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> blackCaptures = state.getPiecesCapturedByBlackPlayer();

        EasyMock.reset(timeSource);
        EasyMock.replay(timeSource);
        for (int iteration = 0; iteration < 2; iteration++) {
            for (PieceColor player : PieceColor.values()) {
                int homeRow = player == WHITE ? 7 : 0;
                Location from = new Location(homeRow, 4);
                for (int destinationCol : new int[]{2, 6}) {
                    Location to = new Location(homeRow, destinationCol);
                    List<Move> candidates = state.createCandidates(board, from, to);
                    assertFalse(state.leavesKingAttacked(board, player, candidates.get(0)));
                    assertEquals(candidates, state.filterLegal(board, player, candidates));
                    assertEquals(player == color,
                            state.getLegalDestinations(board, from).contains(to));
                }
                assertTrue(state.hasLegalMove(board, player));
            }
            state.evaluatePosition(board);
            assertEquals(Status.IN_PROGRESS, state.getStatus());
        }
        EasyMock.verify(timeSource);
        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(history, state.getMoveHistory());
        assertEquals(active, state.getActivePlayerName());
        assertBookkeeping(state, halfmove, fullmove, enPassant);
        assertEquals(whiteCaptures, state.getPiecesCapturedByWhitePlayer());
        assertEquals(blackCaptures, state.getPiecesCapturedByBlackPlayer());
        assertCastlingRights(state, true, true, true, true);
        setTime(timeSource, 2_000_000_000L);
        assertRemaining(clock, color == WHITE ? 178L : 180L, color == BLACK ? 178L : 180L);
        assertTrue(state.getLegalDestinations(board, new Location(row, 4)).containsAll(
                List.of(new Location(row, 2), new Location(row, 6))));
    }

    @ParameterizedTest
    @CsvSource({"0", "1"})
    void makeMove_CastlingGivesCheck_EvaluatesPosition(int matingPosition) {
        Board board = new Board(false);
        GameState state = new GameState("Alice", "Bob");
        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(7, 7), new Rook(WHITE));
        board.setPiece(new Location(0, 5), new King(BLACK));
        if (matingPosition == 1) {
            // Queen covers e8, e7 and g8; knight covers g7.
            board.setPiece(new Location(2, 4), new Queen(WHITE));
            board.setPiece(new Location(3, 7), new Knight(WHITE));
        }
        assertFalse(board.isKingAttacked(WHITE));
        assertFalse(board.isKingAttacked(BLACK));
        assertSuccessfulMove(board, state, 7, 4, 7, 6);
        assertTrue(board.isKingAttacked(BLACK));
        assertEquals(matingPosition == 0, state.hasLegalMove(board, BLACK));
        assertEquals(matingPosition == 1 ? Status.CHECKMATE : Status.IN_PROGRESS,
                state.getStatus());
        assertEquals("Bob", state.getActivePlayerName());
        assertEquals(MoveType.CASTLE, state.getMoveHistory().get(0).getMoveType());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6", "WHITE, 7, 2", "BLACK, 0, 6", "BLACK, 0, 2"})
    void makeMove_SuccessfulCastling_SwitchesClockExactlyOnce(
            PieceColor color, int row, int destinationCol) {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = createCastleSafetyBoard(state, color, row, destinationCol);
        clock.start();
        int historySize = state.getMoveHistory().size();
        int halfmove = state.getHalfmoveClock();
        int fullmove = state.getFullmoveNumber();
        Location from = new Location(row, 4);
        Location to = new Location(row, destinationCol);
        Location rookFrom = new Location(row, destinationCol == 6 ? 7 : 0);
        Location rookTo = new Location(row, (4 + destinationCol) / 2);
        Piece king = board.getPiece(from).orElseThrow();
        Piece rook = board.getPiece(rookFrom).orElseThrow();

        EasyMock.reset(timeSource);
        EasyMock.expect(timeSource.getAsLong()).andAnswer(() -> {
            assertSame(king, board.getPiece(from).orElseThrow());
            assertSame(rook, board.getPiece(rookFrom).orElseThrow());
            assertTrue(board.getPiece(to).isEmpty());
            assertTrue(board.getPiece(rookTo).isEmpty());
            assertRightsForColor(state, color, true, true);
            assertEquals(historySize, state.getMoveHistory().size());
            assertBookkeeping(state, halfmove, fullmove, Optional.empty());
            assertEquals(color == WHITE ? "Alice" : "Bob", state.getActivePlayerName());
            return 2_000_000_000L;
        }).times(2);

        EasyMock.replay(timeSource);
        assertSuccessfulMove(board, state, row, 4, row, destinationCol);
        EasyMock.verify(timeSource);
        assertSame(king, board.getPiece(to).orElseThrow());
        assertSame(rook, board.getPiece(rookTo).orElseThrow());
        assertTrue(board.getPiece(from).isEmpty());
        assertTrue(board.getPiece(rookFrom).isEmpty());
        assertRightsForColor(state, color, false, false);
        assertEquals(historySize + 1, state.getMoveHistory().size());
        assertEquals(MoveType.CASTLE, state.getMoveHistory().get(historySize).getMoveType());
        assertBookkeeping(state, halfmove + 1, fullmove + (color == BLACK ? 1 : 0),
                Optional.empty());
        assertEquals(color == WHITE ? "Bob" : "Alice", state.getActivePlayerName());

        setTime(timeSource, 2_000_000_000L);
        assertRemaining(clock, color == WHITE ? 178L : 180L, color == BLACK ? 178L : 180L);
        setTime(timeSource, 5_000_000_000L);
        assertRemaining(clock, color == WHITE ? 178L : 177L, color == BLACK ? 178L : 177L);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6, 0", "WHITE, 7, 6, 1", "WHITE, 7, 2, 0", "WHITE, 7, 2, 1",
        "BLACK, 0, 6, 0", "BLACK, 0, 6, 1", "BLACK, 0, 2, 0", "BLACK, 0, 2, 1"})
    void makeMove_RejectedCastling_DoesNotSwitchClock(
            PieceColor color, int row, int destinationCol, int attacked) {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = createCastleSafetyBoard(state, color, row, destinationCol);
        int transitCol = (4 + destinationCol) / 2;
        if (attacked == 1) {
            board.setPiece(new Location(3, transitCol), new Rook(oppositeCastlingColor(color)));
        } else {
            board.setPiece(new Location(row, transitCol), new Knight(color));
        }
        clock.start();
        assertRejectedMovePreservesClock(board, state, clock, timeSource,
                new Location(row, 4), new Location(row, destinationCol),
                MoveResult.Status.ILLEGAL_MOVE, 2_000_000_000L);
        assertCastlingRights(state, true, true, true, true);
        setTime(timeSource, 5_000_000_000L);
        assertRemaining(clock, color == WHITE ? 175L : 180L, color == BLACK ? 175L : 180L);
    }

    private static void assertNoMoveRecorded(
            GameState gameState, Status expectedStatus) {
        assertEquals("White", gameState.getActivePlayerName());
        assertTrue(gameState.getMoveHistory().isEmpty());
        assertEquals(expectedStatus, gameState.getStatus());
        for (PieceType pieceType : PieceType.values()) {
            assertEquals(0, gameState.getCapturedPieceCount(WHITE, pieceType));
            assertEquals(0, gameState.getCapturedPieceCount(BLACK, pieceType));
        }
    }

    private static void assertBoardUnchanged(Piece[][] before, Piece[][] after) {
        for (int row = 0; row < 8; row++) {
            assertArrayEquals(before[row], after[row]);
        }
    }

    private static void assertSuccessfulMove(
            Board board, GameState gameState,
            int fromRow, int fromCol, int toRow, int toCol) {
        MoveResult result = gameState.makeMove(
                board,
                new Location(fromRow, fromCol),
                new Location(toRow, toCol));

        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
    }

    private static void assertBookkeeping(
            GameState gameState, int halfmoveClock,
            int fullmoveNumber, Optional<Location> enPassantTarget) {
        assertEquals(halfmoveClock, gameState.getHalfmoveClock());
        assertEquals(fullmoveNumber, gameState.getFullmoveNumber());
        assertEquals(enPassantTarget, gameState.getEnPassantTarget());
    }

    private static void assertRejectedMovePreservesState(
            Board board, GameState gameState,
            Location from, Location to, MoveResult.Status expectedStatus) {
        int halfmoveClock = gameState.getHalfmoveClock();
        int fullmoveNumber = gameState.getFullmoveNumber();
        Optional<Location> enPassantTarget = gameState.getEnPassantTarget();

        Piece[][] before = board.getSnapshot();
        List<Move> moveHistory = gameState.getMoveHistory();
        String activePlayer = gameState.getActivePlayerName();
        Status status = gameState.getStatus();

        Map<PieceType, Integer> whiteCaptures = gameState.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> blackCaptures = gameState.getPiecesCapturedByBlackPlayer();

        MoveResult result = gameState.makeMove(board, from, to);

        assertEquals(expectedStatus, result.getStatus());
        assertTrue(result.getMove().isEmpty());

        assertBookkeeping(gameState, halfmoveClock,
                fullmoveNumber, enPassantTarget);

        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(moveHistory, gameState.getMoveHistory());
        assertEquals(activePlayer, gameState.getActivePlayerName());
        assertEquals(status, gameState.getStatus());
        assertEquals(whiteCaptures, gameState.getPiecesCapturedByWhitePlayer());
        assertEquals(blackCaptures, gameState.getPiecesCapturedByBlackPlayer());
    }

    @ParameterizedTest
    @CsvSource({"0, 60000000000", "1, 0", "1, 2000000000", "1, 59999999999"})
    void checkTimeout_PositiveOrUntimed_DoesNotTerminate(int minutes, long elapsed) {
        long start = 123L;
        LongSupplier source = EasyMock.mock(LongSupplier.class);
        if (minutes > 0) {
            EasyMock.expect(source.getAsLong()).andReturn(start);
            EasyMock.expect(source.getAsLong()).andReturn(start + elapsed);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(minutes, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        clock.start();

        assertFalse(state.checkTimeout(board));
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertFalse(state.isGameOver());
        assertEquals(Optional.empty(), state.getWinner());
        assertEquals("Alice", state.getActivePlayerName());
        assertTrue(state.getMoveHistory().isEmpty());
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 60000000000", "WHITE, 60000000001",
        "BLACK, 60000000000", "BLACK, 90000000000"})
    void checkTimeout_ActivePlayerFlags_RecordsOpponentWinAndFreezesClock(
            PieceColor flagging, long elapsed) {
        long start = 123L;
        LongSupplier source = mockTimeSource(start);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        clock.start();
        long turnStart = start;
        if (flagging == BLACK) {
            turnStart += 2_000_000_000L;
            setTime(source, turnStart);
            assertSuccessfulMove(board, state, 6, 4, 4, 4);
        }
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        Map<PieceType, Integer> whiteCaptures = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> blackCaptures = state.getPiecesCapturedByBlackPlayer();
        int halfmove = state.getHalfmoveClock();
        int fullmove = state.getFullmoveNumber();
        Optional<Location> target = state.getEnPassantTarget();
        String activePlayer = state.getActivePlayerName();

        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(turnStart + elapsed);
        EasyMock.replay(source);
        assertTrue(state.checkTimeout(board));
        EasyMock.verify(source);

        assertEquals(Status.TIMEOUT, state.getStatus());
        assertTrue(state.isGameOver());
        assertEquals(Optional.of(flagging == WHITE ? BLACK : WHITE), state.getWinner());
        assertRemaining(clock, flagging == WHITE ? 0L : 58L, flagging == WHITE ? 60L : 0L);
        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(history, state.getMoveHistory());
        assertEquals(whiteCaptures, state.getPiecesCapturedByWhitePlayer());
        assertEquals(blackCaptures, state.getPiecesCapturedByBlackPlayer());
        assertBookkeeping(state, halfmove, fullmove, target);
        assertCastlingRights(state, true, true, true, true);
        assertEquals(activePlayer, state.getActivePlayerName());
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, KING, true", "BLACK, KING, true",
        "WHITE, KNIGHT, true", "BLACK, BISHOP, true",
        "WHITE, BISHOPS, true", "BLACK, BISHOPS, true",
        "WHITE, TWO_KNIGHTS, false", "BLACK, TWO_KNIGHTS, false",
        "WHITE, SUPPORTED_KNIGHT, false", "BLACK, SUPPORTED_KNIGHT, false"})
    void checkTimeout_MatingMaterial_AdjudicatesDrawOrWin(
            PieceColor flagging, String material, boolean draw) {
        PieceColor opponent = flagging == WHITE ? BLACK : WHITE;
        Board board = new Board(false);
        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));
        placeTimeoutMaterial(board, opponent, flagging, material);
        if (draw && !material.equals("KING")) {
            board.setPiece(new Location(3, 6), new Queen(flagging));
        }
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        clock.start();
        if (flagging == BLACK) {
            assertSuccessfulMove(board, state, 7, 4, 7, 5);
        }
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertEquals(Optional.empty(), state.getWinner());
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_122L);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_123L);
        EasyMock.replay(source);

        assertFalse(state.checkTimeout(board));
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertTrue(state.checkTimeout(board));
        assertEquals(Status.TIMEOUT, state.getStatus());
        assertEquals(draw ? Optional.empty() : Optional.of(opponent), state.getWinner());
        assertRemaining(clock, flagging == WHITE ? 0L : 60L, flagging == BLACK ? 0L : 60L);
        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(history, state.getMoveHistory());
        EasyMock.verify(source);
    }

    private void placeTimeoutMaterial(Board board, PieceColor opponent,
                                      PieceColor flagging, String material) {
        switch (material) {
            case "KING":
                // Extra flagging material must not give a bare king mating power.
                board.setPiece(new Location(3, 6), new Rook(flagging));
                break;
            case "KNIGHT":
                board.setPiece(new Location(4, 1), new Knight(opponent));
                break;
            case "BISHOP":
                board.setPiece(new Location(3, 1), new Bishop(opponent));
                break;
            case "BISHOPS":
                board.setPiece(new Location(3, 1), new Bishop(opponent));
                board.setPiece(new Location(4, 2), new Bishop(opponent));
                board.setPiece(new Location(2, 2), new Bishop(flagging));
                break;
            case "TWO_KNIGHTS":
                board.setPiece(new Location(4, 1), new Knight(opponent));
                board.setPiece(new Location(4, 3), new Knight(opponent));
                break;
            case "SUPPORTED_KNIGHT":
                board.setPiece(new Location(4, 1), new Knight(opponent));
                board.setPiece(new Location(3, 6), new Rook(flagging));
                break;
            default:
                throw new IllegalArgumentException("Unexpected material: " + material);
        }
    }

    @ParameterizedTest
    @CsvSource({"TIMEOUT, WHITE", "TIMEOUT, BLACK", "CHECKMATE, WHITE", "CHECKMATE, BLACK",
        "STALEMATE, WHITE", "STALEMATE, BLACK", "COMPLETE, WHITE", "COMPLETE, BLACK"})
    void checkTimeout_TerminalGame_IsIdempotentAndRejectsFurtherMoves(
            Status terminal, PieceColor active) {
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        clock.start();
        if (active == BLACK) {
            assertSuccessfulMove(board, state, 6, 4, 4, 4);
        }
        if (terminal == Status.TIMEOUT) {
            setTime(source, 60_000_000_123L);
            assertTrue(state.checkTimeout(board));
        } else {
            // Simulate an already established terminal result; freezing other
            // terminal paths is tested separately in the lifecycle stage.
            state.setStatus(terminal);
        }
        Optional<PieceColor> expected = terminal == Status.TIMEOUT || terminal == Status.CHECKMATE
                ? Optional.of(active == WHITE ? BLACK : WHITE) : Optional.empty();
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        String activePlayer = state.getActivePlayerName();
        EasyMock.reset(source);
        EasyMock.replay(source);

        assertTrue(state.isGameOver());
        assertEquals(expected, state.getWinner());
        assertFalse(state.checkTimeout(board));
        assertFalse(state.checkTimeout(board));
        int row = active == WHITE ? 6 : 1;
        int destination = active == WHITE ? 5 : 2;
        MoveResult result = state.makeMove(board, new Location(row, 0),
                new Location(destination, 0));
        assertEquals(MoveResult.Status.GAME_OVER, result.getStatus());
        assertTrue(result.getMove().isEmpty());
        assertEquals(terminal, state.getStatus());
        assertEquals(expected, state.getWinner());
        assertEquals(history, state.getMoveHistory());
        assertEquals(activePlayer, state.getActivePlayerName());
        assertBoardUnchanged(before, board.getSnapshot());
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, LEGAL, false, 60000000000", "BLACK, LEGAL, false, 60000000001",
        "WHITE, EMPTY, false, 60000000000", "BLACK, WRONG, false, 60000000000",
        "WHITE, ILLEGAL, false, 60000000001", "WHITE, PROMOTION, false, 60000000000",
        "WHITE, LEGAL, true, 60000000000", "BLACK, LEGAL, true, 60000000001",
        "WHITE, CAPTURE, true, 60000000000"})
    void makeMove_DeadlineReached_RejectsBeforeMutation(
            PieceColor mover, String scenario, boolean finalCheck, long elapsed) {
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        if (mover == BLACK || scenario.equals("CAPTURE")) {
            assertSuccessfulMove(board, state, 6, 4, 4, 4);
        }
        if (scenario.equals("CAPTURE")) {
            assertSuccessfulMove(board, state, 1, 3, 3, 3);
            assertSuccessfulMove(board, state, 7, 6, 5, 5);
            assertSuccessfulMove(board, state, 0, 6, 2, 5);
        }
        Location from = new Location(mover == WHITE ? 6 : 1, 0);
        Location to = new Location(mover == WHITE ? 5 : 2, 0);
        PieceType promotion = null;
        switch (scenario) {
            case "EMPTY":
                from = new Location(4, 0);
                break;
            case "WRONG":
                from = new Location(6, 0);
                to = new Location(5, 0);
                break;
            case "ILLEGAL":
                to = new Location(3, 0);
                break;
            case "PROMOTION":
                promotion = PieceType.KING;
                break;
            case "CAPTURE":
                from = new Location(4, 4);
                to = new Location(3, 3);
                break;
            default:
                break;
        }
        if (finalCheck) {
            assertTrue(state.getLegalDestinations(board, from).contains(to));
        }
        clock.start();
        EasyMock.reset(source);
        if (finalCheck) {
            EasyMock.expect(source.getAsLong()).andReturn(60_000_000_122L);
        }
        EasyMock.expect(source.getAsLong()).andReturn(123L + elapsed);
        EasyMock.replay(source);
        assertTimeoutMovePreservesState(board, state, from, to, promotion,
                Optional.of(mover == WHITE ? BLACK : WHITE));
        assertRemaining(clock, mover == WHITE ? 0L : 60L, mover == WHITE ? 60L : 0L);
        EasyMock.verify(source);
    }

    private static void assertTimeoutMovePreservesState(Board board, GameState state,
            Location from, Location to, PieceType promotion, Optional<PieceColor> winner) {
        Piece[][] snapshot = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        Map<PieceType, Integer> white = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> black = state.getPiecesCapturedByBlackPlayer();
        int halfmove = state.getHalfmoveClock();
        int fullmove = state.getFullmoveNumber();
        Optional<Location> target = state.getEnPassantTarget();
        String active = state.getActivePlayerName();
        boolean whiteKing = state.hasCastlingRight(WHITE, true);
        boolean whiteQueen = state.hasCastlingRight(WHITE, false);
        boolean blackKing = state.hasCastlingRight(BLACK, true);
        boolean blackQueen = state.hasCastlingRight(BLACK, false);
        MoveResult result = state.makeMove(board, from, to, promotion);
        assertEquals(MoveResult.Status.GAME_OVER, result.getStatus());
        assertTrue(result.getMove().isEmpty());
        assertEquals(Status.TIMEOUT, state.getStatus());
        assertEquals(winner, state.getWinner());
        assertBoardUnchanged(snapshot, board.getSnapshot());
        assertEquals(history, state.getMoveHistory());
        assertEquals(white, state.getPiecesCapturedByWhitePlayer());
        assertEquals(black, state.getPiecesCapturedByBlackPlayer());
        assertBookkeeping(state, halfmove, fullmove, target);
        assertCastlingRights(state, whiteKing, whiteQueen, blackKing, blackQueen);
        assertEquals(active, state.getActivePlayerName());
    }

    @ParameterizedTest
    @CsvSource({"WHITE", "BLACK"})
    void makeMove_FinalPositiveTimestamp_CommitsExactlyOnce(PieceColor mover) {
        long start = 123L;
        LongSupplier source = mockTimeSource(start);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        clock.start();
        if (mover == BLACK) {
            start += 2_000_000_000L;
            setTime(source, start);
            assertSuccessfulMove(board, state, 6, 4, 4, 4);
        }
        Location from = new Location(mover == WHITE ? 6 : 1, 0);
        Location to = new Location(mover == WHITE ? 4 : 3, 0);
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        long accepted = start + 59_999_999_999L;
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(start + 2_000_000_000L);
        EasyMock.expect(source.getAsLong()).andAnswer(() -> {
            assertBoardUnchanged(before, board.getSnapshot());
            assertEquals(history, state.getMoveHistory());
            return accepted;
        });
        EasyMock.replay(source);
        MoveResult result = state.makeMove(board, from, to);
        EasyMock.verify(source);
        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertEquals(Optional.empty(), state.getWinner());
        assertEquals(history.size() + 1, state.getMoveHistory().size());
        assertEquals(result.getMove().orElseThrow(), state.getMoveHistory().get(history.size()));
        assertTrue(board.getPiece(from).isEmpty());
        assertEquals(new Pawn(mover), board.getPiece(to).orElseThrow());
        assertEquals(Optional.of(new Location((from.getRow() + to.getRow()) / 2, 0)),
                state.getEnPassantTarget());
        assertEquals(mover == WHITE ? "Bob" : "Alice", state.getActivePlayerName());
        setTime(source, accepted + 3_000_000_000L);
        assertRemaining(clock, mover == WHITE ? 1L : 55L, mover == WHITE ? 57L : 1L);
    }

    @ParameterizedTest
    @CsvSource({"PROMOTION, WHITE, 4", "PROMOTION, WHITE, 5",
        "EN_PASSANT, WHITE, 3", "CASTLE, WHITE, 6", "CASTLE, WHITE, 2",
        "CASTLE, BLACK, 6", "CASTLE, BLACK, 2"})
    void makeMove_SpecialMoveExpiresDuringValidation_PreservesState(
            String scenario, PieceColor mover, int col) {
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board;
        Location from;
        Location to;
        PieceType promotion = null;
        Optional<PieceColor> winner = Optional.empty();
        if (scenario.equals("PROMOTION")) {
            board = createPromotionBoard();
            from = new Location(1, 4);
            to = new Location(0, col);
            board.setPiece(from, new Pawn(WHITE));
            if (col == 5) {
                board.setPiece(to, new Rook(BLACK));
                winner = Optional.of(BLACK);
            }
            promotion = PieceType.QUEEN;
        } else if (scenario.equals("EN_PASSANT")) {
            board = createEnPassantBoard();
            board.setPiece(new Location(3, 4), new Pawn(WHITE));
            prepareWhiteEnPassant(board, state, col);
            from = new Location(3, 4);
            to = new Location(2, col);
            winner = Optional.of(BLACK);
        } else {
            int row = mover == WHITE ? 7 : 0;
            board = createCastleSafetyBoard(state, mover, row, col);
            from = new Location(row, 4);
            to = new Location(row, col);
            if (mover == BLACK) {
                winner = Optional.of(WHITE);
            }
        }
        assertTrue(state.getLegalDestinations(board, from).contains(to));
        clock.start();
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_122L);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_123L);
        EasyMock.replay(source);
        assertTimeoutMovePreservesState(board, state, from, to, promotion, winner);
        assertRemaining(clock, mover == WHITE ? 0L : 60L, mover == WHITE ? 60L : 0L);
        EasyMock.verify(source);
    }

    @Test
    void makeMove_InvalidBeforeDeadline_ContinuesUntilPolling() {
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        clock.start();
        Piece[][] before = board.getSnapshot();
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_122L);
        EasyMock.replay(source);
        assertRejectedMovePreservesState(board, state, new Location(6, 4),
                new Location(3, 4), MoveResult.Status.ILLEGAL_MOVE);
        EasyMock.verify(source);
        assertFalse(state.isGameOver());
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_124L);
        EasyMock.replay(source);
        assertTrue(state.checkTimeout(board));
        assertEquals(Status.TIMEOUT, state.getStatus());
        assertEquals(Optional.of(BLACK), state.getWinner());
        assertRemaining(clock, 0L, 60L);
        assertBoardUnchanged(before, board.getSnapshot());
        assertTrue(state.getMoveHistory().isEmpty());
        assertEquals("Alice", state.getActivePlayerName());
        assertBookkeeping(state, 0, 1, Optional.empty());
        assertCastlingRights(state, true, true, true, true);
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"CHECKMATE, WHITE", "STALEMATE, WHITE", "CHECKMATE, BLACK", "STALEMATE, BLACK"})
    void makeMove_TerminalResult_FreezesAtAcceptedTimestamp(Status terminal, PieceColor mover) {
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(false);
        PieceColor opponent = mover == WHITE ? BLACK : WHITE;
        Location from = new Location(2, 1);
        Location to = terminal == Status.CHECKMATE ? new Location(1, 1) : new Location(1, 2);
        board.setPiece(new Location(mover == WHITE ? 0 : 1, 0), new King(opponent));
        board.setPiece(new Location(2, 2), new King(mover));
        board.setPiece(from, new Queen(mover));
        if (mover == BLACK) {
            // White escapes check to a8, leaving Black to deliver the terminal move.
            assertSuccessfulMove(board, state, 1, 0, 0, 0);
        }
        assertTrue(state.getLegalDestinations(board, from).contains(to));
        clock.start();
        int size = state.getMoveHistory().size();
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(1_000_000_123L);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_122L);
        EasyMock.replay(source);
        MoveResult result = state.makeMove(board, from, to);
        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        assertEquals(terminal, state.getStatus());
        assertEquals(terminal == Status.CHECKMATE ? Optional.of(mover) : Optional.empty(),
                state.getWinner());
        assertEquals(size + 1, state.getMoveHistory().size());
        assertEquals(result.getMove().orElseThrow(), state.getMoveHistory().get(size));
        assertEquals(new Queen(mover), board.getPiece(to).orElseThrow());
        assertTrue(board.getPiece(from).isEmpty());
        assertEquals(mover == WHITE ? "Bob" : "Alice", state.getActivePlayerName());
        assertRemaining(clock, mover == WHITE ? 1L : 60L, mover == WHITE ? 60L : 1L);
        assertFalse(state.checkTimeout(board));
        assertEquals(terminal, state.getStatus());
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"CHECKMATE", "STALEMATE"})
    void evaluatePosition_LiveTerminalPosition_FreezesClock(Status terminal) {
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(false);
        board.setPiece(new Location(0, 0), new King(WHITE));
        board.setPiece(new Location(2, 2), new King(BLACK));
        board.setPiece(terminal == Status.CHECKMATE ? new Location(1, 1) : new Location(1, 2),
                new Queen(BLACK));
        clock.start();
        EasyMock.reset(source);
        EasyMock.expect(source.getAsLong()).andReturn(7_250_000_123L);
        EasyMock.replay(source);
        state.evaluatePosition(board);
        EasyMock.verify(source);
        assertEquals(terminal, state.getStatus());
        assertEquals(terminal == Status.CHECKMATE ? Optional.of(BLACK) : Optional.empty(),
                state.getWinner());
        assertRemaining(clock, 53L, 60L);
        assertFalse(state.checkTimeout(board));
        assertTrue(state.getMoveHistory().isEmpty());
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"TIMEOUT", "CHECKMATE", "STALEMATE", "COMPLETE"})
    void evaluatePosition_TerminalGame_PreservesResultAndDisablesSelection(Status terminal) {
        LongSupplier source = mockTimeSource(123L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        clock.start();
        if (terminal == Status.TIMEOUT) {
            setTime(source, 60_000_000_123L);
            assertTrue(state.checkTimeout(board));
        } else {
            setTime(source, 2_000_000_123L);
            state.setStatus(terminal);
        }
        Optional<PieceColor> winner = state.getWinner();
        Piece[][] before = board.getSnapshot();
        Location from = new Location(6, 4);
        Location to = new Location(4, 4);
        EasyMock.reset(source);
        EasyMock.replay(source);
        assertTrue(state.getLegalDestinations(board, from).isEmpty());
        assertTrue(state.hasLegalMove(board, WHITE));
        assertFalse(state.filterLegal(board, WHITE, state.createCandidates(board, from, to)).isEmpty());
        state.evaluatePosition(board);
        assertEquals(terminal, state.getStatus());
        assertEquals(winner, state.getWinner());
        assertTrue(state.isGameOver());
        assertFalse(state.checkTimeout(board));
        assertRejectedMovePreservesState(board, state, from, to, MoveResult.Status.GAME_OVER);
        assertBoardUnchanged(before, board.getSnapshot());
        assertRemaining(clock, terminal == Status.TIMEOUT ? 0L : 58L, 60L);
        EasyMock.verify(source);
    }

    private static LongSupplier mockTimeSource(long initialNanos) {
        LongSupplier timeSource = EasyMock.mock(LongSupplier.class);
        setTime(timeSource, initialNanos);
        return timeSource;
    }

    private static void setTime(LongSupplier timeSource, long nanos) {
        EasyMock.reset(timeSource);
        EasyMock.expect(timeSource.getAsLong()).andStubReturn(nanos);
        EasyMock.replay(timeSource);
    }

    private static void assertRemaining(GameClock clock,
                                        long whiteSeconds,
                                        long blackSeconds) {
        assertEquals(whiteSeconds, clock.getRemainingSeconds(WHITE));
        assertEquals(blackSeconds, clock.getRemainingSeconds(BLACK));
    }

    private static void assertRejectedMovePreservesClock(
            Board board, GameState gameState,
            GameClock clock, LongSupplier timeSource,
            Location from, Location to,
            MoveResult.Status expectedStatus,
            long nowNanos) {

        setTime(timeSource, nowNanos);

        long whiteBefore = clock.getRemainingSeconds(WHITE);
        long blackBefore = clock.getRemainingSeconds(BLACK);

        // An ongoing game checks the deadline once; terminal games do not sample.
        EasyMock.reset(timeSource);
        if (expectedStatus != MoveResult.Status.GAME_OVER) {
            EasyMock.expect(timeSource.getAsLong()).andReturn(nowNanos);
        }
        EasyMock.replay(timeSource);

        assertRejectedMovePreservesState(
                board, gameState, from, to, expectedStatus);

        EasyMock.verify(timeSource);

        // Restore the same timestamp before querying the clocks.
        setTime(timeSource, nowNanos);

        assertRemaining(clock, whiteBefore, blackBefore);
    }

    private static void assertGameOverPreservesClock(Status status) {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob", clock);

        clock.start();

        setTime(timeSource, 2_000_000_000L);

        gameState.setStatus(status);

        assertRejectedMovePreservesClock(
                board, gameState, clock, timeSource,
                new Location(6, 4),
                new Location(4, 4),
                MoveResult.Status.GAME_OVER,
                2_000_000_000L);

        assertEquals(status, gameState.getStatus());
        assertEquals("Alice", gameState.getActivePlayerName());
        assertTrue(gameState.getMoveHistory().isEmpty());
        setTime(timeSource, 5_000_000_000L);
        assertRemaining(clock, 178L, 180L);
    }

    private Board createPromotionBoard() {
        Board board = new Board(false);

        board.setPiece(new Location(5, 0), new King(WHITE));
        board.setPiece(new Location(0, 7), new King(BLACK));

        return board;
    }

    private void assertPromotionCandidates(
            GameState gameState, Board board,
            Location from, Location to) {

        List<PieceType> expectedTypes = List.of(
                PieceType.QUEEN,
                PieceType.ROOK,
                PieceType.BISHOP,
                PieceType.KNIGHT);

        List<Move> candidates =
                gameState.createCandidates(board, from, to);

        assertEquals(4, candidates.size());

        for (int i = 0; i < expectedTypes.size(); i++) {
            Move candidate = candidates.get(i);

            assertEquals(from, candidate.getFrom());
            assertEquals(to, candidate.getTo());
            assertEquals(MoveType.NORMAL, candidate.getMoveType());

            assertEquals(expectedTypes.get(i),
                    candidate.getPromotion().orElseThrow());

            assertSame(board.getPiece(from).orElseThrow(),
                    candidate.getMovedPiece());

            assertEquals(board.getPiece(to),
                    candidate.getCapturedPiece());
        }
    }

    @Test
    void resignTC169_WhiteResigns_BlackWins() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult result = gameState.resign(board, WHITE);

        assertEquals(MoveResult.Status.RESIGNED, result.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());
        assertEquals(Optional.of(BLACK), gameState.getWinner());
        assertEquals(Optional.of(WHITE), gameState.getResignedColor());
        assertTrue(gameState.isGameOver());
    }

    @Test
    void resignTC170_BlackResigns_WhiteWins() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        assertSuccessfulMove(board, gameState, 6, 4, 4, 4);

        MoveResult result = gameState.resign(board, BLACK);

        assertEquals(MoveResult.Status.RESIGNED, result.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());
        assertEquals(Optional.of(WHITE), gameState.getWinner());
        assertEquals(Optional.of(BLACK), gameState.getResignedColor());
        assertTrue(gameState.isGameOver());
    }

    @Test
    void resignTC171_NonActivePlayerResigns_ActivePlayerWins() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult result = gameState.resign(board, BLACK);

        assertEquals(MoveResult.Status.RESIGNED, result.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());
        assertEquals(Optional.of(WHITE), gameState.getWinner());
        assertEquals(Optional.of(BLACK), gameState.getResignedColor());

        // Resigning does not change whose turn it is.
        assertEquals("Alice", gameState.getActivePlayerName());
    }

    @Test
    void resignTC172_OpponentCannotMate_ResultsInDraw() {
        Board board = new Board(false);

        // White has only a king.
        board.setPiece(new Location(7, 7), new King(WHITE));

        // Black has a king and queen.
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(new Location(1, 1), new Queen(BLACK));

        GameState gameState = new GameState("Alice", "Bob");

        MoveResult result = gameState.resign(board, BLACK);

        assertEquals(MoveResult.Status.RESIGNED, result.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());

        // White cannot possibly checkmate Black with only a king.
        assertEquals(Optional.empty(), gameState.getWinner());
        assertEquals(Optional.of(BLACK), gameState.getResignedColor());
    }

    @Test
    void resignTC173_ResignersMaterialIsIrrelevant() {
        Board board = new Board(false);

        // White has only a king.
        board.setPiece(new Location(7, 7), new King(WHITE));

        // Black has a king and queen.
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(new Location(1, 1), new Queen(BLACK));

        GameState gameState = new GameState("Alice", "Bob");

        MoveResult result = gameState.resign(board, WHITE);

        assertEquals(MoveResult.Status.RESIGNED, result.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());

        // Black has sufficient material to win.
        assertEquals(Optional.of(BLACK), gameState.getWinner());
        assertEquals(Optional.of(WHITE), gameState.getResignedColor());
    }

    @Test
    void resignTC174_PositiveClock_DoesNotRecordTimeout() {
        LongSupplier source = mockTimeSource(0L);
        GameClock clock = new GameClock(1, source);
        GameState gameState = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);

        clock.start();

        // One nanosecond has elapsed: the clock is still positive.
        setTime(source, 1L);

        MoveResult result = gameState.resign(board, WHITE);

        assertEquals(MoveResult.Status.RESIGNED, result.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());
        assertEquals(Optional.of(BLACK), gameState.getWinner());
        assertEquals(Optional.of(WHITE), gameState.getResignedColor());

        EasyMock.verify(source);
    }

    @Test
    void resignTC175_OverdueWhiteClock_OtherPlayerResigns() {
        LongSupplier source = mockTimeSource(0L);
        GameClock clock = new GameClock(1, source);
        GameState gameState = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);

        clock.start();

        // White's clock expires even though Black is the one resigning.
        setTime(source, 60_000_000_000L);

        MoveResult result = gameState.resign(board, BLACK);

        assertEquals(MoveResult.Status.TIMED_OUT, result.getStatus());
        assertEquals(Status.TIMEOUT, gameState.getStatus());
        assertEquals(Optional.of(BLACK), gameState.getWinner());

        // The timeout takes precedence over Black's resignation.
        assertEquals(Optional.empty(), gameState.getResignedColor());

        EasyMock.verify(source);
    }

    @Test
    void resignTC176_RepeatedResignation_DoesNotChangeResult() {
        Board board = new Board(true);
        GameState gameState = new GameState("Alice", "Bob");

        MoveResult firstResult = gameState.resign(board, WHITE);

        assertEquals(MoveResult.Status.RESIGNED, firstResult.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());
        assertEquals(Optional.of(BLACK), gameState.getWinner());
        assertEquals(Optional.of(WHITE), gameState.getResignedColor());

        // Same player attempts to resign again.
        MoveResult secondResult = gameState.resign(board, WHITE);

        assertEquals(MoveResult.Status.ALREADY_OVER, secondResult.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());
        assertEquals(Optional.of(BLACK), gameState.getWinner());
        assertEquals(Optional.of(WHITE), gameState.getResignedColor());

        // The other player also attempts to resign.
        MoveResult thirdResult = gameState.resign(board, BLACK);

        assertEquals(MoveResult.Status.ALREADY_OVER, thirdResult.getStatus());
        assertEquals(Status.RESIGNATION, gameState.getStatus());
        assertEquals(Optional.of(BLACK), gameState.getWinner());
        assertEquals(Optional.of(WHITE), gameState.getResignedColor());
    }
  
    @ParameterizedTest
    @CsvSource({"BARE, true", "WHITE_BISHOP, true", "BLACK_BISHOP, true",
        "WHITE_KNIGHT, true", "BLACK_KNIGHT, true", "SAME_BISHOPS, true",
        "WHITE_ROOK, false", "BLACK_PAWN, false", "TWO_KNIGHTS, false",
        "OPPOSITE_BISHOPS, false", "MIXED_MINORS, false", "START, false",
        "CHECK, false"})
    void evaluatePosition_MatingMaterialPartitions_AdjudicatesBothSides(
            String material, boolean draw) {
        Board board = materialPosition(material);
        GameState state = new GameState("White", "Black");
        Piece[][] before = board.getSnapshot();
        assertTrue(state.hasLegalMove(board, WHITE));
        if (material.equals("CHECK")) {
            assertTrue(board.isKingAttacked(WHITE));
        }
        state.evaluatePosition(board);
        assertEquals(draw ? Status.INSUFFICIENT_MATERIAL : Status.IN_PROGRESS,
                state.getStatus());
        assertEquals(draw, state.isGameOver());
        assertEquals(Optional.empty(), state.getWinner());
        assertEquals("White", state.getActivePlayerName());
        assertTrue(state.getMoveHistory().isEmpty());
        assertBoardUnchanged(before, board.getSnapshot());
    }

    private static Board materialPosition(String material) {
        Board board = new Board(material.equals("START"));
        if (material.equals("START")) {
            return board;
        }
        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));
        switch (material) {
            case "BARE":
                break;
            case "WHITE_BISHOP":
                board.setPiece(new Location(4, 2), new Bishop(WHITE));
                break;
            case "BLACK_BISHOP":
                board.setPiece(new Location(3, 1), new Bishop(BLACK));
                break;
            case "WHITE_KNIGHT":
                board.setPiece(new Location(4, 1), new Knight(WHITE));
                break;
            case "BLACK_KNIGHT":
                board.setPiece(new Location(3, 1), new Knight(BLACK));
                break;
            case "SAME_BISHOPS":
                board.setPiece(new Location(4, 2), new Bishop(WHITE));
                board.setPiece(new Location(5, 3), new Bishop(WHITE));
                board.setPiece(new Location(3, 1), new Bishop(BLACK));
                break;
            case "WHITE_ROOK":
                board.setPiece(new Location(4, 1), new Rook(WHITE));
                break;
            case "BLACK_PAWN":
                board.setPiece(new Location(3, 1), new Pawn(BLACK));
                break;
            case "TWO_KNIGHTS":
                board.setPiece(new Location(4, 1), new Knight(WHITE));
                board.setPiece(new Location(4, 3), new Knight(WHITE));
                break;
            case "OPPOSITE_BISHOPS":
                board.setPiece(new Location(4, 2), new Bishop(WHITE));
                board.setPiece(new Location(3, 2), new Bishop(BLACK));
                break;
            case "MIXED_MINORS":
                board.setPiece(new Location(4, 1), new Knight(WHITE));
                board.setPiece(new Location(3, 1), new Bishop(BLACK));
                break;
            case "CHECK":
                board.setPiece(new Location(4, 4), new Rook(BLACK));
                break;
            default:
                throw new IllegalArgumentException(material);
        }
        return board;
    }

    @ParameterizedTest
    @CsvSource({"CHECKMATE", "STALEMATE", "TIMEOUT", "INSUFFICIENT_MATERIAL"})
    void evaluatePosition_ExistingTerminalResult_PreservesOutcome(Status terminal) {
        LongSupplier source = EasyMock.mock(LongSupplier.class);
        if (terminal == Status.TIMEOUT) {
            EasyMock.expect(source.getAsLong()).andReturn(123L);
            EasyMock.expect(source.getAsLong()).andReturn(60_000_000_123L);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = new Board(false);
        if (terminal == Status.TIMEOUT) {
            board = new Board(true);
            clock.start();
            assertTrue(state.checkTimeout(board));
        } else if (terminal == Status.INSUFFICIENT_MATERIAL) {
            board = materialPosition("BARE");
            state.evaluatePosition(board);
        } else {
            board.setPiece(new Location(0, 0), new King(WHITE));
            board.setPiece(new Location(2, 2), new King(BLACK));
            board.setPiece(terminal == Status.CHECKMATE
                    ? new Location(1, 1) : new Location(1, 2), new Queen(BLACK));
            state.evaluatePosition(board);
        }
        assertEquals(terminal, state.getStatus());
        Optional<PieceColor> winner = terminal == Status.CHECKMATE || terminal == Status.TIMEOUT
                ? Optional.of(BLACK) : Optional.empty();
        assertEquals(winner, state.getWinner());
        Board other = terminal == Status.INSUFFICIENT_MATERIAL
                ? new Board(true) : materialPosition("BARE");
        Piece[][] before = other.getSnapshot();
        state.evaluatePosition(other);
        state.evaluatePosition(other);
        assertEquals(terminal, state.getStatus());
        assertEquals(winner, state.getWinner());
        assertTrue(state.hasLegalMove(other, WHITE));
        Location from = new Location(7, 4);
        Location to = new Location(6, 4);
        assertTrue(state.getLegalDestinations(other, from).isEmpty());
        assertEquals(MoveResult.Status.GAME_OVER, state.makeMove(other, from, to).getStatus());
        assertFalse(state.checkTimeout(other));
        assertTrue(state.getMoveHistory().isEmpty());
        assertBoardUnchanged(before, other.getSnapshot());
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, ROOK, 1", "BLACK, ROOK, 1", "WHITE, PAWN, 0", "BLACK, PAWN, 0",
        "WHITE, BISHOP, 0", "BLACK, BISHOP, 0", "WHITE, KNIGHT, 0", "BLACK, KNIGHT, 0",
        "WHITE, QUEEN, 0", "BLACK, QUEEN, 0", "WHITE, PROMOTE_ROOK, 0",
        "BLACK, PROMOTE_ROOK, 0", "WHITE, EVALUATE, 0", "WHITE, EVALUATE, 1"})
    void makeMove_LastSufficientMaterialRemoved_RecordsTerminalMove(
            PieceColor mover, String scenario, int minutes) {
        if (scenario.equals("EVALUATE")) {
            assertMaterialEvaluationFreezes(minutes);
        } else if (scenario.equals("ROOK") || scenario.equals("PAWN")) {
            assertMaterialCapture(mover, scenario.equals("ROOK"), minutes);
        } else {
            PieceType promotion = scenario.equals("PROMOTE_ROOK")
                    ? PieceType.ROOK : PieceType.valueOf(scenario);
            assertMaterialPromotion(mover, promotion);
        }
    }

    private static void assertMaterialEvaluationFreezes(int minutes) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        if (minutes > 0) {
            EasyMock.expect(source.getAsLong()).andReturn(123L);
            EasyMock.expect(source.getAsLong()).andReturn(7_000_000_123L);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(minutes, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = materialPosition("BARE");
        clock.start();
        state.evaluatePosition(board);
        assertEquals(Status.INSUFFICIENT_MATERIAL, state.getStatus());
        assertEquals(Optional.empty(), state.getWinner());
        assertRemaining(clock, minutes > 0 ? 53L : -1L, minutes > 0 ? 60L : -1L);
        state.evaluatePosition(board);
        assertFalse(state.checkTimeout(board));
        assertTrue(state.getMoveHistory().isEmpty());
        assertRemaining(clock, minutes > 0 ? 53L : -1L, minutes > 0 ? 60L : -1L);
        EasyMock.verify(source);
    }

    private static void assertMaterialCapture(PieceColor mover, boolean rook, int minutes) {
        PieceColor opponent = mover == WHITE ? BLACK : WHITE;
        int row = mover == WHITE ? 0 : 7;
        Location from = new Location(rook ? (mover == WHITE ? 1 : 6) : 4, 6);
        Location to = new Location(rook ? row : 4, 7);
        Board board = new Board(false);
        board.setPiece(from, new King(mover));
        board.setPiece(new Location(row, 0), new King(opponent));
        Piece captured = rook ? new Rook(opponent) : new Pawn(opponent);
        board.setPiece(to, captured);
        // In the pawn case a lone bishop remains after capture.
        if (!rook) {
            board.setPiece(new Location(mover == WHITE ? 5 : 2, 2), new Bishop(mover));
        }
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        if (minutes > 0) {
            EasyMock.expect(source.getAsLong()).andReturn(123L);
            EasyMock.expect(source.getAsLong()).andReturn(2_000_000_123L);
            EasyMock.expect(source.getAsLong()).andReturn(60_000_000_122L);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(minutes, source);
        GameState state = new GameState("White", "Black", clock);
        if (mover == BLACK) {
            assertSuccessfulMove(board, state, 7, 0, 6, 0);
        }
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        clock.start();
        int before = state.getMoveHistory().size();
        MoveResult result = state.makeMove(board, from, to);
        assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
        Move move = result.getMove().orElseThrow();
        assertEquals(Optional.of(captured), move.getCapturedPiece());
        assertEquals(move, state.getMoveHistory().get(before));
        assertEquals(before + 1, state.getMoveHistory().size());
        assertTrue(board.getPiece(from).isEmpty());
        assertEquals(new King(mover), board.getPiece(to).orElseThrow());
        assertEquals(Status.INSUFFICIENT_MATERIAL, state.getStatus());
        assertEquals(Optional.empty(), state.getWinner());
        assertEquals(opponent == WHITE ? "White" : "Black", state.getActivePlayerName());
        assertBookkeeping(state, 0, mover == BLACK ? 2 : 1, Optional.empty());
        for (PieceType type : PieceType.values()) {
            assertEquals(type == captured.getType() ? 1 : 0, state.getCapturedPieceCount(mover, type));
            assertEquals(0, state.getCapturedPieceCount(opponent, type));
        }
        assertFalse(state.hasCastlingRight(mover, true));
        assertFalse(state.hasCastlingRight(mover, false));
        assertEquals(!rook && mover == WHITE, state.hasCastlingRight(opponent, true));
        assertEquals(mover == WHITE, state.hasCastlingRight(opponent, false));
        assertRemaining(clock, minutes == 0 ? -1L : mover == WHITE ? 1L : 60L,
                minutes == 0 ? -1L : mover == BLACK ? 1L : 60L);
        Piece[][] finalBoard = board.getSnapshot();
        assertEquals(MoveResult.Status.GAME_OVER, state.makeMove(board, to, from).getStatus());
        assertFalse(state.checkTimeout(board));
        state.evaluatePosition(board);
        assertEquals(Status.INSUFFICIENT_MATERIAL, state.getStatus());
        assertBoardUnchanged(finalBoard, board.getSnapshot());
        assertEquals(before + 1, state.getMoveHistory().size());
        EasyMock.verify(source);
    }

    private static void assertMaterialPromotion(PieceColor mover, PieceType promotion) {
        Board board = new Board(false);
        board.setPiece(new Location(7, 0), new King(WHITE));
        board.setPiece(new Location(0, 7), new King(BLACK));
        Location from = new Location(mover == WHITE ? 1 : 6, 4);
        Location to = new Location(mover == WHITE ? 0 : 7, 4);
        board.setPiece(from, new Pawn(mover));
        GameState state = new GameState("White", "Black");
        if (mover == BLACK) {
            assertSuccessfulMove(board, state, 7, 0, 6, 0);
        }
        assertEquals(MoveResult.Status.SUCCESS, state.makeMove(board, from, to, promotion).getStatus());
        assertEquals(promotion, board.getPiece(to).orElseThrow().getType());
        assertEquals(mover, board.getPiece(to).orElseThrow().getColor());
        boolean draw = promotion == PieceType.BISHOP || promotion == PieceType.KNIGHT;
        assertEquals(draw ? Status.INSUFFICIENT_MATERIAL : Status.IN_PROGRESS, state.getStatus());
        assertEquals(Optional.empty(), state.getWinner());
        assertBookkeeping(state, 0, mover == BLACK ? 2 : 1, Optional.empty());
        assertEquals(mover == BLACK ? 2 : 1, state.getMoveHistory().size());
    }

    @ParameterizedTest
    @CsvSource({"0, false", "98, false", "99, false", "100, true", "101, true",
        "148, true", "149, true"})
    void canClaimFiftyMoveDraw_CompletedHalfmoves_ReportsEligibility(int count, boolean eligible) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        EasyMock.expect(source.getAsLong()).andReturn(123L);
        EasyMock.replay(source);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = new Board(true);
        MoveCountFixtures.advanceTo(board, state, count);
        clock.start();
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        assertEquals(eligible, state.canClaimFiftyMoveDraw());
        assertEquals(eligible, state.canClaimFiftyMoveDraw());
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(history, state.getMoveHistory());
        assertEquals(count, state.getHalfmoveClock());
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 1", "BLACK, 1", "WHITE, 0", "BLACK, 0", "BLACK, -1",
        "WHITE, -1", "WHITE, -4", "BLACK, -4", "BLACK, -2", "BLACK, -3", "WHITE, -5"})
    void makeMove_MoveCountThreshold_AdjudicatesAfterCommit(PieceColor mover, int remaining) {
        if (remaining == -2 || remaining == -3 || remaining == -5) {
            assertMoveCountPrecedence(remaining);
            return;
        }
        boolean timed = remaining != -4;
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        if (timed) {
            EasyMock.expect(source.getAsLong()).andReturn(123L);
            EasyMock.expect(source.getAsLong()).andReturn(2_000_000_123L);
            EasyMock.expect(source.getAsLong()).andReturn(60_000_000_123L - remaining);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(timed ? 1 : 0, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = new Board(true);
        if (mover == WHITE) {
            assertSuccessfulMove(board, state, 6, 4, 5, 4);
        }
        MoveCountFixtures.advanceTo(board, state, 149);
        assertEquals(mover == WHITE ? "White" : "Black", state.getActivePlayerName());
        assertTrue(state.canClaimFiftyMoveDraw());
        Location[] move = MoveCountFixtures.nextQuietMove(board, state);
        clock.start();
        if (timed && remaining <= 0) {
            assertTimeoutMovePreservesState(board, state, move[0], move[1], null,
                    Optional.of(mover == WHITE ? BLACK : WHITE));
        } else {
            int historySize = state.getMoveHistory().size();
            int fullmove = state.getFullmoveNumber();
            Map<PieceType, Integer> white = state.getPiecesCapturedByWhitePlayer();
            Map<PieceType, Integer> black = state.getPiecesCapturedByBlackPlayer();
            Piece moved = board.getPiece(move[0]).orElseThrow();
            MoveResult result = state.makeMove(board, move[0], move[1]);
            assertEquals(MoveResult.Status.SUCCESS, result.getStatus());
            assertEquals(Status.SEVENTY_FIVE_MOVE_DRAW, state.getStatus());
            assertTrue(state.getWinner().isEmpty());
            assertFalse(state.canClaimFiftyMoveDraw());
            assertEquals(historySize + 1, state.getMoveHistory().size());
            assertEquals(result.getMove().orElseThrow(), state.getMoveHistory().get(historySize));
            assertTrue(board.getPiece(move[0]).isEmpty());
            assertEquals(moved, board.getPiece(move[1]).orElseThrow());
            assertBookkeeping(state, 150, fullmove + (mover == BLACK ? 1 : 0), Optional.empty());
            assertCastlingRights(state, true, true, true, true);
            assertEquals(white, state.getPiecesCapturedByWhitePlayer());
            assertEquals(black, state.getPiecesCapturedByBlackPlayer());
            assertEquals(mover == WHITE ? "Black" : "White", state.getActivePlayerName());
            state.evaluatePosition(board);
            assertFalse(state.checkTimeout(board));
            assertEquals(MoveResult.Status.GAME_OVER,
                    state.makeMove(board, move[1], move[0]).getStatus());
        }
        long activeSeconds = timed ? Math.max(0, remaining) : -1L;
        long otherSeconds = timed ? 60L : -1L;
        assertRemaining(clock, mover == WHITE ? activeSeconds : otherSeconds,
                mover == BLACK ? activeSeconds : otherSeconds);
        EasyMock.verify(source);
    }

    private static void assertMoveCountPrecedence(int scenario) {
        GameState state = new GameState("White", "Black");
        // Seed the existing bookkeeping seam to isolate a defensive threshold position.
        Move quiet = new Move(new Location(7, 6), new Location(5, 5),
                new Knight(WHITE), null, null, MoveType.NORMAL);
        for (int i = 0; i < 149; i++) {
            state.updateCountersAndEnPassant(quiet);
        }
        Board board = new Board(false);
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(new Location(2, 2), new King(WHITE));
        if (scenario == -5) {
            assertSuccessfulMove(board, state, 2, 2, 3, 2);
            assertEquals(Status.INSUFFICIENT_MATERIAL, state.getStatus());
            assertTrue(state.getWinner().isEmpty());
        } else {
            boolean mate = scenario == -2;
            board.setPiece(new Location(2, 1), new Queen(WHITE));
            assertSuccessfulMove(board, state, 2, 1, 1, mate ? 1 : 2);
            assertEquals(mate ? Status.CHECKMATE : Status.STALEMATE, state.getStatus());
            assertEquals(mate ? Optional.of(WHITE) : Optional.empty(), state.getWinner());
        }
        assertEquals(150, state.getHalfmoveClock());
    }

    @ParameterizedTest
    @CsvSource({"PAWN, 100", "PAWN, 149", "CAPTURE, 100", "CAPTURE, 149",
        "PROMOTION, 149", "CASTLE, 149"})
    void makeMove_PawnOrCaptureNearThreshold_ResetsEligibility(String scenario, int count) {
        GameState state = new GameState("White", "Black");
        Board board = new Board(true);
        MoveCountFixtures.advanceTo(board, state, count);
        assertTrue(state.canClaimFiftyMoveDraw());
        PieceColor mover = count % 2 == 0 ? WHITE : BLACK;
        int row = mover == WHITE ? 7 : 0;
        int pawnRow = mover == WHITE ? 6 : 1;
        int step = mover == WHITE ? -1 : 1;
        if (scenario.equals("PAWN")) {
            assertSuccessfulMove(board, state, pawnRow, 4, pawnRow + step, 4);
        } else if (scenario.equals("CAPTURE")) {
            Location[] move = MoveCountFixtures.nextQuietMove(board, state);
            // Defensive fixture: put a capturable enemy pawn on the knight destination.
            board.setPiece(move[1], new Pawn(mover == WHITE ? BLACK : WHITE));
            assertEquals(MoveResult.Status.SUCCESS,
                    state.makeMove(board, move[0], move[1]).getStatus());
        } else if (scenario.equals("PROMOTION")) {
            board = new Board(false);
            board.setPiece(new Location(7, 7), new King(WHITE));
            board.setPiece(new Location(0, 7), new King(BLACK));
            board.setPiece(new Location(6, 0), new Pawn(BLACK));
            assertEquals(MoveResult.Status.SUCCESS, state.makeMove(board,
                    new Location(6, 0), new Location(7, 0), PieceType.QUEEN).getStatus());
        } else {
            // Defensive empty corridor; knight cycles did not consume castling rights.
            board.setPiece(new Location(row, 5), null);
            board.setPiece(new Location(row, 6), null);
            assertSuccessfulMove(board, state, row, 4, row, 6);
        }
        assertEquals(scenario.equals("CASTLE") ? 150 : 0, state.getHalfmoveClock());
        assertFalse(state.canClaimFiftyMoveDraw());
        assertEquals(scenario.equals("CASTLE") ? Status.SEVENTY_FIVE_MOVE_DRAW
                : Status.IN_PROGRESS, state.getStatus());
    }

    @ParameterizedTest
    @CsvSource({"100, 1, IN_PROGRESS", "101, 1, IN_PROGRESS", "100, 0, IN_PROGRESS",
        "101, -1, IN_PROGRESS", "102, 0, IN_PROGRESS", "99, 0, IN_PROGRESS", "99, -1, IN_PROGRESS",
        "99, 1, IN_PROGRESS", "100, -2, IN_PROGRESS", "101, -2, IN_PROGRESS",
        "149, -2, IN_PROGRESS", "100, -2, CHECKMATE", "100, -2, STALEMATE",
        "100, -2, TIMEOUT", "100, -2, COMPLETE", "100, -2, INSUFFICIENT_MATERIAL",
        "100, -2, FIFTY_MOVE_DRAW", "150, -2, SEVENTY_FIVE_MOVE_DRAW"})
    void claimFiftyMoveDraw_DeadlinePartitions_PreservesState(int count, int remaining, Status prior) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        long start = 123L;
        if (remaining >= -1) {
            EasyMock.expect(source.getAsLong()).andReturn(start);
            EasyMock.expect(source.getAsLong()).andReturn(start + 60_000_000_000L - remaining);
            if (remaining > 0) {
                if (count == 99) {
                    EasyMock.expect(source.getAsLong()).andReturn(start + 60_000_000_000L);
                } else {
                    // Test-only restart after all terminal assertions proves ownership.
                    EasyMock.expect(source.getAsLong()).andReturn(start + 90_000_000_000L);
                    EasyMock.expect(source.getAsLong()).andReturn(start + 90_000_000_001L);
                }
            }
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(remaining == -2 ? 0 : 1, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = new Board(true);
        if (count == 100 && remaining == -2 && prior == Status.IN_PROGRESS) {
            assertSuccessfulMove(board, state, 6, 4, 4, 4);
            assertSuccessfulMove(board, state, 1, 3, 3, 3);
            assertSuccessfulMove(board, state, 4, 4, 3, 3);
        }
        MoveCountFixtures.advanceTo(board, state, count);
        if (count == 102) {
            // A live flagging side with a rook; the nonflagging side cannot mate.
            board = new Board(false);
            board.setPiece(new Location(7, 7), new King(WHITE));
            board.setPiece(new Location(0, 0), new King(BLACK));
            board.setPiece(new Location(7, 6), new Rook(WHITE));
        }
        if (prior != Status.IN_PROGRESS) {
            state.setStatus(prior);
        }
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        Map<PieceType, Integer> white = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> black = state.getPiecesCapturedByBlackPlayer();
        int fullmove = state.getFullmoveNumber();
        String active = state.getActivePlayerName();
        clock.start();
        boolean accepted = prior == Status.IN_PROGRESS && count >= 100
                && (remaining > 0 || remaining == -2);
        boolean expired = prior == Status.IN_PROGRESS && (remaining == 0 || remaining == -1);
        assertEquals(accepted, state.claimFiftyMoveDraw(board));
        Status expected = accepted ? Status.FIFTY_MOVE_DRAW : expired ? Status.TIMEOUT : prior;
        assertEquals(expected, state.getStatus());
        assertEquals(active, state.getActivePlayerName());
        assertBoardUnchanged(before, board.getSnapshot());
        assertEquals(history, state.getMoveHistory());
        assertEquals(white, state.getPiecesCapturedByWhitePlayer());
        assertEquals(black, state.getPiecesCapturedByBlackPlayer());
        assertBookkeeping(state, count, fullmove, Optional.empty());
        assertCastlingRights(state, true, true, true, true);
        if (expired) {
            assertEquals(count == 102 ? Optional.empty()
                    : Optional.of(active.equals("White") ? BLACK : WHITE), state.getWinner());
        } else if (accepted) {
            assertTrue(state.getWinner().isEmpty());
        }
        if (state.isGameOver()) {
            assertFalse(state.claimFiftyMoveDraw(board));
            assertFalse(state.canClaimFiftyMoveDraw());
            assertFalse(state.checkTimeout(board));
            assertEquals(expected, state.getStatus());
            assertEquals(MoveResult.Status.GAME_OVER, state.makeMove(board,
                    new Location(6, 4), new Location(5, 4)).getStatus());
        }
        long activeSeconds = remaining == -2 ? -1L : accepted ? 1L : 0L;
        long otherSeconds = remaining == -2 ? -1L : 60L;
        assertRemaining(clock, active.equals("White") ? activeSeconds : otherSeconds,
                active.equals("Black") ? activeSeconds : otherSeconds);
        if (accepted && remaining > 0) {
            clock.start();
            assertRemaining(clock, active.equals("White") ? 0L : 60L,
                    active.equals("Black") ? 0L : 60L);
        }
        EasyMock.verify(source);
    }

}
