package ui;

import domain.Board;
import domain.Location;
import domain.TimeControl;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.state.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import domain.state.GameState;
import java.util.Arrays;
import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.assertFalse;
import domain.GameClock;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.strictMock;
import static org.easymock.EasyMock.verify;
import domain.piece.King;
import domain.piece.Pawn;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import domain.locale.I18n;
import java.util.Locale;
import javax.swing.JLabel;

class NewGameSessionTest {
    private static final long SECOND = 1_000_000_000L;

    @ParameterizedTest
    @CsvSource({"UNTIMED, -1", "BLITZ_3_MIN, 180", "RAPID_10_MIN, 600",
        "CLASSICAL_60_MIN, 3600"})
    void createSession_AllPresets_CreatesIndependentInitialState(TimeControl preset, int seconds) {
        SwingTestSupport.onEventThread(() -> {
            AtomicLong time = new AtomicLong(123L);
            AtomicInteger samples = new AtomicInteger();
            LongSupplier source = () -> {
                samples.incrementAndGet();
                return time.get();
            };
            Main.Session old = Main.createSession("Alice", "Bob", preset, source);
            time.addAndGet(2 * SECOND);
            Main.Session fresh = Main.createSession("Cara", "Dan", preset, source);
            assertTrue(old.board != fresh.board);
            assertTrue(old.state != fresh.state);
            assertTrue(old.clock != fresh.clock);
            assertTrue(old.controller != fresh.controller);
            assertTrue(old.statsView != fresh.statsView);
            assertTrue(old.boardView != fresh.boardView);
            assertEquals("Cara", fresh.state.getActivePlayerName());
            assertEquals(PieceColor.WHITE, fresh.state.getActiveColor());
            assertEquals(Status.IN_PROGRESS, fresh.state.getStatus());
            assertInitialBoard(fresh.board);
            assertEquals((long) seconds, fresh.clock.getRemainingSeconds(PieceColor.WHITE));
            assertEquals((long) seconds, fresh.clock.getRemainingSeconds(PieceColor.BLACK));
            assertEquals(seconds < 0 ? -1L : seconds - 2L,
                    old.clock.getRemainingSeconds(PieceColor.WHITE));
            time.addAndGet(SECOND);
            assertEquals(seconds < 0 ? -1L : seconds - 1L,
                    fresh.clock.getRemainingSeconds(PieceColor.WHITE));
            assertEquals((long) seconds, fresh.clock.getRemainingSeconds(PieceColor.BLACK));
            if (seconds < 0) {
                assertEquals(0, samples.get());
            }
            old.clock.pause();
            fresh.clock.pause();
            return null;
        });
    }

    private static void assertInitialBoard(Board board) {
        PieceType[] back = {PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP,
            PieceType.QUEEN, PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK};
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Optional<Piece> piece = board.getPiece(new Location(row, col));
                if (row >= 2 && row <= 5) {
                    assertTrue(piece.isEmpty());
                } else {
                    assertEquals(row < 2 ? PieceColor.BLACK : PieceColor.WHITE,
                            piece.orElseThrow().getColor());
                    assertEquals(row == 1 || row == 6 ? PieceType.PAWN : back[col],
                            piece.orElseThrow().getType());
                }
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"DRAW_AGREEMENT", "RESIGNATION"})
    void createSession_DirtyPreviousGame_ResetsAllChessState(Status result) {
        SwingTestSupport.onEventThread(() -> {
            AtomicLong time = new AtomicLong(123L);
            Main.Session old = Main.createSession("Alice", "Bob", TimeControl.BLITZ_3_MIN,
                    time::get);
            play(old.controller, "e2e4 d7d5 e4d5 g8f6 e1e2 a7a5");
            assertEquals(6, old.state.getMoveHistory().size());
            assertEquals(1, old.state.getCapturedPieceCount(PieceColor.WHITE, PieceType.PAWN));
            assertEquals(Optional.of(square("a6")), old.state.getEnPassantTarget());
            assertEquals(4, old.state.getFullmoveNumber());
            if (result == Status.RESIGNATION) {
                play(old.controller, "g1f3");
                assertEquals(1, old.state.getHalfmoveClock());
                assertTrue(old.state.getEnPassantTarget().isEmpty());
            }
            int oldMoves = old.state.getMoveHistory().size();
            if (result == Status.DRAW_AGREEMENT) {
                assertTrue(old.controller.offerDraw(color -> true));
            } else {
                old.controller.resign();
            }
            assertEquals(result, old.state.getStatus());
            Piece[][] oldBoard = old.board.getSnapshot();
            Main.Session fresh = Main.createSession("Alice", "Bob", TimeControl.BLITZ_3_MIN,
                    time::get);
            assertInitialBoard(fresh.board);
            assertEquals(Status.IN_PROGRESS, fresh.state.getStatus());
            assertEquals(PieceColor.WHITE, fresh.state.getActiveColor());
            assertTrue(fresh.state.getWinner().isEmpty());
            assertTrue(fresh.state.getResignedColor().isEmpty());
            assertTrue(fresh.state.getMoveHistory().isEmpty());
            assertEquals(0, fresh.state.getHalfmoveClock());
            assertEquals(1, fresh.state.getFullmoveNumber());
            assertTrue(fresh.state.getEnPassantTarget().isEmpty());
            for (PieceColor color : PieceColor.values()) {
                for (PieceType type : PieceType.values()) {
                    assertEquals(0, fresh.state.getCapturedPieceCount(color, type));
                }
            }
            assertFalse(fresh.state.isGameOver());
            // Defensive board fixture: expose all four initial castling rights via legal moves.
            clearCastlingPaths(fresh.board);
            assertCastles(fresh.state, fresh.board, "e1", "c1", "g1");
            assertTrue(fresh.state.makeMove(fresh.board, square("e1"), square("f1")).isSuccess());
            assertCastles(fresh.state, fresh.board, "e8", "c8", "g8");
            assertEquals(result, old.state.getStatus());
            assertEquals(oldMoves, old.state.getMoveHistory().size());
            assertTrue(Arrays.deepEquals(oldBoard, old.board.getSnapshot()));
            fresh.clock.pause();
            return null;
        });
    }

    private static void play(BoardController controller, String moves) {
        for (String move : moves.split(" ")) {
            controller.handleSquareClick(square(move.substring(0, 2)));
            controller.handleSquareClick(square(move.substring(2)));
        }
    }

    private static void clearCastlingPaths(Board board) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Location square = new Location(row, col);
                Optional<Piece> piece = board.getPiece(square);
                if (piece.isPresent() && piece.get().getType() != PieceType.KING
                        && piece.get().getType() != PieceType.ROOK) {
                    board.setPiece(square, null);
                }
            }
        }
    }

    private static void assertCastles(GameState state, Board board,
                                      String king, String queenside, String kingside) {
        assertTrue(state.getLegalDestinations(board, square(king)).contains(square(queenside)));
        assertTrue(state.getLegalDestinations(board, square(king)).contains(square(kingside)));
    }

    @ParameterizedTest
    @CsvSource({"true, false", "true, true", "false, false", "false, true"})
    void disposeSession_LiveOrTerminal_StopsClockAndCallbacks(boolean timed, boolean terminal) {
        SwingTestSupport.onEventThread(() -> {
            LongSupplier time = strictMock(LongSupplier.class);
            if (timed) {
                expect(time.getAsLong()).andReturn(123L);
                expect(time.getAsLong()).andReturn(123L + 2 * SECOND);
            }
            replay(time);
            Board board = new Board(true);
            GameClock clock = new GameClock(timed ? 3 : 0, time);
            GameState state = new GameState("Alice", "Bob", clock);
            BoardController controller = new BoardController(board, state);
            GameStatsView view = new GameStatsView("Alice", "Bob", clock, controller);
            controller.addListener(view);
            try {
                clock.start();
                view.startClockUpdates();
                assertEquals(timed, view.isClockUpdatesRunning());
                if (terminal) {
                    assertTrue(controller.offerDraw(color -> true));
                }
                view.disposeSession();
                view.disposeSession();
                view.startClockUpdates();
                view.refreshClocks();
                assertFalse(view.isClockUpdatesRunning());
                assertEquals(timed ? 178L : -1L, clock.getRemainingSeconds(PieceColor.WHITE));
                assertEquals(timed ? 180L : -1L, clock.getRemainingSeconds(PieceColor.BLACK));
                assertEquals(terminal ? Status.DRAW_AGREEMENT : Status.IN_PROGRESS,
                        state.getStatus());
                verify(time);
            } finally {
                view.stopClockUpdates();
            }
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({"DIRECT", "DRAW", "PROMOTION", "VIEW", "EXPIRED"})
    void deactivate_StaleControllerActions_AreIgnored(String scenario) {
        SwingTestSupport.onEventThread(() -> {
            LongSupplier time = strictMock(LongSupplier.class);
            boolean timed = scenario.equals("EXPIRED");
            if (timed) {
                expect(time.getAsLong()).andReturn(123L).times(2);
                expect(time.getAsLong()).andReturn(123L + 180 * SECOND);
            }
            replay(time);
            Board board = new Board(!scenario.equals("PROMOTION"));
            if (scenario.equals("PROMOTION")) {
                board.setPiece(square("e1"), new King(PieceColor.WHITE));
                board.setPiece(square("e8"), new King(PieceColor.BLACK));
                board.setPiece(square("a7"), new Pawn(PieceColor.WHITE));
            }
            GameClock clock = new GameClock(timed ? 3 : 0, time);
            GameState state = new GameState("Alice", "Bob", clock);
            BoardController[] holder = new BoardController[1];
            BoardController controller = new BoardController(board, state, () -> {
                holder[0].deactivate();
                return Optional.of(PieceType.QUEEN);
            });
            holder[0] = controller;
            GameStatsView view = new GameStatsView("Alice", "Bob", clock, controller);
            GameStateListener listener = strictMock(GameStateListener.class);
            listener.onTurnChanged("Alice");
            listener.onGameStatusChanged(Status.IN_PROGRESS);
            replay(listener);
            controller.addListener(listener);
            clock.start();
            controller.handleSquareClick(square(scenario.equals("PROMOTION") ? "a7" : "e2"));
            assertFalse(controller.getLegalDestinations().isEmpty());
            Piece[][] initial = board.getSnapshot();
            if (timed) {
                clock.pause(); // Paused at exact expiry, but no adjudication yet.
            }
            if (scenario.equals("DRAW")) {
                assertFalse(controller.offerDraw(color -> {
                    controller.deactivate();
                    return true;
                }));
            } else if (scenario.equals("PROMOTION")) {
                controller.handleSquareClick(square("a8"));
            } else if (scenario.equals("VIEW")) {
                view.disposeSession();
            } else {
                controller.deactivate();
            }
            controller.handleSquareClick(square("e2"));
            controller.handleSquareClick(square("e4"));
            controller.resign();
            assertFalse(controller.claimFiftyMoveDraw());
            assertFalse(controller.canClaimFiftyMoveDraw());
            assertFalse(controller.checkTimeout());
            assertFalse(controller.offerDraw(color -> {
                throw new AssertionError("Inactive controller opened a draw dialog");
            }));
            GameStateListener late = strictMock(GameStateListener.class);
            replay(late);
            controller.addListener(late);
            controller.deactivate();
            assertTrue(controller.getSelectedLocation().isEmpty());
            assertTrue(controller.getLegalDestinations().isEmpty());
            assertTrue(state.getMoveHistory().isEmpty());
            assertEquals(Status.IN_PROGRESS, state.getStatus());
            assertTrue(Arrays.deepEquals(initial, board.getSnapshot()));
            verify(listener, late, time);
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({"true, UNTIMED", "false, BLITZ_3_MIN", "true, RAPID_10_MIN",
        "false, CLASSICAL_60_MIN"})
    void replayActions_TerminalSession_NavigateOnceWithCorrectConfiguration(
            boolean rematch, TimeControl preset) {
        SwingTestSupport.onEventThread(() -> {
            AtomicLong time = new AtomicLong(123L);
            Main.Session old = Main.createSession("Alice", "Bob", preset, time::get);
            JPanel content = old.statsView.createContentPanel(old.boardView);
            List<String> calls = new ArrayList<>();
            Main.Session[] replacement = new Main.Session[1];
            old.configureReplay(() -> {
                assertFalse(old.statsView.isClockUpdatesRunning());
                assertFalse(old.controller.offerDraw(color -> true));
                calls.add("close");
            }, () -> calls.add("setup"), (white, black, control) -> {
                assertEquals("Alice", white);
                assertEquals("Bob", black);
                assertEquals(preset, control);
                calls.add("start");
                replacement[0] = Main.createSession(white, black, control, time::get);
            });
            JButton newGame = button(content, "newGameButton");
            JButton replayGame = button(content, "rematchButton");
            old.statsView.startClockUpdates();
            newGame.doClick(0);
            replayGame.doClick(0);
            assertTrue(calls.isEmpty());
            assertTrue(old.controller.offerDraw(color -> true));
            JButton chosen = rematch ? replayGame : newGame;
            // Invoke listeners directly after transition to simulate already queued actions.
            chosen.doClick(0);
            for (JButton action : List.of(newGame, replayGame)) {
                action.doClick(0);
                for (var listener : action.getActionListeners()) {
                    listener.actionPerformed(null);
                }
            }
            assertEquals(List.of("close", rematch ? "start" : "setup"), calls);
            assertEquals(Status.DRAW_AGREEMENT, old.state.getStatus());
            assertFalse(newGame.isEnabled());
            assertFalse(replayGame.isEnabled());
            List<String> setupStarts = new ArrayList<>();
            GameStartHandler startOnce = Main.onceStart((white, black, control) -> {
                setupStarts.add(white + ":" + black + ":" + control);
            });
            startOnce.start("Cara", "Dan", TimeControl.CLASSICAL_60_MIN);
            startOnce.start("Other", "Players", TimeControl.UNTIMED);
            assertEquals(List.of("Cara:Dan:CLASSICAL_60_MIN"), setupStarts);
            if (rematch) {
                assertEquals(Status.IN_PROGRESS, replacement[0].state.getStatus());
                assertInitialBoard(replacement[0].board);
                replacement[0].statsView.disposeSession();
            }
            return null;
        });
    }

    private static List<Component> components(Container root) {
        List<Component> result = new ArrayList<>();
        for (Component child : root.getComponents()) {
            result.add(child);
            if (child instanceof Container) {
                result.addAll(components((Container) child));
            }
        }
        return result;
    }

    private static JButton button(JPanel root, String name) {
        return (JButton) components(root).stream().filter(c -> name.equals(c.getName()))
                .findFirst().orElseThrow();
    }

    @ParameterizedTest
    @CsvSource({"false, true, IN_PROGRESS", "true, true, CHECKMATE",
        "false, true, STALEMATE", "true, true, COMPLETE", "false, true, TIMEOUT",
        "true, true, RESIGNATION", "false, true, INSUFFICIENT_MATERIAL",
        "true, true, FIFTY_MOVE_DRAW", "false, true, SEVENTY_FIVE_MOVE_DRAW",
        "true, true, DRAW_AGREEMENT", "false, false, DRAW_AGREEMENT"})
    void replayButtons_LocaleAndStatus_ExposeOnlyAvailableActions(
            boolean french, boolean configured, Status status) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(french ? Locale.FRENCH : Locale.ENGLISH);
            try {
                Main.Session session = Main.createSession("Alice", "Bob", TimeControl.UNTIMED,
                        () -> 123L);
                if (configured) {
                    session.configureReplay(() -> { }, () -> { }, (w, b, p) -> { });
                }
                // Rendering partition: inject status event without manufacturing domain results.
                session.statsView.onGameStatusChanged(status);
                JPanel content = session.statsView.createContentPanel(session.boardView);
                boolean available = configured && status != Status.IN_PROGRESS;
                JButton newGame = button(content, "newGameButton");
                JButton rematch = button(content, "rematchButton");
                assertEquals(available, newGame.isEnabled());
                assertEquals(available, newGame.isVisible());
                assertEquals(available, rematch.isEnabled());
                assertEquals(available, rematch.isVisible());
                assertEquals(french ? "Nouvelle partie" : "New Game", newGame.getText());
                assertEquals(french ? "Rejouer" : "Rematch", rematch.getText());
                GameStatsView disconnected = new GameStatsView("A", "B", new GameClock(0));
                disconnected.configureReplayActions(() -> { }, () -> { });
                disconnected.onGameStatusChanged(Status.DRAW_AGREEMENT);
                JPanel panel = disconnected.createContentPanel(new JPanel());
                assertFalse(button(panel, "newGameButton").isEnabled());
                assertFalse(button(panel, "rematchButton").isEnabled());
                disconnected.disposeSession();
                session.statsView.disposeSession();
            } finally {
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({"false", "true"})
    void createSession_ReplayAfterDirtyGame_ShowsFreshDisplay(boolean french) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(french ? Locale.FRENCH : Locale.ENGLISH);
            AtomicLong time = new AtomicLong(123L);
            try {
                Main.Session old = Main.createSession("Alice", "Bob", TimeControl.BLITZ_3_MIN,
                        time::get);
                JPanel oldContent = old.statsView.createContentPanel(old.boardView);
                play(old.controller, "d2d4 e7e5 d4e5 f8b4");
                assertTrue(old.controller.getCheckedKingLocation().isPresent());
                assertTrue(old.controller.getLastMove().isPresent());
                old.controller.handleSquareClick(square("c2"));
                assertTrue(old.controller.getSelectedLocation().isPresent());
                assertTrue(components(oldContent).stream().filter(c -> c instanceof PlayerPanelView)
                        .map(c -> (PlayerPanelView) c).anyMatch(p -> p.captured.getComponentCount() > 1));
                assertTrue(old.controller.offerDraw(color -> true));
                old.statsView.disposeSession();
                time.addAndGet(5 * SECOND);
                Main.Session fresh = Main.createSession("Alice", "Bob", TimeControl.BLITZ_3_MIN,
                        time::get);
                JPanel content = fresh.statsView.createContentPanel(fresh.boardView);
                assertTrue(fresh.controller.getSelectedLocation().isEmpty());
                assertTrue(fresh.controller.getLegalDestinations().isEmpty());
                assertTrue(fresh.controller.getCheckedKingLocation().isEmpty());
                assertTrue(fresh.controller.getLastMove().isEmpty());
                assertEquals(I18n.get().t("gameStatsView.currentPlayerLabel", "Alice"),
                        fresh.statsView.currentPlayerLabel.getText());
                assertEquals(I18n.get().t("gameStatsView.gameStatusLabel",
                        I18n.get().t("gameState.inProgress")), fresh.statsView.gameStatusLabel.getText());
                assertEquals(I18n.get().t("gameStatsView.clockLabel", "03:00"),
                        label(content, "whiteClockLabel"));
                assertEquals(I18n.get().t("gameStatsView.clockLabel", "03:00"),
                        label(content, "blackClockLabel"));
                assertEquals(2L, components(content).stream().filter(c -> c instanceof PlayerPanelView)
                        .map(c -> (PlayerPanelView) c).filter(p -> p.captured.getComponentCount() == 1)
                        .count());
                for (var move : old.state.getMoveHistory()) {
                    assertFalse(components(content).stream().filter(c -> c instanceof JLabel)
                            .map(c -> ((JLabel) c).getText())
                            .anyMatch(move.toAlgebraicNotation()::equals));
                }
                assertFalse(button(content, "claimDrawButton").isEnabled());
                assertTrue(button(content, "offerDrawButton").isEnabled());
                assertFalse(button(content, "newGameButton").isEnabled());
                fresh.statsView.disposeSession();
            } finally {
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    private static String label(JPanel root, String name) {
        return ((JLabel) components(root).stream().filter(c -> name.equals(c.getName()))
                .findFirst().orElseThrow()).getText();
    }

    @ParameterizedTest
    @CsvSource({"UNTIMED, -1", "BLITZ_3_MIN, 180", "RAPID_10_MIN, 600",
        "CLASSICAL_60_MIN, 3600"})
    void handleSquareClick_FirstReplacementMove_RecordsExactlyOnce(TimeControl preset, int seconds) {
        SwingTestSupport.onEventThread(() -> {
            AtomicLong time = new AtomicLong(123L);
            Main.Session old = Main.createSession("Alice", "Bob", preset, time::get);
            old.controller.resign();
            old.statsView.disposeSession();
            Main.Session fresh = Main.createSession("Alice", "Bob", preset, time::get);
            try {
                JPanel content = fresh.statsView.createContentPanel(fresh.boardView);
                fresh.statsView.startClockUpdates();
                assertEquals(seconds >= 0, fresh.statsView.isClockUpdatesRunning());
                time.addAndGet(2 * SECOND);
                play(fresh.controller, "e2e4");
                assertEquals(1, fresh.state.getMoveHistory().size());
                assertEquals(PieceColor.BLACK, fresh.state.getActiveColor());
                assertEquals("Bob", fresh.state.getActivePlayerName());
                assertEquals(I18n.get().t("gameStatsView.currentPlayerLabel", "Bob"),
                        fresh.statsView.currentPlayerLabel.getText());
                assertTrue(fresh.board.getPiece(square("e2")).isEmpty());
                assertEquals(PieceType.PAWN, fresh.board.getPiece(square("e4")).orElseThrow().getType());
                String notation = fresh.state.getMoveHistory().get(0).toAlgebraicNotation();
                assertEquals(1L, components(content).stream().filter(c -> c instanceof JLabel)
                        .map(c -> ((JLabel) c).getText()).filter(notation::equals).count());
                time.addAndGet(SECOND);
                assertEquals(seconds < 0 ? -1L : seconds - 2L,
                        fresh.clock.getRemainingSeconds(PieceColor.WHITE));
                assertEquals(seconds < 0 ? -1L : seconds - 1L,
                        fresh.clock.getRemainingSeconds(PieceColor.BLACK));
                old.controller.handleSquareClick(square("e2"));
                old.controller.handleSquareClick(square("e4"));
                assertTrue(old.state.getMoveHistory().isEmpty());
                assertEquals(Status.RESIGNATION, old.state.getStatus());
                assertEquals(1, fresh.state.getMoveHistory().size());
            } finally {
                fresh.statsView.disposeSession();
            }
            return null;
        });
    }
}
