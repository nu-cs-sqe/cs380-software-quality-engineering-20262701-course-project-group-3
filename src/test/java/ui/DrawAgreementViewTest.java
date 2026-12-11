package ui;

import domain.Board;
import domain.GameClock;
import domain.locale.I18n;
import domain.piece.PieceColor;
import domain.state.GameState;
import domain.state.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.*;

class DrawAgreementViewTest {
    private static final long SECOND = 1_000_000_000L;

    @ParameterizedTest
    @CsvSource({"false, WHITE, 0, true", "false, BLACK, 0, false",
        "true, WHITE, 0, false", "true, BLACK, 0, true",
        "false, WHITE, 1, true", "true, BLACK, 1, true",
        "false, BLACK, -1, true", "true, WHITE, -1, true",
        "false, WHITE, 2, false"})
    void offerDrawButton_ConsentAndLocale_UpdatesOnlyOnAgreement(
            boolean french, PieceColor active, int choice, boolean timed) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(french ? Locale.FRENCH : Locale.ENGLISH);
            AtomicLong time = new AtomicLong(123L);
            Board board = new Board(true);
            GameClock clock = new GameClock(timed ? 1 : 0, time::get);
            GameState state = new GameState("Alice", "Bob", clock);
            BoardController controller = new BoardController(board, state, Optional::empty);
            AtomicInteger calls = new AtomicInteger();
            GameStatsView view = new GameStatsView("Alice", "Bob", clock, controller,
                    (title, prompt, options) -> {
                        calls.incrementAndGet();
                        assertEquals(french ? "Proposition de nulle" : "Draw offer", title);
                        String white = french ? "Blancs (Alice)" : "White (Alice)";
                        String black = french ? "Noirs (Bob)" : "Black (Bob)";
                        String offerer = active == PieceColor.WHITE ? white : black;
                        String opponent = active == PieceColor.WHITE ? black : white;
                        String expected = french ? offerer + " propose la nulle. "
                                + opponent + ", acceptez-vous ?" : offerer + " offers a draw. "
                                + opponent + ", do you accept?";
                        assertEquals(expected, prompt);
                        assertEquals(List.of(french ? "Accepter la nulle" : "Accept draw",
                                french ? "Refuser la nulle" : "Decline draw"), List.of(options));
                        time.addAndGet(SECOND);
                        return choice;
                    });
            try {
                controller.addListener(view);
                JPanel content = view.createContentPanel(new JPanel());
                JButton offer = button(content, "offerDrawButton");
                JButton claim = button(content, "claimDrawButton");
                assertEquals(french ? "Proposer la nulle" : "Offer draw", offer.getText());
                assertTrue(offer.isEnabled());
                assertFalse(claim.isEnabled());
                GameStatsView disconnected = new GameStatsView("Alice", "Bob", clock);
                assertFalse(button(disconnected.createContentPanel(new JPanel()),
                        "offerDrawButton").isEnabled());
                clock.start();
                view.startClockUpdates();
                play(controller, "e2e4 d7d5 e4d5");
                if (active == PieceColor.WHITE) {
                    play(controller, "a7a6");
                }
                controller.handleSquareClick(square(active == PieceColor.WHITE ? "a2" : "b7"));
                assertFalse(controller.getLegalDestinations().isEmpty());
                var selected = controller.getSelectedLocation();
                var history = state.getMoveHistory();
                var captures = state.getPiecesCapturedByWhitePlayer();
                assertEquals(1, captures.get(domain.piece.PieceType.PAWN).intValue());
                List<String> moveLabels = historyLabels(content, history);
                assertFalse(moveLabels.isEmpty());
                long icons = components(content).stream().filter(c -> c instanceof JLabel
                        && ((JLabel) c).getIcon() != null).count();
                assertEquals(1L, icons);
                offer.doClick(0);
                assertEquals(1, calls.get());
                assertEquals(history, state.getMoveHistory());
                assertEquals(captures, state.getPiecesCapturedByWhitePlayer());
                assertEquals(moveLabels, historyLabels(content, history));
                assertEquals(icons, components(content).stream().filter(c -> c instanceof JLabel
                        && ((JLabel) c).getIcon() != null).count());
                assertFalse(claim.isEnabled());
                if (choice == 0) {
                    assertEquals(Status.DRAW_AGREEMENT, state.getStatus());
                    assertEquals(Optional.empty(), state.getWinner());
                    assertEquals(french ? "État de la partie : Nulle par accord mutuel"
                            : "Game Status: Draw by agreement", view.gameStatusLabel.getText());
                    assertFalse(offer.isEnabled());
                    assertFalse(view.isClockUpdatesRunning());
                    assertTrue(controller.getSelectedLocation().isEmpty());
                    assertTrue(controller.getLegalDestinations().isEmpty());
                    assertEquals(timed ? 59L : -1L, clock.getRemainingSeconds(active));
                    String white = label(content, "whiteClockLabel");
                    String black = label(content, "blackClockLabel");
                    String prefix = french ? "Temps : " : "Time: ";
                    String initial = timed ? "01:00" : (french ? "Sans limite de temps" : "Untimed");
                    String finalTime = timed ? "00:59" : initial;
                    assertEquals(prefix + (active == PieceColor.WHITE ? finalTime : initial), white);
                    assertEquals(prefix + (active == PieceColor.BLACK ? finalTime : initial), black);
                    time.addAndGet(70 * SECOND);
                    view.refreshClocks();
                    assertEquals(white, label(content, "whiteClockLabel"));
                    assertEquals(black, label(content, "blackClockLabel"));
                    assertEquals(timed ? 59L : -1L, clock.getRemainingSeconds(active));
                    offer.doClick(0);
                    assertEquals(1, calls.get());
                    for (Status terminal : Status.values()) {
                        if (terminal != Status.IN_PROGRESS) {
                            view.onGameStatusChanged(terminal);
                            assertFalse(offer.isEnabled());
                        }
                    }
                } else {
                    assertEquals(Status.IN_PROGRESS, state.getStatus());
                    assertEquals(selected, controller.getSelectedLocation());
                    assertTrue(offer.isEnabled());
                    assertEquals(timed, view.isClockUpdatesRunning());
                    time.addAndGet(SECOND);
                    assertEquals(timed ? 58L : -1L, clock.getRemainingSeconds(active));
                }
            } finally {
                view.stopClockUpdates();
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({"WHITE, true, 0", "BLACK, true, 0", "WHITE, true, 1",
        "BLACK, true, -1", "WHITE, false, 0", "BLACK, false, 0"})
    void offerDrawButton_TimeoutDuringConfirmation_PreservesTimeout(
            PieceColor active, boolean nestedRefresh, int choice) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(Locale.ENGLISH);
            AtomicLong time = new AtomicLong(123L);
            Board board = new Board(true);
            GameClock clock = new GameClock(1, time::get);
            GameState state = new GameState("Alice", "Bob", clock);
            BoardController controller = new BoardController(board, state, Optional::empty);
            GameStatsView[] holder = new GameStatsView[1];
            AtomicInteger dialogs = new AtomicInteger();
            GameStatsView view = new GameStatsView("Alice", "Bob", clock, controller,
                    (title, prompt, options) -> {
                        dialogs.incrementAndGet();
                        assertTrue(holder[0].isClockUpdatesRunning());
                        time.addAndGet(60 * SECOND);
                        if (nestedRefresh) {
                            holder[0].refreshClocks();
                            assertEquals(Status.TIMEOUT, state.getStatus());
                            assertFalse(holder[0].isClockUpdatesRunning());
                        } else {
                            assertEquals(Status.IN_PROGRESS, state.getStatus());
                        }
                        return choice;
                    });
            holder[0] = view;
            try {
                controller.addListener(view);
                JPanel content = view.createContentPanel(new JPanel());
                clock.start();
                if (active == PieceColor.BLACK) {
                    play(controller, "e2e4");
                }
                controller.handleSquareClick(square(active == PieceColor.WHITE ? "a2" : "a7"));
                assertFalse(controller.getLegalDestinations().isEmpty());
                List<?> history = state.getMoveHistory();
                List<Status> statuses = new ArrayList<>();
                controller.addListener(new GameStateListener() {
                    @Override
                    public void onGameStatusChanged(Status status) {
                        statuses.add(status);
                    }
                });
                view.startClockUpdates();
                JButton offer = button(content, "offerDrawButton");
                offer.doClick(0);
                assertEquals(1, dialogs.get());
                assertEquals(Status.TIMEOUT, state.getStatus());
                assertEquals(List.of(Status.IN_PROGRESS, Status.TIMEOUT), statuses);
                assertEquals(Optional.of(active == PieceColor.WHITE ? PieceColor.BLACK
                        : PieceColor.WHITE), state.getWinner());
                assertEquals("Game Status: Timeout: " + (active == PieceColor.WHITE ? "Bob" : "Alice")
                        + " wins", view.gameStatusLabel.getText());
                assertEquals(history, state.getMoveHistory());
                assertTrue(controller.getSelectedLocation().isEmpty());
                assertTrue(controller.getLegalDestinations().isEmpty());
                assertFalse(view.isClockUpdatesRunning());
                assertFalse(offer.isEnabled());
                String activeLabel = active == PieceColor.WHITE ? "whiteClockLabel" : "blackClockLabel";
                String otherLabel = active == PieceColor.WHITE ? "blackClockLabel" : "whiteClockLabel";
                assertEquals("Time: 00:00", label(content, activeLabel));
                assertEquals("Time: 01:00", label(content, otherLabel));
                time.addAndGet(70 * SECOND);
                view.refreshClocks();
                offer.doClick(0);
                assertEquals(1, dialogs.get());
                assertEquals(2, statuses.size());
                assertEquals("Time: 00:00", label(content, activeLabel));
                assertEquals("Time: 01:00", label(content, otherLabel));
            } finally {
                view.stopClockUpdates();
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    private static void play(BoardController controller, String moves) {
        for (String move : moves.split(" ")) {
            controller.handleSquareClick(square(move.substring(0, 2)));
            controller.handleSquareClick(square(move.substring(2)));
        }
    }

    private static List<String> historyLabels(JPanel root, List<domain.state.Move> history) {
        List<String> notation = new ArrayList<>();
        for (domain.state.Move move : history) {
            notation.add(move.toAlgebraicNotation());
        }
        List<String> labels = new ArrayList<>();
        for (Component component : components(root)) {
            if (component instanceof JLabel && notation.contains(((JLabel) component).getText())) {
                labels.add(((JLabel) component).getText());
            }
        }
        assertEquals(notation, labels);
        return labels;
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

    private static String label(JPanel root, String name) {
        return ((JLabel) components(root).stream().filter(c -> name.equals(c.getName()))
                .findFirst().orElseThrow()).getText();
    }
}
