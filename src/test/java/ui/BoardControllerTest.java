package ui;

import domain.Board;
import domain.GameClock;
import domain.Location;
import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Rook;
import domain.piece.Queen;
import domain.state.GameState;
import domain.state.Move;
import domain.state.MoveType;
import domain.state.RookMovement;
import domain.state.Status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongSupplier;

import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceColor.BLACK;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardControllerTest {

    @Test
    void handleSquareClick_OrdinaryMove_DoesNotInvokeChooser() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");

        PromotionChooser chooser =
                EasyMock.mock(PromotionChooser.class);

        GameStateListener listener =
                EasyMock.strictMock(GameStateListener.class);

        Location from = new Location(6, 4);
        Location to = new Location(4, 4);

        Move expected = new Move(
                from, to, new Pawn(WHITE),
                null, null, MoveType.NORMAL);

        expectInitialNotifications(listener);
        expectMoveNotifications(listener, gameState, expected);

        EasyMock.replay(chooser, listener);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        controller.addListener(listener);

        controller.handleSquareClick(from);

        assertTrue(controller.getLegalDestinations().contains(to));
        assertTrue(gameState.getMoveHistory().isEmpty());

        controller.handleSquareClick(to);

        assertTrue(board.getPiece(from).isEmpty());
        assertEquals(new Pawn(WHITE),
                board.getPiece(to).orElseThrow());

        assertEquals(List.of(expected), gameState.getMoveHistory());
        assertEquals("Black", gameState.getActivePlayerName());
        assertTrue(controller.getLegalDestinations().isEmpty());

        EasyMock.verify(chooser, listener);
    }

    @Test
    void handleSquareClick_PromotionSelected_AppliesSelectedPiece() {
        Board board = createPromotionBoard();
        // Preserve a live position after the knight underpromotion.
        board.setPiece(new Location(3, 6), new Rook(BLACK));
        GameState gameState = new GameState("White", "Black");

        PromotionChooser chooser =
                EasyMock.mock(PromotionChooser.class);

        GameStateListener listener =
                EasyMock.strictMock(GameStateListener.class);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Move expected = new Move(
                from, to, new Pawn(WHITE),
                null, PieceType.KNIGHT, MoveType.NORMAL);

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.of(PieceType.KNIGHT))
                .once();

        expectInitialNotifications(listener);
        expectMoveNotifications(listener, gameState, expected);

        EasyMock.replay(chooser, listener);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        controller.addListener(listener);

        controller.handleSquareClick(from);

        assertEquals(List.of(to), controller.getLegalDestinations());
        assertTrue(gameState.getMoveHistory().isEmpty());

        controller.handleSquareClick(to);

        assertTrue(board.getPiece(from).isEmpty());

        assertEquals(new Knight(WHITE),
                board.getPiece(to).orElseThrow());

        assertEquals(List.of(expected), gameState.getMoveHistory());
        assertEquals("Black", gameState.getActivePlayerName());

        assertTrue(controller.getLegalDestinations().isEmpty());

        EasyMock.verify(chooser, listener);
    }

    @Test
    void handleSquareClick_PromotionCanceled_PreservesState() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        PromotionChooser chooser =
                EasyMock.mock(PromotionChooser.class);

        GameStateListener listener =
                EasyMock.strictMock(GameStateListener.class);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Piece[][] before = board.getSnapshot();

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.empty())
                .once();

        expectInitialNotifications(listener);

        EasyMock.replay(chooser, listener);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        controller.addListener(listener);

        controller.handleSquareClick(from);
        controller.handleSquareClick(to);

        assertNoMoveRecorded(board, gameState, before);

        // Source selection remains available for another attempt.
        assertEquals(List.of(to), controller.getLegalDestinations());

        EasyMock.verify(chooser, listener);
    }

    @Test
    void handleSquareClick_InvalidPromotionSelection_PreservesState() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        PromotionChooser chooser =
                EasyMock.mock(PromotionChooser.class);

        GameStateListener listener =
                EasyMock.strictMock(GameStateListener.class);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Piece[][] before = board.getSnapshot();

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.of(PieceType.KING))
                .once();

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.of(PieceType.PAWN))
                .once();

        expectInitialNotifications(listener);

        EasyMock.replay(chooser, listener);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        controller.addListener(listener);
        controller.handleSquareClick(from);

        // First invalid choice: king.
        controller.handleSquareClick(to);

        assertNoMoveRecorded(board, gameState, before);
        assertEquals(List.of(to), controller.getLegalDestinations());

        // Second invalid choice: pawn.
        controller.handleSquareClick(to);

        assertNoMoveRecorded(board, gameState, before);
        assertEquals(List.of(to), controller.getLegalDestinations());

        EasyMock.verify(chooser, listener);
    }

    @Test
    void handleSquareClick_IllegalPromotionDestination_DoesNotInvokeChooser() {
        Board board = new Board(false);
        GameState gameState = new GameState("White", "Black");

        Location from = new Location(1, 4);
        Location to = new Location(0, 5);

        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(new Location(0, 4), new Rook(BLACK));

        board.setPiece(from, new Pawn(WHITE));
        board.setPiece(to, new Knight(BLACK));

        Piece[][] before = board.getSnapshot();

        PromotionChooser chooser =
                EasyMock.mock(PromotionChooser.class);

        GameStateListener listener =
                EasyMock.strictMock(GameStateListener.class);

        expectInitialNotifications(listener);

        EasyMock.replay(chooser, listener);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        controller.addListener(listener);

        assertFalse(board.isKingAttacked(WHITE));

        assertTrue(board.getPiece(from).orElseThrow()
                .getPseudoLegalDestinations(board, from)
                .contains(to));

        controller.handleSquareClick(from);

        assertFalse(controller.getLegalDestinations().contains(to));

        controller.handleSquareClick(to);

        assertNoMoveRecorded(board, gameState, before);

        EasyMock.verify(chooser, listener);
    }

    @Test
    void handleSquareClick_TimedPromotion_ClockRunsDuringSelection() {
        Board board = createPromotionBoard();
        // Preserve a live position after the knight underpromotion.
        board.setPiece(new Location(3, 6), new Rook(BLACK));

        LongSupplier timeSource =
                EasyMock.mock(LongSupplier.class);

        PromotionChooser chooser =
                EasyMock.mock(PromotionChooser.class);

        GameClock clock = new GameClock(3, timeSource);
        GameState gameState = new GameState("White", "Black", clock);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        // Clock start.
        EasyMock.expect(timeSource.getAsLong())
                .andReturn(0L).once();

        // Source and destination clicks check the deadline before selection.
        EasyMock.expect(timeSource.getAsLong()).andReturn(0L).times(2);

        // Clock queried while choosing.
        EasyMock.expect(timeSource.getAsLong())
                .andReturn(2_000_000_000L).once();

        // Post-dialog, entry and final deadline checks; one logical clock switch.
        EasyMock.expect(timeSource.getAsLong())
                .andReturn(4_000_000_000L).times(3);

        // Black's remaining time queried after promotion.
        EasyMock.expect(timeSource.getAsLong())
                .andReturn(7_000_000_000L).once();

        EasyMock.expect(chooser.choosePromotion())
                .andAnswer(() -> {
                    assertEquals("White",
                            gameState.getActivePlayerName());

                    assertTrue(gameState.getMoveHistory().isEmpty());

                    assertEquals(new Pawn(WHITE),
                            board.getPiece(from).orElseThrow());

                    assertTrue(board.getPiece(to).isEmpty());

                    assertEquals(178L,
                            clock.getRemainingSeconds(WHITE));

                    assertEquals(180L,
                            clock.getRemainingSeconds(BLACK));

                    return Optional.of(PieceType.KNIGHT);
                })
                .once();

        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectInitialNotifications(listener);
        expectMoveNotifications(listener, gameState, new Move(from, to, new Pawn(WHITE),
                null, PieceType.KNIGHT, MoveType.NORMAL));
        EasyMock.replay(timeSource, chooser, listener);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        controller.addListener(listener);
        clock.start();

        controller.handleSquareClick(from);
        controller.handleSquareClick(to);

        assertEquals(new Knight(WHITE),
                board.getPiece(to).orElseThrow());

        assertEquals(1, gameState.getMoveHistory().size());
        assertEquals("Black", gameState.getActivePlayerName());

        assertEquals(176L, clock.getRemainingSeconds(WHITE));
        assertEquals(177L, clock.getRemainingSeconds(BLACK));

        EasyMock.verify(timeSource, chooser, listener);
    }

    @Test
    void handleSquareClick_TimedCancellation_ClockContinuesRunning() {
        Board board = createPromotionBoard();

        LongSupplier timeSource =
                EasyMock.mock(LongSupplier.class);

        PromotionChooser chooser =
                EasyMock.mock(PromotionChooser.class);

        GameClock clock = new GameClock(3, timeSource);
        GameState gameState = new GameState("White", "Black", clock);

        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Piece[][] before = board.getSnapshot();

        // Clock start.
        EasyMock.expect(timeSource.getAsLong())
                .andReturn(0L).once();

        // Source and destination clicks check the deadline before selection.
        EasyMock.expect(timeSource.getAsLong()).andReturn(0L).times(2);

        // Clock queried during selection.
        EasyMock.expect(timeSource.getAsLong())
                .andReturn(2_000_000_000L).once();

        // Post-dialog deadline check and clock queried after cancellation.
        EasyMock.expect(timeSource.getAsLong())
                .andReturn(5_000_000_000L).times(2);

        EasyMock.expect(chooser.choosePromotion())
                .andAnswer(() -> {
                    assertNoMoveRecorded(board, gameState, before);

                    assertEquals(178L,
                            clock.getRemainingSeconds(WHITE));

                    assertEquals(180L,
                            clock.getRemainingSeconds(BLACK));

                    return Optional.empty();
                })
                .once();

        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectInitialNotifications(listener);
        EasyMock.replay(timeSource, chooser, listener);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        controller.addListener(listener);
        clock.start();

        controller.handleSquareClick(from);
        controller.handleSquareClick(to);

        assertNoMoveRecorded(board, gameState, before);

        assertEquals(Optional.of(from), controller.getSelectedLocation());
        assertEquals(List.of(to),
                controller.getLegalDestinations());

        assertEquals(175L, clock.getRemainingSeconds(WHITE));
        assertEquals(180L, clock.getRemainingSeconds(BLACK));

        EasyMock.verify(timeSource, chooser, listener);
    }

    @Test
    void getLastMove_NewGame_ReturnsEmpty() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");

        BoardController controller = new BoardController(
                board, gameState, Optional::empty);

        assertTrue(controller.getLastMove().isEmpty());
        assertTrue(controller.getSelectedLocation().isEmpty());
    }

    @Test
    void getLastMove_PromotionCanceled_RetainsLastSuccessfulMove() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location whiteFrom = new Location(1, 4);
        Location whiteTo = new Location(0, 4);

        Location blackFrom = new Location(6, 2);
        Location blackTo = new Location(7, 2);

        board.setPiece(blackFrom, new Pawn(BLACK));

        PromotionChooser chooser =
                EasyMock.strictMock(PromotionChooser.class);

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.of(PieceType.KNIGHT))
                .once();

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.empty())
                .once();

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.of(PieceType.ROOK))
                .once();

        EasyMock.replay(chooser);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        // White successfully promotes.
        controller.handleSquareClick(whiteFrom);
        controller.handleSquareClick(whiteTo);

        Move firstMove = controller.getLastMove().orElseThrow();

        assertEquals(whiteFrom, firstMove.getFrom());
        assertEquals(whiteTo, firstMove.getTo());

        assertTrue(controller.getSelectedLocation().isEmpty());

        // Black selects a pawn.
        controller.handleSquareClick(blackFrom);

        assertEquals(Optional.of(blackFrom),
                controller.getSelectedLocation());

        assertEquals(Optional.of(firstMove),
                controller.getLastMove());

        // Black cancels promotion.
        controller.handleSquareClick(blackTo);

        assertEquals(Optional.of(firstMove),
                controller.getLastMove());

        assertEquals(Optional.of(blackFrom),
                controller.getSelectedLocation());

        assertEquals(1, gameState.getMoveHistory().size());
        assertEquals("Black", gameState.getActivePlayerName());

        // Black retries successfully.
        controller.handleSquareClick(blackTo);

        Move secondMove = controller.getLastMove().orElseThrow();

        assertEquals(blackFrom, secondMove.getFrom());
        assertEquals(blackTo, secondMove.getTo());

        assertEquals(PieceType.ROOK,
                secondMove.getPromotion().orElseThrow());

        assertEquals(List.of(firstMove, secondMove),
                gameState.getMoveHistory());

        assertTrue(controller.getSelectedLocation().isEmpty());

        EasyMock.verify(chooser);
    }

    @Test
    void handleSquareClick_RejectedPromotion_RetainsLastMove() {
        Board board = createPromotionBoard();
        GameState gameState = new GameState("White", "Black");

        Location whiteFrom = new Location(1, 4);
        Location whiteTo = new Location(0, 4);

        Location blackFrom = new Location(6, 2);
        Location blackTo = new Location(7, 2);

        board.setPiece(blackFrom, new Pawn(BLACK));

        Move expected = new Move(
                whiteFrom, whiteTo, new Pawn(WHITE),
                null, PieceType.KNIGHT, MoveType.NORMAL);

        PromotionChooser chooser =
                EasyMock.strictMock(PromotionChooser.class);

        GameStateListener listener =
                EasyMock.strictMock(GameStateListener.class);

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.of(PieceType.KNIGHT))
                .once();

        EasyMock.expect(chooser.choosePromotion())
                .andReturn(Optional.of(PieceType.KING))
                .once();

        expectInitialNotifications(listener);
        expectMoveNotifications(listener, gameState, expected);

        EasyMock.replay(chooser, listener);

        BoardController controller =
                new BoardController(board, gameState, chooser);

        controller.addListener(listener);

        // Successful White promotion.
        controller.handleSquareClick(whiteFrom);
        controller.handleSquareClick(whiteTo);

        Piece[][] before = board.getSnapshot();

        // Rejected Black promotion.
        controller.handleSquareClick(blackFrom);
        controller.handleSquareClick(blackTo);

        Piece[][] after = board.getSnapshot();

        for (int row = 0; row < before.length; row++) {
            assertArrayEquals(before[row], after[row]);
        }

        assertEquals(Optional.of(expected),
                controller.getLastMove());

        assertEquals(List.of(expected),
                gameState.getMoveHistory());

        assertEquals("Black", gameState.getActivePlayerName());

        assertEquals(Optional.of(blackFrom),
                controller.getSelectedLocation());

        EasyMock.verify(chooser, listener);
    }

    @Test
    void handleSquareClick_ValidEnPassant_CapturesAdjacentPawn() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");

        assertTrue(gameState.makeMove(board, new Location(6, 4),
                new Location(4, 4)).isSuccess());
        assertTrue(gameState.makeMove(board, new Location(1, 0),
                new Location(2, 0)).isSuccess());
        assertTrue(gameState.makeMove(board, new Location(4, 4),
                new Location(3, 4)).isSuccess());
        assertTrue(gameState.makeMove(board, new Location(1, 3),
                new Location(3, 3)).isSuccess());

        Location from = new Location(3, 4);
        Location to = new Location(2, 3);
        Location capturedLocation = new Location(3, 3);
        Piece pawn = board.getPiece(from).orElseThrow();
        Piece capturedPawn = board.getPiece(capturedLocation).orElseThrow();
        Piece[][] expectedBoard = board.getSnapshot();

        Move expected = new Move(from, to, pawn, capturedPawn,
                null, MoveType.EN_PASSANT, null, capturedLocation);
        List<Move> expectedHistory = new ArrayList<>(gameState.getMoveHistory());
        expectedHistory.add(expected);
        Map<PieceType, Integer> expectedWhiteCaptures =
                new HashMap<>(gameState.getPiecesCapturedByWhitePlayer());
        expectedWhiteCaptures.merge(PieceType.PAWN, 1, Integer::sum);
        Map<PieceType, Integer> expectedBlackCaptures =
                gameState.getPiecesCapturedByBlackPlayer();

        PromotionChooser chooser = EasyMock.mock(PromotionChooser.class);
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectInitialNotifications(listener);
        listener.onTurnChanged("Black");
        EasyMock.expectLastCall().once();
        listener.onMoveMade(expectedHistory, expectedWhiteCaptures, expectedBlackCaptures);
        EasyMock.expectLastCall().once();
        EasyMock.replay(chooser, listener);

        BoardController controller = new BoardController(board, gameState, chooser);
        controller.addListener(listener);
        controller.handleSquareClick(from);

        assertEquals(Optional.of(from), controller.getSelectedLocation());
        assertTrue(board.getPiece(to).isEmpty());
        assertTrue(controller.getLegalDestinations().contains(to));
        assertTrue(controller.isCaptureDestination(to));
        assertEquals(4, gameState.getMoveHistory().size());

        controller.handleSquareClick(to);

        expectedBoard[from.getRow()][from.getCol()] = null;
        expectedBoard[capturedLocation.getRow()][capturedLocation.getCol()] = null;
        expectedBoard[to.getRow()][to.getCol()] = pawn;
        Piece[][] actualBoard = controller.getBoardSnapshot();
        for (int row = 0; row < expectedBoard.length; row++) {
            assertArrayEquals(expectedBoard[row], actualBoard[row]);
        }
        assertSame(pawn, board.getPiece(to).orElseThrow());
        assertEquals(expectedHistory, gameState.getMoveHistory());
        assertEquals(expectedWhiteCaptures, gameState.getPiecesCapturedByWhitePlayer());
        assertEquals(expectedBlackCaptures, gameState.getPiecesCapturedByBlackPlayer());
        assertEquals(Optional.of(expected), controller.getLastMove());
        assertEquals("e5xd6", controller.getLastMove().orElseThrow().toAlgebraicNotation());
        assertEquals("Black", gameState.getActivePlayerName());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        EasyMock.verify(chooser, listener);
    }

    @Test
    void isCaptureDestination_SelectedLegalDestination_ClassifiesCapture() {
        Board board = new Board(false);
        GameState gameState = new GameState("White", "Black");
        Location pawn = new Location(3, 4);
        Location bishop = new Location(3, 2);
        Location target = new Location(2, 3);
        Location quiet = new Location(2, 4);
        Location normalCapture = new Location(2, 5);
        Location illegal = new Location(3, 3);

        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 7), new King(BLACK));
        board.setPiece(pawn, new Pawn(WHITE));
        board.setPiece(bishop, new Bishop(WHITE));
        board.setPiece(normalCapture, new Knight(BLACK));
        board.setPiece(new Location(1, 3), new Pawn(BLACK));

        assertTrue(gameState.makeMove(board, new Location(7, 4),
                new Location(7, 5)).isSuccess());
        assertTrue(gameState.makeMove(board, new Location(1, 3),
                new Location(3, 3)).isSuccess());
        Piece[][] before = board.getSnapshot();
        List<Move> history = gameState.getMoveHistory();

        BoardController controller = new BoardController(board, gameState, Optional::empty);
        assertFalse(controller.isCaptureDestination(normalCapture));

        controller.handleSquareClick(pawn);
        assertTrue(controller.getLegalDestinations().containsAll(
                List.of(target, quiet, normalCapture)));
        assertTrue(controller.isCaptureDestination(target));
        assertTrue(controller.isCaptureDestination(normalCapture));
        assertFalse(controller.isCaptureDestination(quiet));
        assertFalse(controller.getLegalDestinations().contains(illegal));
        assertTrue(board.getPiece(illegal).isPresent());
        assertFalse(controller.isCaptureDestination(illegal));

        controller.handleSquareClick(bishop);
        assertEquals(Optional.of(bishop), controller.getSelectedLocation());
        assertTrue(controller.getLegalDestinations().contains(target));
        assertFalse(controller.isCaptureDestination(target));

        Piece[][] after = controller.getBoardSnapshot();
        for (int row = 0; row < before.length; row++) {
            assertArrayEquals(before[row], after[row]);
        }
        assertEquals(history, gameState.getMoveHistory());
        assertEquals(Optional.of(target), gameState.getEnPassantTarget());
        assertEquals("White", gameState.getActivePlayerName());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6", "WHITE, 7, 2", "BLACK, 0, 6", "BLACK, 0, 2"})
    void handleSquareClick_ValidCastling_MovesKingAndRook(
            PieceColor color, int row, int destinationCol) {
        GameState state = new GameState("White", "Black");
        Board board = createControllerCastleBoard(state, color, row, destinationCol);
        Location from = new Location(row, 4);
        Location to = new Location(row, destinationCol);
        Location rookFrom = new Location(row, destinationCol == 6 ? 7 : 0);
        Location rookTo = new Location(row, (4 + destinationCol) / 2);
        Piece king = board.getPiece(from).orElseThrow();
        Piece rook = board.getPiece(rookFrom).orElseThrow();
        Move expected = new Move(from, to, king, null, null, MoveType.CASTLE,
                new RookMovement(rookFrom, rookTo));
        List<Move> history = new ArrayList<>(state.getMoveHistory());
        history.add(expected);
        Map<PieceType, Integer> whiteCaptures = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> blackCaptures = state.getPiecesCapturedByBlackPlayer();
        Piece[][] expectedBoard = board.getSnapshot();
        PromotionChooser chooser = EasyMock.mock(PromotionChooser.class);
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectCastleInitialNotifications(listener, state);
        listener.onTurnChanged(color == WHITE ? "Black" : "White");
        EasyMock.expectLastCall().once();
        listener.onMoveMade(history, whiteCaptures, blackCaptures);
        EasyMock.expectLastCall().once();
        EasyMock.replay(chooser, listener);
        BoardController controller = new BoardController(board, state, chooser);
        controller.addListener(listener);
        controller.handleSquareClick(from);
        assertEquals(Optional.of(from), controller.getSelectedLocation());
        assertTrue(controller.getLegalDestinations().contains(to));
        assertFalse(controller.isCaptureDestination(to));
        assertEquals(history.size() - 1, state.getMoveHistory().size());
        controller.handleSquareClick(to);

        expectedBoard[row][4] = null;
        expectedBoard[row][rookFrom.getCol()] = null;
        expectedBoard[row][destinationCol] = king;
        expectedBoard[row][rookTo.getCol()] = rook;
        assertCastleControllerSnapshot(expectedBoard, controller);
        assertSame(king, board.getPiece(to).orElseThrow());
        assertSame(rook, board.getPiece(rookTo).orElseThrow());
        assertEquals(history, state.getMoveHistory());
        assertEquals(whiteCaptures, state.getPiecesCapturedByWhitePlayer());
        assertEquals(blackCaptures, state.getPiecesCapturedByBlackPlayer());
        assertEquals(Optional.of(expected), controller.getLastMove());
        assertEquals(from, controller.getLastMove().orElseThrow().getFrom());
        assertEquals(to, controller.getLastMove().orElseThrow().getTo());
        assertEquals(destinationCol == 6 ? "O-O" : "O-O-O",
                controller.getLastMove().orElseThrow().toAlgebraicNotation());
        assertEquals(color == WHITE ? "Black" : "White", state.getActivePlayerName());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        EasyMock.verify(chooser, listener);
    }

    private static Board createControllerCastleBoard(GameState state, PieceColor color,
                                                     int row, int destinationCol) {
        Board board = new Board(false);
        board.setPiece(new Location(row, 4), new King(color));
        board.setPiece(new Location(7 - row, 4), new King(color == WHITE ? BLACK : WHITE));
        board.setPiece(new Location(row, destinationCol == 6 ? 7 : 0), new Rook(color));
        if (color == BLACK) {
            board.setPiece(new Location(6, 1), new Knight(WHITE));
            assertTrue(state.makeMove(board, new Location(6, 1), new Location(4, 0)).isSuccess());
        }
        return board;
    }

    private static void expectCastleInitialNotifications(GameStateListener listener, GameState state) {
        listener.onTurnChanged(state.getActivePlayerName());
        EasyMock.expectLastCall().once();
        listener.onGameStatusChanged(Status.IN_PROGRESS);
        EasyMock.expectLastCall().once();
    }

    private static void assertCastleControllerSnapshot(Piece[][] expected, BoardController controller) {
        Piece[][] actual = controller.getBoardSnapshot();
        for (int row = 0; row < expected.length; row++) {
            assertArrayEquals(expected[row], actual[row]);
        }
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6, 0", "WHITE, 7, 6, 1", "WHITE, 7, 2, 0", "WHITE, 7, 2, 1",
        "BLACK, 0, 6, 0", "BLACK, 0, 6, 1", "BLACK, 0, 2, 0", "BLACK, 0, 2, 1"})
    void handleSquareClick_IllegalCastling_PreservesState(
            PieceColor color, int row, int destinationCol, int attacked) {
        GameState state = new GameState("White", "Black");
        Board board = createControllerCastleBoard(state, color, row, destinationCol);
        int transitCol = (4 + destinationCol) / 2;
        Location obstruction = new Location(attacked == 1 ? 3 : row, transitCol);
        Piece blocker = attacked == 1 ? new Rook(color == WHITE ? BLACK : WHITE)
                : new Knight(color);
        board.setPiece(obstruction, blocker);
        Location from = new Location(row, 4);
        Location to = new Location(row, destinationCol);
        Piece[][] before = board.getSnapshot();
        List<Move> history = state.getMoveHistory();
        String active = state.getActivePlayerName();
        int halfmove = state.getHalfmoveClock();
        int fullmove = state.getFullmoveNumber();
        Map<PieceType, Integer> whiteCaptures = state.getPiecesCapturedByWhitePlayer();
        Map<PieceType, Integer> blackCaptures = state.getPiecesCapturedByBlackPlayer();
        PromotionChooser chooser = EasyMock.mock(PromotionChooser.class);
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectCastleInitialNotifications(listener, state);
        EasyMock.replay(chooser, listener);
        BoardController controller = new BoardController(board, state, chooser);
        controller.addListener(listener);
        controller.handleSquareClick(from);
        assertFalse(controller.getLegalDestinations().contains(to));
        assertFalse(controller.isCaptureDestination(to));
        controller.handleSquareClick(to);
        assertCastleControllerSnapshot(before, controller);
        assertEquals(history, state.getMoveHistory());
        assertEquals(active, state.getActivePlayerName());
        assertEquals(halfmove, state.getHalfmoveClock());
        assertEquals(fullmove, state.getFullmoveNumber());
        assertTrue(state.getEnPassantTarget().isEmpty());
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertEquals(whiteCaptures, state.getPiecesCapturedByWhitePlayer());
        assertEquals(blackCaptures, state.getPiecesCapturedByBlackPlayer());
        EasyMock.verify(chooser, listener);

        // Restore only the fixture obstruction; the same castle must become legal.
        board.setPiece(obstruction, null);
        assertTrue(state.getLegalDestinations(board, from).contains(to));
    }

    private void assertNoMoveRecorded(
            Board board, GameState gameState,
            Piece[][] before) {

        Piece[][] after = board.getSnapshot();

        for (int row = 0; row < before.length; row++) {
            assertArrayEquals(before[row], after[row]);
        }

        assertTrue(gameState.getMoveHistory().isEmpty());
        assertEquals("White", gameState.getActivePlayerName());
        assertEquals(Status.IN_PROGRESS, gameState.getStatus());

        assertEquals(0, gameState.getHalfmoveClock());
        assertEquals(1, gameState.getFullmoveNumber());
        assertTrue(gameState.getEnPassantTarget().isEmpty());

        for (PieceType type : PieceType.values()) {
            assertEquals(0,
                    gameState.getCapturedPieceCount(WHITE, type));

            assertEquals(0,
                    gameState.getCapturedPieceCount(BLACK, type));
        }
    }

    private Board createPromotionBoard() {
        Board board = new Board(false);

        board.setPiece(new Location(5, 0), new King(WHITE));
        board.setPiece(new Location(0, 7), new King(BLACK));
        board.setPiece(new Location(1, 4), new Pawn(WHITE));

        return board;
    }

    private void expectInitialNotifications(
            GameStateListener listener) {
        listener.onTurnChanged("White");
        EasyMock.expectLastCall().once();

        listener.onGameStatusChanged(Status.IN_PROGRESS);
        EasyMock.expectLastCall().once();
    }

    private void expectMoveNotifications(
            GameStateListener listener,
            GameState gameState, Move move) {

        listener.onTurnChanged("Black");
        EasyMock.expectLastCall().once();

        listener.onMoveMade(
                List.of(move),
                gameState.getPiecesCapturedByWhitePlayer(),
                gameState.getPiecesCapturedByBlackPlayer());

        EasyMock.expectLastCall().once();
    }

    @ParameterizedTest
    @CsvSource({"0", "1"})
    void checkTimeout_PositiveOrUntimed_PreservesSelection(int minutes) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        if (minutes > 0) {
            EasyMock.expect(source.getAsLong()).andReturn(0L);
            EasyMock.expect(source.getAsLong()).andReturn(59_999_999_999L);
        }
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectInitialNotifications(listener);
        EasyMock.replay(source, listener);
        GameClock clock = new GameClock(minutes, source);
        GameState state = new GameState("White", "Black", clock);
        BoardController controller = new BoardController(new Board(true), state);
        Location from = new Location(6, 4);
        controller.addListener(listener);
        // Select before starting the clock, so this remains valid after click checks are added.
        controller.handleSquareClick(from);
        List<Location> destinations = List.copyOf(controller.getLegalDestinations());
        clock.start();
        assertFalse(controller.checkTimeout());
        assertEquals(Optional.of(from), controller.getSelectedLocation());
        assertEquals(destinations, controller.getLegalDestinations());
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertTrue(controller.getLastMove().isEmpty());
        EasyMock.verify(source, listener);
    }

    @Test
    void checkTimeout_AfterCapture_ClearsSelectionAndNotifiesOnce() {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        EasyMock.expect(source.getAsLong()).andReturn(0L);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_000L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = new Board(false);
        board.setPiece(new Location(7, 4), new King(WHITE));
        board.setPiece(new Location(0, 4), new King(BLACK));
        board.setPiece(new Location(6, 0), new Rook(WHITE));
        board.setPiece(new Location(4, 0), new Knight(BLACK));
        assertTrue(state.makeMove(board, new Location(6, 0), new Location(4, 0)).isSuccess());
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectCastleInitialNotifications(listener, state);
        listener.onGameStatusChanged(Status.TIMEOUT);
        EasyMock.expectLastCall().once();
        GameStateListener late = EasyMock.strictMock(GameStateListener.class);
        late.onTurnChanged("Black");
        EasyMock.expectLastCall().once();
        late.onGameStatusChanged(Status.TIMEOUT);
        EasyMock.expectLastCall().once();
        EasyMock.replay(source, listener, late);
        BoardController controller = new BoardController(board, state);
        controller.addListener(listener);
        controller.handleSquareClick(new Location(0, 4));
        assertFalse(controller.getLegalDestinations().isEmpty());
        List<Move> history = List.copyOf(state.getMoveHistory());
        Map<PieceType, Integer> captures = state.getPiecesCapturedByWhitePlayer();
        Piece[][] before = board.getSnapshot();
        clock.start();
        assertTrue(controller.checkTimeout());
        assertFalse(controller.checkTimeout());
        controller.addListener(late);
        assertEquals(Optional.of(WHITE), controller.getWinner());
        assertEquals(Status.TIMEOUT, state.getStatus());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        assertEquals(Optional.of(history.get(0)), controller.getLastMove());
        assertEquals(history, state.getMoveHistory());
        assertEquals(captures, state.getPiecesCapturedByWhitePlayer());
        assertEquals("Black", state.getActivePlayerName());
        assertCastleControllerSnapshot(before, controller);
        EasyMock.verify(source, listener, late);
    }

    @ParameterizedTest
    @CsvSource({"0", "1", "2"})
    void handleSquareClick_DeadlineReached_RejectsAndNotifiesOnce(int scenario) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        EasyMock.expect(source.getAsLong()).andReturn(0L);
        if (scenario != 0) {
            EasyMock.expect(source.getAsLong()).andReturn(0L);
        }
        if (scenario == 2) {
            // Controller click guard and domain entry are positive; final commit is not.
            EasyMock.expect(source.getAsLong()).andReturn(59_999_999_999L).times(2);
        }
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_000L);
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectInitialNotifications(listener);
        listener.onGameStatusChanged(Status.TIMEOUT);
        EasyMock.expectLastCall().once();
        PromotionChooser chooser = EasyMock.mock(PromotionChooser.class);
        EasyMock.replay(source, listener, chooser);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = scenario == 1 ? createPromotionBoard() : new Board(true);
        BoardController controller = new BoardController(board, state, chooser);
        Location from = scenario == 1 ? new Location(1, 4) : new Location(6, 4);
        Location to = scenario == 1 ? new Location(0, 4) : new Location(4, 4);
        Piece[][] before = board.getSnapshot();
        controller.addListener(listener);
        clock.start();
        controller.handleSquareClick(from);
        if (scenario != 0) {
            controller.handleSquareClick(to);
        }
        assertEquals(Status.TIMEOUT, state.getStatus());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        assertTrue(state.getMoveHistory().isEmpty());
        assertCastleControllerSnapshot(before, controller);
        assertFalse(controller.checkTimeout());
        controller.handleSquareClick(from);
        EasyMock.verify(source, listener, chooser);
    }

    @ParameterizedTest
    @CsvSource({"CHECKMATE", "STALEMATE"})
    void handleSquareClick_TerminalMove_NotifiesAfterRecording(Status terminal) {
        Board board = new Board(false);
        Location from = new Location(2, 1);
        Location to = terminal == Status.CHECKMATE ? new Location(1, 1) : new Location(1, 2);
        board.setPiece(new Location(0, 0), new King(BLACK));
        board.setPiece(new Location(2, 2), new King(WHITE));
        Piece queen = new Queen(WHITE);
        board.setPiece(from, queen);
        GameState state = new GameState("White", "Black");
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        expectInitialNotifications(listener);
        expectMoveNotifications(listener, state, new Move(from, to, queen, null, null, MoveType.NORMAL));
        listener.onGameStatusChanged(terminal);
        EasyMock.expectLastCall().once();
        EasyMock.replay(listener);
        BoardController controller = new BoardController(board, state);
        controller.addListener(listener);
        controller.handleSquareClick(from);
        controller.handleSquareClick(to);
        assertEquals(terminal, state.getStatus());
        assertEquals(1, state.getMoveHistory().size());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        controller.handleSquareClick(to);
        assertFalse(controller.checkTimeout());
        EasyMock.verify(listener);
    }

    @ParameterizedTest
    @CsvSource({"false, false", "false, true", "true, false", "true, true"})
    void handleSquareClick_PromotionExpires_RejectsChoiceOrCancel(boolean nested, boolean cancel) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        EasyMock.expect(source.getAsLong()).andReturn(0L).times(3);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_000L);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = createPromotionBoard();
        Piece[][] before = board.getSnapshot();
        PromotionChooser chooser = EasyMock.mock(PromotionChooser.class);
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        BoardController controller = new BoardController(board, state, chooser);
        expectInitialNotifications(listener);
        listener.onGameStatusChanged(Status.TIMEOUT);
        EasyMock.expectLastCall().once();
        EasyMock.expect(chooser.choosePromotion()).andAnswer(() -> {
            if (nested) {
                assertTrue(controller.checkTimeout());
                assertTrue(controller.getSelectedLocation().isEmpty());
            }
            return cancel ? Optional.empty() : Optional.of(PieceType.QUEEN);
        });
        EasyMock.replay(source, chooser, listener);
        controller.addListener(listener);
        clock.start();
        controller.handleSquareClick(new Location(1, 4));
        controller.handleSquareClick(new Location(0, 4));
        assertEquals(Status.TIMEOUT, state.getStatus());
        assertEquals(Optional.empty(), controller.getWinner());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        assertTrue(state.getMoveHistory().isEmpty());
        assertEquals("White", state.getActivePlayerName());
        assertCastleControllerSnapshot(before, controller);
        assertFalse(controller.checkTimeout());
        EasyMock.verify(source, chooser, listener);
    }

    @Test
    void handleSquareClick_MaterialDraw_NotifiesAfterFinalCapture() {
        Board board = new Board(false);
        Location from = new Location(1, 6);
        Location to = new Location(0, 7);
        King king = new King(WHITE);
        Rook rook = new Rook(BLACK);
        board.setPiece(from, king);
        board.setPiece(to, rook);
        board.setPiece(new Location(0, 0), new King(BLACK));
        GameState state = new GameState("White", "Black");
        Move move = new Move(from, to, king, rook, null, MoveType.NORMAL);
        Map<PieceType, Integer> captures = new HashMap<>(state.getPiecesCapturedByWhitePlayer());
        captures.put(PieceType.ROOK, 1);
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        GameStateListener late = EasyMock.strictMock(GameStateListener.class);
        expectInitialNotifications(listener);
        listener.onTurnChanged("Black");
        EasyMock.expectLastCall().once();
        listener.onMoveMade(List.of(move), captures, state.getPiecesCapturedByBlackPlayer());
        EasyMock.expectLastCall().once();
        listener.onGameStatusChanged(Status.INSUFFICIENT_MATERIAL);
        EasyMock.expectLastCall().once();
        late.onTurnChanged("Black");
        EasyMock.expectLastCall().once();
        late.onGameStatusChanged(Status.INSUFFICIENT_MATERIAL);
        EasyMock.expectLastCall().once();
        EasyMock.replay(listener, late);
        BoardController controller = new BoardController(board, state);
        controller.addListener(listener);
        controller.handleSquareClick(from);
        assertTrue(controller.isCaptureDestination(to));
        controller.handleSquareClick(to);
        assertEquals(Status.INSUFFICIENT_MATERIAL, state.getStatus());
        assertEquals(Optional.empty(), controller.getWinner());
        assertEquals(Optional.of(move), controller.getLastMove());
        assertEquals(List.of(move), state.getMoveHistory());
        assertEquals(captures, state.getPiecesCapturedByWhitePlayer());
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        Piece[][] before = controller.getBoardSnapshot();
        controller.handleSquareClick(new Location(0, 0));
        controller.handleSquareClick(new Location(1, 0));
        assertFalse(controller.checkTimeout());
        assertCastleControllerSnapshot(before, controller);
        assertEquals(Optional.of(move), controller.getLastMove());
        assertTrue(controller.getSelectedLocation().isEmpty());
        controller.addListener(late);
        EasyMock.verify(listener, late);
    }

    @Test
    void handleSquareClick_SelectedPieceRemoved_DoesNotMove() {
        Board board = new Board(true);
        GameState gameState = new GameState("White", "Black");
        BoardController controller =
                new BoardController(board, gameState, () -> Optional.empty());
        Location from = new Location(6, 4);

        controller.handleSquareClick(from);
        board.setPiece(from, null);
        controller.handleSquareClick(new Location(5, 4));

        assertTrue(gameState.getMoveHistory().isEmpty());
        assertEquals(Optional.of(from), controller.getSelectedLocation());
    }

    @ParameterizedTest
    @CsvSource({"100, 1", "99, 1", "100, 0", "99, 0"})
    void claimFiftyMoveDraw_StatusOnlyTransition_NotifiesOnce(int count, int remaining) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        EasyMock.expect(source.getAsLong()).andReturn(123L);
        EasyMock.expect(source.getAsLong()).andReturn(123L);
        EasyMock.expect(source.getAsLong()).andReturn(60_000_000_123L - remaining);
        EasyMock.replay(source);
        GameClock clock = new GameClock(1, source);
        GameState state = new GameState("White", "Black", clock);
        Board board = new Board(true);
        domain.state.MoveCountFixtures.advanceTo(board, state, count);
        BoardController controller = new BoardController(board, state);
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        listener.onTurnChanged(state.getActivePlayerName());
        listener.onGameStatusChanged(Status.IN_PROGRESS);
        Status expected = remaining == 0 ? Status.TIMEOUT
                : count >= 100 ? Status.FIFTY_MOVE_DRAW : Status.IN_PROGRESS;
        if (expected != Status.IN_PROGRESS) {
            listener.onGameStatusChanged(expected);
        }
        EasyMock.replay(listener);
        controller.addListener(listener);
        clock.start();
        Location[] next = domain.state.MoveCountFixtures.nextQuietMove(board, state);
        controller.handleSquareClick(next[0]);
        assertEquals(Optional.of(next[0]), controller.getSelectedLocation());
        Optional<Move> last = controller.getLastMove();
        assertEquals(count >= 100, controller.canClaimFiftyMoveDraw());
        assertEquals(expected == Status.FIFTY_MOVE_DRAW, controller.claimFiftyMoveDraw());
        assertEquals(expected, state.getStatus());
        assertEquals(last, controller.getLastMove());
        if (expected != Status.IN_PROGRESS) {
            assertTrue(controller.getSelectedLocation().isEmpty());
            assertTrue(controller.getLegalDestinations().isEmpty());
            assertFalse(controller.claimFiftyMoveDraw());
            assertFalse(controller.canClaimFiftyMoveDraw());
            assertFalse(controller.checkTimeout());
        } else {
            assertEquals(Optional.of(next[0]), controller.getSelectedLocation());
        }
        EasyMock.verify(source, listener);
    }

    @ParameterizedTest
    @CsvSource({"true", "false"})
    void handleSquareClick_NullLocation_PreservesSelection(boolean selected) {
        Board board = new Board(true);
        GameState state = new GameState("White", "Black");
        BoardController controller = new BoardController(board, state);
        Location pawn = new Location(6, 4);
        if (selected) {
            controller.handleSquareClick(pawn);
        }
        Optional<Location> before = controller.getSelectedLocation();
        List<Location> destinations = List.copyOf(controller.getLegalDestinations());
        Piece[][] snapshot = board.getSnapshot();
        controller.handleSquareClick(null);
        assertEquals(before, controller.getSelectedLocation());
        assertEquals(destinations, controller.getLegalDestinations());
        assertNoMoveRecorded(board, state, snapshot);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 4, 0", "WHITE, 1, 0", "WHITE, 7, 0",
                "BLACK, 4, 0", "BLACK, 6, 0", "BLACK, 0, 0"})
    void handleSquareClick_UnselectableSquare_ClearsSelection(PieceColor color, int row, int col) {
        Board board = new Board(true);
        GameState state = new GameState("White", "Black");
        if (color == BLACK) {
            assertTrue(state.makeMove(board, new Location(6, 4), new Location(4, 4)).isSuccess());
        }
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        listener.onTurnChanged(state.getActivePlayerName());
        listener.onGameStatusChanged(Status.IN_PROGRESS);
        EasyMock.replay(listener);
        BoardController controller = new BoardController(board, state);
        controller.addListener(listener);
        Piece[][] snapshot = board.getSnapshot();
        List<Move> history = List.copyOf(state.getMoveHistory());
        Location invalid = new Location(row, col);
        controller.handleSquareClick(invalid);
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        Location pawn = new Location(color == WHITE ? 6 : 1, 4);
        controller.handleSquareClick(pawn);
        assertEquals(Optional.of(pawn), controller.getSelectedLocation());
        controller.handleSquareClick(invalid);
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        assertEquals(color, state.getActiveColor());
        assertEquals(history, state.getMoveHistory());
        assertCastleControllerSnapshot(snapshot, controller);
        EasyMock.verify(listener);
    }

    @ParameterizedTest
    @CsvSource({"WHITE", "BLACK"})
    void handleSquareClick_RepeatedSource_DeselectsWithoutMoving(PieceColor color) {
        Board board = new Board(true);
        GameState state = new GameState("White", "Black");
        if (color == BLACK) {
            assertTrue(state.makeMove(board, new Location(6, 4), new Location(4, 4)).isSuccess());
        }
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        listener.onTurnChanged(state.getActivePlayerName());
        listener.onGameStatusChanged(Status.IN_PROGRESS);
        EasyMock.replay(listener);
        BoardController controller = new BoardController(board, state);
        controller.addListener(listener);
        Piece[][] snapshot = board.getSnapshot();
        List<Move> history = List.copyOf(state.getMoveHistory());
        Location pawn = new Location(color == WHITE ? 6 : 1, 0);
        Location knight = new Location(color == WHITE ? 7 : 0, 1);
        controller.handleSquareClick(pawn);
        assertEquals(Optional.of(pawn), controller.getSelectedLocation());
        controller.handleSquareClick(knight);
        assertEquals(Optional.of(knight), controller.getSelectedLocation());
        assertEquals(2, controller.getLegalDestinations().size());
        controller.handleSquareClick(knight);
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        assertEquals(history, state.getMoveHistory());
        assertEquals(color, state.getActiveColor());
        assertCastleControllerSnapshot(snapshot, controller);
        EasyMock.verify(listener);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, false", "BLACK, false", "WHITE, true", "BLACK, true"})
    void resign_TerminalGame_DoesNotRepeatNotification(PieceColor color, boolean agreedDraw) {
        Board board = new Board(true);
        GameState state = new GameState("White", "Black");
        if (color == BLACK) {
            assertTrue(state.makeMove(board, new Location(6, 4), new Location(4, 4)).isSuccess());
        }
        GameStateListener listener = EasyMock.strictMock(GameStateListener.class);
        listener.onTurnChanged(state.getActivePlayerName());
        listener.onGameStatusChanged(Status.IN_PROGRESS);
        Status expected = agreedDraw ? Status.DRAW_AGREEMENT : Status.RESIGNATION;
        listener.onGameStatusChanged(expected);
        EasyMock.replay(listener);
        BoardController controller = new BoardController(board, state);
        controller.addListener(listener);
        Piece[][] snapshot = board.getSnapshot();
        List<Move> history = List.copyOf(state.getMoveHistory());
        controller.handleSquareClick(new Location(color == WHITE ? 6 : 1, 0));
        if (agreedDraw) {
            assertTrue(controller.offerDraw(offerer -> true));
        } else {
            controller.resign();
        }
        assertEquals(expected, state.getStatus());
        Optional<PieceColor> winner = state.getWinner();
        controller.resign();
        assertEquals(expected, state.getStatus());
        assertEquals(winner, state.getWinner());
        assertEquals(agreedDraw ? Optional.empty() : Optional.of(color), state.getResignedColor());
        assertEquals(agreedDraw ? Optional.empty() : Optional.of(color == WHITE ? BLACK : WHITE),
                winner);
        assertTrue(controller.getSelectedLocation().isEmpty());
        assertTrue(controller.getLegalDestinations().isEmpty());
        assertEquals(history, state.getMoveHistory());
        assertEquals(color, state.getActiveColor());
        assertCastleControllerSnapshot(snapshot, controller);
        EasyMock.verify(listener);
    }

}
