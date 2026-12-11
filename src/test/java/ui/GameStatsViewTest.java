
package ui;

import domain.Board;
import domain.GameClock;
import domain.TimeControl;
import domain.piece.PieceColor;
import domain.piece.King;
import domain.piece.Queen;
import domain.piece.Rook;
import domain.piece.PieceType;
import domain.state.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import domain.Location;
import domain.state.MoveResult;
import domain.locale.I18n;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.ImageIcon;
import java.util.Locale;

import domain.state.GameState;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import javax.swing.JPanel;
import java.util.concurrent.atomic.AtomicLong;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

import java.util.function.LongSupplier;
import org.easymock.EasyMock;

class GameStatsViewTest {

    private static List<Component> allComponents(GameStatsView view) {
        return collect(view.createContentPanel(new JPanel()));
    }

    private static List<Component> collect(Container root) {
        List<Component> result = new ArrayList<>();
        for (Component child : root.getComponents()) {
            result.add(child);
            if (child instanceof Container) {
                result.addAll(collect((Container) child));
            }
        }
        return result;
    }

    @Test
    void constructor_NullClock_ThrowsIllegalArgumentException() {
        SwingTestSupport.onEventThread(() -> {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new GameStatsView("Alex", "Taylor", null));

            assertTrue(exception.getMessage() != null && !exception.getMessage().isBlank());
            return null;
        });
    }

    @Test
    void constructor_UntimedGame_DisplaysUntimedForBothPlayers() {
        assertInitialTimes(0, "Untimed");
    }

    @Test
    void constructor_BlitzGame_DisplaysThreeMinutesForBothPlayers() {
        assertInitialTimes(3, "03:00");
    }

    @Test
    void constructor_RapidGame_DisplaysTenMinutesForBothPlayers() {
        assertInitialTimes(10, "10:00");
    }

    @Test
    void constructor_ClassicalGame_DisplaysOneHourForBothPlayers() {
        assertInitialTimes(60, "01:00:00");
    }

    @Test
    void onTurnChanged_ValidPlayer_PreservesPlayerInformationAndUpdatesTurn() {
        SwingTestSupport.onEventThread(() -> {
            GameStatsView view = new GameStatsView("Alex", "Taylor", new GameClock(3));
            assertTrue(hasLabelContaining(view, "Player 1: Alex"));
            assertTrue(hasLabelContaining(view, "Player 2: Taylor"));

            view.onTurnChanged("Alex");
            assertEquals("Current Player: Alex", view.currentPlayerLabel.getText());
            return null;
        });
    }

    @Test
    void constructor_SelectedTimeControl_DisplaysCorrectTimeForBothPlayers() {
        SwingTestSupport.onEventThread(() -> {
            TimeControlSelector selector = new TimeControlSelector();

            for (TimeControl preset : TimeControl.values()) {
                selector.setSelectedItem(preset);
                GameClock clock = new GameClock(selector.getSelectedTimeControl().getMinutesPerPlayer());

                GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

                String expected = ClockTimeFormatter.format(clock.getRemainingSeconds(PieceColor.WHITE));

                assertEquals("Time: " + expected, namedLabel(view, "whiteClockLabel"));
                assertEquals("Time: " + expected, namedLabel(view, "blackClockLabel"));
            }
            return null;
        });
    }

    @Test
    void countdown_BelowFirstDisplayChange_KeepsInitialTime() {
        AtomicLong time = new AtomicLong(0L);

        SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(3, time::get);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.start();
            time.set(999_000_000L);
            view.refreshClocks();

            assertEquals("Time: 03:00", namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: 03:00", namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    @Test
    void countdown_FirstScheduledRefresh_UpdatesWhiteClockAutomatically()
            throws InterruptedException {
        AtomicLong time = new AtomicLong(0L);
        CountDownLatch updated = new CountDownLatch(1);

        GameStatsView view = SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(3, time::get);
            GameStatsView stats = new GameStatsView("Alex", "Taylor", clock);

            JLabel label = findNamedLabel(stats, "whiteClockLabel");

            label.addPropertyChangeListener("text", event -> {
                if ("Time: 02:59".equals(event.getNewValue())) {
                    updated.countDown();
                }
            });

            clock.start();
            time.set(1_000_000_000L);
            stats.startClockUpdates();

            return stats;
        });

        try {
            assertTrue(updated.await(3, TimeUnit.SECONDS));

            SwingTestSupport.onEventThread(() -> {
                assertEquals("Time: 02:59",
                        namedLabel(view, "whiteClockLabel"));
                return null;
            });
        } finally {
            SwingTestSupport.onEventThread(() -> {
                view.stopClockUpdates();
                return null;
            });
        }
    }

    @Test
    void countdown_BlackDisplay_RemainsUnchanged() {
        AtomicLong time = new AtomicLong(0L);

        SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(3, time::get);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.start();
            time.set(2_000_000_000L);
            view.refreshClocks();

            assertEquals("Time: 02:58", namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: 03:00", namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    @Test
    void countdown_PausedDisplay_KeepsRemainingTime() {
        AtomicLong time = new AtomicLong(0L);

        SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(3, time::get);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.start();
            time.set(1_000_000_000L);
            clock.pause();

            time.set(6_000_000_000L);
            view.refreshClocks();

            assertEquals("Time: 02:59", namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: 03:00", namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    @Test
    void countdown_ResumedDisplay_ContinuesCountdown() {
        AtomicLong time = new AtomicLong(0L);

        SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(3, time::get);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.start();
            time.set(1_000_000_000L);
            clock.pause();

            time.set(6_000_000_000L);
            clock.start();

            time.set(7_000_000_000L);
            view.refreshClocks();

            assertEquals("Time: 02:58", namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: 03:00", namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    @Test
    void countdown_JustBeforeExpiration_DisplaysOneSecond() {
        AtomicLong time = new AtomicLong(0L);

        SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(3, time::get);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.start();
            time.set(179_000_000_000L);
            view.refreshClocks();

            assertEquals("Time: 00:01", namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: 03:00", namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    @Test
    void countdown_ExactlyAtExpiration_DisplaysZero() {
        AtomicLong time = new AtomicLong(0L);

        SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(3, time::get);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.start();
            time.set(180_000_000_000L);
            view.refreshClocks();

            assertEquals("Time: 00:00", namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: 03:00", namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    @Test
    void countdown_BeyondExpiration_DisplaysZero() {
        AtomicLong time = new AtomicLong(0L);

        SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(3, time::get);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.start();
            time.set(181_000_000_000L);
            view.refreshClocks();

            assertEquals("Time: 00:00", namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: 03:00", namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    @Test
    void countdown_UntimedGame_DoesNotStartClockUpdates() {
        AtomicLong time = new AtomicLong(0L);

        SwingTestSupport.onEventThread(() -> {
            GameClock clock = new GameClock(0, time::get);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.start();
            view.startClockUpdates();

            time.set(10_000_000_000L);
            view.refreshClocks();

            assertFalse(clock.isTimed());
            assertFalse(view.isClockUpdatesRunning());
            assertEquals("Time: Untimed", namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: Untimed", namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    @Test
    void countdown_WindowDisposal_StopsClockUpdates() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

        SwingTestSupport.onEventThread(() -> {
            AtomicLong time = new AtomicLong(0L);
            GameClock clock = new GameClock(3, time::get);
            GameStatsView statsView = new GameStatsView("Alex", "Taylor", clock);

            BoardController controller = new BoardController(
                    new Board(true), new GameState("Alex", "Taylor"));
            BoardView boardView = new BoardView(controller);

            MainView window = new MainView(
                    boardView, statsView, TimeControl.BLITZ_3_MIN);

            try {
                clock.start();
                statsView.startClockUpdates();

                assertTrue(statsView.isClockUpdatesRunning());

                window.dispose();

                assertFalse(statsView.isClockUpdatesRunning());
            } finally {
                window.dispose();
                statsView.stopClockUpdates();
            }

            return null;
        });
    }

    @Test
    void countdown_FirstLegalMove_SwitchesDisplayedCountdown() {
        onEnglishEventThread(() -> {
            LongSupplier timeSource = mockTimeSource(0L);

            GameClock clock = Main.createStartedClock(
                    TimeControl.BLITZ_3_MIN, timeSource);

            Board board = new Board(true);
            GameState gameState = new GameState("Alex", "Taylor", clock);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            assertClockLabels(view, "03:00", "03:00");

            setTime(timeSource, 2_000_000_000L);

            MoveResult result = gameState.makeMove(
                    board, new Location(6, 4), new Location(4, 4));

            assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

            setTime(timeSource, 5_000_000_000L);
            view.refreshClocks();

            assertClockLabels(view, "02:58", "02:57");
        });
    }

    @Test
    void countdown_SecondLegalMove_ResumesWhiteDisplay() {
        onEnglishEventThread(() -> {
            LongSupplier timeSource = mockTimeSource(0L);

            GameClock clock = Main.createStartedClock(
                    TimeControl.BLITZ_3_MIN, timeSource);

            Board board = new Board(true);
            GameState gameState = new GameState("Alex", "Taylor", clock);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            setTime(timeSource, 2_000_000_000L);

            MoveResult whiteMove = gameState.makeMove(
                    board, new Location(6, 4), new Location(4, 4));

            assertEquals(MoveResult.Status.SUCCESS, whiteMove.getStatus());

            setTime(timeSource, 5_000_000_000L);

            MoveResult blackMove = gameState.makeMove(
                    board, new Location(1, 4), new Location(3, 4));

            assertEquals(MoveResult.Status.SUCCESS, blackMove.getStatus());

            setTime(timeSource, 6_000_000_000L);
            view.refreshClocks();

            assertClockLabels(view, "02:57", "02:57");
        });
    }

    @Test
    void countdown_BlackExpirationBoundary_DisplaysNonnegativeTime() {
        onEnglishEventThread(() -> {
            LongSupplier timeSource = mockTimeSource(0L);

            GameClock clock = Main.createStartedClock(
                    TimeControl.BLITZ_3_MIN, timeSource);

            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            clock.switchTurn();

            setTime(timeSource, 179_999_999_999L);
            view.refreshClocks();

            assertClockLabels(view, "03:00", "00:01");

            setTime(timeSource, 180_000_000_000L);
            view.refreshClocks();

            assertClockLabels(view, "03:00", "00:00");

            setTime(timeSource, 180_000_000_001L);
            view.refreshClocks();

            assertClockLabels(view, "03:00", "00:00");
        });
    }

    @Test
    void countdown_UntimedLegalMove_PreservesUntimedDisplay() {
        onEnglishEventThread(() -> {
            LongSupplier timeSource = EasyMock.mock(LongSupplier.class);
            EasyMock.replay(timeSource);

            GameClock clock = Main.createStartedClock(
                    TimeControl.UNTIMED, timeSource);

            Board board = new Board(true);
            GameState gameState = new GameState("Alex", "Taylor", clock);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);

            try {
                view.startClockUpdates();

                assertClockLabels(view, "Untimed", "Untimed");
                assertFalse(view.isClockUpdatesRunning());

                MoveResult result = gameState.makeMove(
                        board, new Location(6, 4), new Location(4, 4));

                assertEquals(MoveResult.Status.SUCCESS, result.getStatus());

                view.refreshClocks();

                assertClockLabels(view, "Untimed", "Untimed");
                assertFalse(view.isClockUpdatesRunning());
                assertFalse(clock.isTimed());

                EasyMock.verify(timeSource);
            } finally {
                view.stopClockUpdates();
            }
        });
    }

    private void assertInitialTimes(int minutes, String expected) {
        SwingTestSupport.onEventThread(() -> {
            GameStatsView view = new GameStatsView("Alex", "Taylor", new GameClock(minutes));
            assertEquals("Time: " + expected, namedLabel(view, "whiteClockLabel"));
            assertEquals("Time: " + expected, namedLabel(view, "blackClockLabel"));
            return null;
        });
    }

    private JLabel findNamedLabel(GameStatsView view, String name) {
        for (Component component : allComponents(view)) {
            if (component instanceof JLabel && name.equals(component.getName())) {
                return (JLabel) component;
            }
        }

        throw new AssertionError("Could not find clock label: " + name);
    }

    private String namedLabel(GameStatsView view, String name) {
        return findNamedLabel(view, name).getText();
    }

    private boolean hasLabelContaining(GameStatsView view, String text) {
        for (Component component : allComponents(view)) {
            if (component instanceof JLabel && ((JLabel) component).getText().contains(text)) {
                return true;
            }
        }
        return false;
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

    private void assertClockLabels(GameStatsView view,
                                   String whiteTime,
                                   String blackTime) {
        assertEquals("Time: " + whiteTime,
                namedLabel(view, "whiteClockLabel"));
        assertEquals("Time: " + blackTime,
                namedLabel(view, "blackClockLabel"));
    }

    private static void onEnglishEventThread(Runnable action) {
        SwingTestSupport.onEventThread(() -> {
            Locale previousLocale = I18n.get().getLocale();

            try {
                I18n.get().setLocale(Locale.ENGLISH);
                action.run();
            } finally {
                I18n.get().setLocale(previousLocale);
            }

            return null;
        });
    }

    @Test
    void constructor_UnequalClockTimes_DisplaysCorrectColors() {
        onEnglishEventThread(() -> {
            LongSupplier source = mockTimeSource(0L);
            GameClock clock = new GameClock(1, source);
            clock.start();
            setTime(source, 7_000_000_000L);
            clock.pause();
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock);
            assertClockLabels(view, "00:53", "01:00");
        });
    }

    @ParameterizedTest
    @CsvSource({"en, false, false", "fr, false, true", "en, true, true", "fr, true, false"})
    void refreshClocks_IntegratedDeadline_DisplaysResultAndStopsTimer(
            String language, boolean draw, boolean blackFlags) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(Locale.forLanguageTag(language));
            LongSupplier source = mockTimeSource(0L);
            GameClock clock = new GameClock(1, source);
            GameState state = new GameState("Alex", "Taylor", clock);
            Board board = new Board(!draw);
            if (draw) {
                board.setPiece(new Location(7, 4), new King(PieceColor.WHITE));
                board.setPiece(new Location(0, 4), new King(PieceColor.BLACK));
                board.setPiece(new Location(3, 6), new Queen(
                        blackFlags ? PieceColor.BLACK : PieceColor.WHITE));
            }
            BoardController controller = new BoardController(board, state);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock, controller);
            controller.addListener(view);
            try {
                if (blackFlags) {
                    controller.handleSquareClick(new Location(draw ? 7 : 6, 4));
                    controller.handleSquareClick(new Location(draw ? 6 : 4, 4));
                    assertEquals(1, state.getMoveHistory().size());
                }
                clock.start();
                view.startClockUpdates();
                assertTrue(view.isClockUpdatesRunning());
                setTime(source, 59_999_999_999L);
                view.refreshClocks();
                assertEquals(Status.IN_PROGRESS, state.getStatus());
                assertTrue(view.isClockUpdatesRunning());
                String prefix = language.equals("fr") ? "Temps : " : "Time: ";
                String activeLabel = blackFlags ? "blackClockLabel" : "whiteClockLabel";
                String otherLabel = blackFlags ? "whiteClockLabel" : "blackClockLabel";
                assertEquals(prefix + "00:01", namedLabel(view, activeLabel));
                assertEquals(prefix + "01:00", namedLabel(view, otherLabel));
                setTime(source, 60_000_000_000L);
                view.refreshClocks();
                assertEquals(Status.TIMEOUT, state.getStatus());
                String winner = blackFlags ? "Alex" : "Taylor";
                String expected = language.equals("fr")
                        ? "État de la partie : Temps écoulé : " + (draw ? "partie nulle" : winner + " gagne")
                        : "Game Status: Timeout: " + (draw ? "draw" : winner + " wins");
                assertEquals(expected, view.gameStatusLabel.getText());
                assertEquals(prefix + "00:00", namedLabel(view, activeLabel));
                assertEquals(prefix + "01:00", namedLabel(view, otherLabel));
                assertFalse(view.isClockUpdatesRunning());
                view.startClockUpdates();
                assertFalse(view.isClockUpdatesRunning());
                setTime(source, 90_000_000_000L);
                view.refreshClocks();
                assertEquals(prefix + "00:00", namedLabel(view, activeLabel));
                assertEquals(prefix + "01:00", namedLabel(view, otherLabel));
                assertEquals(expected, view.gameStatusLabel.getText());
                assertEquals(blackFlags ? 1 : 0, state.getMoveHistory().size());
                if (blackFlags) {
                    assertTrue(hasLabelContaining(view, state.getMoveHistory().get(0).toAlgebraicNotation()));
                }
            } finally {
                view.stopClockUpdates();
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({"en, CHECKMATE", "fr, CHECKMATE", "en, STALEMATE", "fr, STALEMATE"})
    void onGameStatusChanged_TerminalMove_DisplaysResultAndFreezesLabels(
            String language, Status terminal) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(Locale.forLanguageTag(language));
            LongSupplier source = mockTimeSource(0L);
            GameClock clock = new GameClock(1, source);
            GameState state = new GameState("Alex", "Taylor", clock);
            Board board = new Board(false);
            Location from = new Location(2, 1);
            Location to = terminal == Status.CHECKMATE ? new Location(1, 1) : new Location(1, 2);
            board.setPiece(new Location(0, 0), new King(PieceColor.BLACK));
            board.setPiece(new Location(2, 2), new King(PieceColor.WHITE));
            board.setPiece(from, new Queen(PieceColor.WHITE));
            BoardController controller = new BoardController(board, state);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock, controller);
            controller.addListener(view);
            try {
                clock.start();
                view.startClockUpdates();
                setTime(source, 59_999_999_999L);
                controller.handleSquareClick(from);
                controller.handleSquareClick(to);
                assertEquals(terminal, state.getStatus());
                assertEquals(1, state.getMoveHistory().size());
                String expected = language.equals("fr")
                        ? "État de la partie : " + (terminal == Status.CHECKMATE
                                ? "Échec et mat : Alex gagne" : "Pat : partie nulle")
                        : "Game Status: " + (terminal == Status.CHECKMATE
                                ? "Checkmate: Alex wins" : "Stalemate: draw");
                assertEquals(expected, view.gameStatusLabel.getText());
                assertFalse(view.isClockUpdatesRunning());
                String prefix = language.equals("fr") ? "Temps : " : "Time: ";
                assertEquals(prefix + "00:01", namedLabel(view, "whiteClockLabel"));
                assertEquals(prefix + "01:00", namedLabel(view, "blackClockLabel"));
                setTime(source, 120_000_000_000L);
                view.refreshClocks();
                assertEquals(expected, view.gameStatusLabel.getText());
                assertEquals(prefix + "00:01", namedLabel(view, "whiteClockLabel"));
                assertEquals(prefix + "01:00", namedLabel(view, "blackClockLabel"));
                assertTrue(hasLabelContaining(view, state.getMoveHistory().get(0).toAlgebraicNotation()));
            } finally {
                view.stopClockUpdates();
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({"en, 0", "fr, 0", "en, 1", "fr, 1"})
    void onGameStatusChanged_MaterialDraw_DisplaysLocalizedResult(String language, int minutes) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(Locale.forLanguageTag(language));
            LongSupplier source = mockTimeSource(123L);
            GameClock clock = new GameClock(minutes, source);
            GameState state = new GameState("Alex", "Taylor", clock);
            Board board = new Board(false);
            Location from = new Location(1, 6);
            Location to = new Location(0, 7);
            board.setPiece(from, new King(PieceColor.WHITE));
            board.setPiece(to, new Rook(PieceColor.BLACK));
            board.setPiece(new Location(0, 0), new King(PieceColor.BLACK));
            BoardController controller = new BoardController(board, state);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock, controller);
            controller.addListener(view);
            try {
                clock.start();
                view.startClockUpdates();
                assertEquals(minutes > 0, view.isClockUpdatesRunning());
                setTime(source, 60_000_000_122L);
                controller.handleSquareClick(from);
                controller.handleSquareClick(to);
                assertEquals(Status.INSUFFICIENT_MATERIAL, state.getStatus());
                assertEquals(java.util.Optional.empty(), controller.getWinner());
                assertEquals(1, state.getMoveHistory().size());
                String expected = language.equals("fr")
                        ? "État de la partie : Matériel insuffisant : partie nulle"
                        : "Game Status: Insufficient material: draw";
                assertEquals(expected, view.gameStatusLabel.getText());
                String prefix = language.equals("fr") ? "Temps : " : "Time: ";
                String untimed = language.equals("fr") ? "Sans limite de temps" : "Untimed";
                String white = prefix + (minutes > 0 ? "00:01" : untimed);
                String black = prefix + (minutes > 0 ? "01:00" : untimed);
                assertEquals(white, namedLabel(view, "whiteClockLabel"));
                assertEquals(black, namedLabel(view, "blackClockLabel"));
                assertFalse(view.isClockUpdatesRunning());
                view.startClockUpdates();
                assertFalse(view.isClockUpdatesRunning());
                EasyMock.reset(source);
                EasyMock.replay(source);
                view.refreshClocks();
                assertEquals(expected, view.gameStatusLabel.getText());
                assertEquals(white, namedLabel(view, "whiteClockLabel"));
                assertEquals(black, namedLabel(view, "blackClockLabel"));
                assertTrue(hasLabelContaining(view, state.getMoveHistory().get(0).toAlgebraicNotation()));
                for (Component component : allComponents(view)) {
                    if (component instanceof PlayerPanelView) {
                        PlayerPanelView panel = (PlayerPanelView) component;
                        if (panel.capturedColor == PieceColor.BLACK) {
                            assertEquals(2, panel.captured.getComponentCount());
                            JLabel icon = (JLabel) panel.captured.getComponent(1);
                            int size = icon.getIcon().getIconWidth();
                            assertSame(SpriteCache.getScaled(PieceColor.BLACK, PieceType.ROOK, size),
                                    ((ImageIcon) icon.getIcon()).getImage());
                        } else {
                            assertEquals(1, panel.captured.getComponentCount());
                        }
                    }
                }
                EasyMock.verify(source);
            } finally {
                view.stopClockUpdates();
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({"en, CLAIM", "fr, CLAIM", "en, AUTO", "fr, AUTO", "en, TIMEOUT", "fr, RESET", "en, TIMED_CLAIM"})
    void claimDrawButton_EligibilityTransitions_UpdatesAndAdjudicates(String language, String scenario) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(Locale.forLanguageTag(language));
            LongSupplier source = EasyMock.strictMock(LongSupplier.class);
            EasyMock.replay(source);
            boolean timed = scenario.equals("TIMEOUT") || scenario.equals("TIMED_CLAIM");
            GameClock clock = new GameClock(timed ? 1 : 0, source);
            Board board = new Board(true);
            GameState state = new GameState("White", "Black", clock);
            BoardController controller = new BoardController(board, state);
            GameStatsView view = new GameStatsView("White", "Black", clock, controller);
            try {
                controller.addListener(view);
                javax.swing.JButton button = claimButton(view);
                assertFalse(button.isEnabled());
                assertFalse(claimButton(new GameStatsView("White", "Black", new GameClock(0))).isEnabled());
                assertEquals(language.equals("fr") ? "Réclamer la nulle" : "Claim draw", button.getText());
                for (int i = 0; i < 101; i++) {
                    Location[] next = domain.state.MoveCountFixtures.nextQuietMove(board, state);
                    controller.handleSquareClick(next[0]);
                    controller.handleSquareClick(next[1]);
                    assertEquals(i + 1, state.getHalfmoveClock());
                    assertEquals(i + 1 >= 100, button.isEnabled());
                }
                List<domain.state.Move> history = state.getMoveHistory();
                GameStatsView late = new GameStatsView("White", "Black", clock, controller);
                assertTrue(claimButton(late).isEnabled());
                if (scenario.equals("RESET")) {
                    controller.handleSquareClick(new Location(1, 4));
                    controller.handleSquareClick(new Location(2, 4));
                    assertEquals(0, state.getHalfmoveClock());
                    assertFalse(button.isEnabled());
                    assertEquals(Status.IN_PROGRESS, state.getStatus());
                    return null;
                }
                if (scenario.equals("AUTO")) {
                    while (state.getHalfmoveClock() < 150) {
                        int before = state.getHalfmoveClock();
                        Location[] next = domain.state.MoveCountFixtures.nextQuietMove(board, state);
                        controller.handleSquareClick(next[0]);
                        controller.handleSquareClick(next[1]);
                        assertEquals(before + 1, state.getHalfmoveClock());
                        assertEquals(state.getHalfmoveClock() < 150, button.isEnabled());
                    }
                    assertEquals(Status.SEVENTY_FIVE_MOVE_DRAW, state.getStatus());
                    assertTrue(state.getWinner().isEmpty());
                } else {
                    if (timed) {
                        EasyMock.reset(source);
                        EasyMock.expect(source.getAsLong()).andReturn(123L);
                        EasyMock.expect(source.getAsLong()).andReturn(
                                scenario.equals("TIMEOUT") ? 60_000_000_123L : 60_000_000_122L);
                        EasyMock.replay(source);
                        clock.start();
                        view.startClockUpdates();
                        assertTrue(view.isClockUpdatesRunning());
                    }
                    button.doClick(0);
                    assertEquals(scenario.equals("TIMEOUT") ? Status.TIMEOUT : Status.FIFTY_MOVE_DRAW,
                            state.getStatus());
                    assertEquals(history, state.getMoveHistory());
                    if (!scenario.equals("TIMEOUT")) {
                        assertTrue(state.getWinner().isEmpty());
                    }
                }
                assertFalse(button.isEnabled());
                assertFalse(view.isClockUpdatesRunning());
                String key = scenario.equals("AUTO") ? "gameState.seventyFiveMoveDraw"
                        : scenario.equals("TIMEOUT") ? "gameState.timeoutWin" : "gameState.fiftyMoveDraw";
                String result = I18n.get().t(key, "White");
                assertEquals(I18n.get().t("gameStatsView.gameStatusLabel", result),
                        view.gameStatusLabel.getText());
                assertTrue(hasLabelContaining(view,
                        state.getMoveHistory().get(state.getMoveHistory().size() - 1).toAlgebraicNotation()));
                if (timed) {
                    assertEquals("Time: 01:00", namedLabel(view, "whiteClockLabel"));
                    String black = scenario.equals("TIMEOUT") ? "Time: 00:00" : "Time: 00:01";
                    assertEquals(black, namedLabel(view, "blackClockLabel"));
                }
                view.refreshClocks();
                EasyMock.verify(source);
            } finally {
                view.stopClockUpdates();
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    private static javax.swing.JButton claimButton(GameStatsView view) {
        for (Component component : allComponents(view)) {
            if (component instanceof javax.swing.JButton && "claimDrawButton".equals(component.getName())) {
                return (javax.swing.JButton) component;
            }
        }
        throw new AssertionError("Claim draw button missing");
    }

}
