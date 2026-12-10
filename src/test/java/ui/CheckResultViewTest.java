package ui;

import domain.Board;
import domain.GameClock;
import domain.Location;
import domain.locale.I18n;
import domain.piece.King;
import domain.piece.PieceColor;
import domain.piece.Queen;
import domain.piece.Rook;
import domain.state.CheckFixtures;
import domain.state.GameState;
import domain.state.MoveCountFixtures;
import domain.state.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.*;
import static ui.CheckControllerTest.play;

class CheckResultViewTest {
    @ParameterizedTest
    @CsvSource({"en, WHITE", "fr, WHITE", "en, BLACK", "fr, BLACK",
        "en, MATE_WHITE", "fr, MATE_WHITE", "en, MATE_BLACK", "fr, MATE_BLACK",
        "en, STALEMATE", "fr, STALEMATE", "en, MATERIAL", "fr, MATERIAL",
        "en, TIMEOUT_WHITE", "fr, TIMEOUT_WHITE", "en, TIMEOUT_BLACK", "fr, TIMEOUT_BLACK",
        "en, TIMEOUT_DRAW", "fr, TIMEOUT_DRAW", "en, CLAIM", "fr, CLAIM", "en, AUTO", "fr, AUTO"})
    void onMoveMade_CheckTransitions_UpdatesTextWithoutStoppingTimer(String language, String scenario) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(Locale.forLanguageTag(language));
            boolean french = language.equals("fr");
            String prefix = french ? "État de la partie : " : "Game Status: ";
            String live = prefix + (french ? "En cours" : "In progress");
            String check = prefix + (french ? "Échec" : "Check");
            AtomicLong time = new AtomicLong(123L);
            GameClock clock = new GameClock(1, time::get);
            GameState state = new GameState("Alex", "Taylor", clock);
            Board board = resultBoard(scenario);
            BoardController controller = new BoardController(board, state);
            GameStatsView view = new GameStatsView("Alex", "Taylor", clock, controller);
            try {
                controller.addListener(view);
                assertEquals(live, view.gameStatusLabel.getText());
                clock.start();
                view.startClockUpdates();
                assertTrue(view.isClockUpdatesRunning());
                if (scenario.equals("WHITE") || scenario.equals("BLACK")) {
                    boolean whiteChecked = scenario.equals("WHITE");
                    play(controller, state, CheckFixtures.checkingMoves(whiteChecked));
                    assertEquals(check, view.gameStatusLabel.getText());
                    assertEquals(Status.IN_PROGRESS, state.getStatus());
                    assertTrue(view.isClockUpdatesRunning());
                    GameStatsView late = new GameStatsView("Alex", "Taylor", clock, controller);
                    controller.addListener(late);
                    assertEquals(check, late.gameStatusLabel.getText());
                    int history = state.getMoveHistory().size();
                    controller.handleSquareClick(square(whiteChecked ? "a2" : "a7"));
                    controller.handleSquareClick(square(whiteChecked ? "a3" : "a6"));
                    assertEquals(history, state.getMoveHistory().size());
                    assertEquals(check, view.gameStatusLabel.getText());
                    play(controller, state, CheckFixtures.response(whiteChecked));
                    assertEquals(live, view.gameStatusLabel.getText());
                    assertEquals(live, late.gameStatusLabel.getText());
                    assertTrue(view.isClockUpdatesRunning());
                } else {
                    String result = finishScenario(scenario, french, controller, state, board, time);
                    assertTrue(state.isGameOver());
                    assertEquals(prefix + result, view.gameStatusLabel.getText());
                    assertEquals(Optional.empty(), controller.getCheckedKingLocation());
                    assertFalse(view.isClockUpdatesRunning());
                    int history = state.getMoveHistory().size();
                    long white = clock.getRemainingSeconds(PieceColor.WHITE);
                    long black = clock.getRemainingSeconds(PieceColor.BLACK);
                    time.addAndGet(90_000_000_000L);
                    view.refreshClocks();
                    controller.handleSquareClick(square("e2"));
                    view.startClockUpdates();
                    assertFalse(view.isClockUpdatesRunning());
                    assertEquals(history, state.getMoveHistory().size());
                    assertEquals(white, clock.getRemainingSeconds(PieceColor.WHITE));
                    assertEquals(black, clock.getRemainingSeconds(PieceColor.BLACK));
                    assertEquals(prefix + result, view.gameStatusLabel.getText());
                    GameStatsView late = new GameStatsView("Alex", "Taylor", clock, controller);
                    controller.addListener(late);
                    assertEquals(prefix + result, late.gameStatusLabel.getText());
                }
            } finally {
                view.stopClockUpdates();
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    private static Board resultBoard(String scenario) {
        switch (scenario) {
            case "STALEMATE":
                Board stale = new Board(false);
                stale.setPiece(square("a8"), new King(PieceColor.BLACK));
                stale.setPiece(square("c6"), new King(PieceColor.WHITE));
                stale.setPiece(square("b6"), new Queen(PieceColor.WHITE));
                return stale;
            case "MATERIAL":
                Board material = new Board(false);
                material.setPiece(square("g7"), new King(PieceColor.WHITE));
                material.setPiece(square("a8"), new King(PieceColor.BLACK));
                material.setPiece(square("h8"), new Rook(PieceColor.BLACK));
                return material;
            case "TIMEOUT_DRAW":
                Board draw = new Board(false);
                draw.setPiece(square("e1"), new King(PieceColor.WHITE));
                draw.setPiece(square("e8"), new King(PieceColor.BLACK));
                draw.setPiece(square("g5"), new Queen(PieceColor.WHITE));
                return draw;
            default:
                return new Board(true);
        }
    }

    private static String finishScenario(String scenario, boolean french, BoardController controller,
                                         GameState state, Board board, AtomicLong time) {
        switch (scenario) {
            case "MATE_WHITE":
                play(controller, state, "e2e4 e7e5 f1c4 b8c6 d1h5 g8f6 h5f7");
                assertEquals(Status.CHECKMATE, state.getStatus());
                assertEquals(Optional.of(PieceColor.WHITE), state.getWinner());
                return french ? "Échec et mat : Alex gagne" : "Checkmate: Alex wins";
            case "MATE_BLACK":
                play(controller, state, "f2f3 e7e5 g2g4 d8h4");
                assertEquals(Status.CHECKMATE, state.getStatus());
                assertEquals(Optional.of(PieceColor.BLACK), state.getWinner());
                return french ? "Échec et mat : Taylor gagne" : "Checkmate: Taylor wins";
            case "STALEMATE":
                play(controller, state, "b6c7");
                assertEquals(Status.STALEMATE, state.getStatus());
                return french ? "Pat : partie nulle" : "Stalemate: draw";
            case "MATERIAL":
                play(controller, state, "g7h8");
                assertEquals(Status.INSUFFICIENT_MATERIAL, state.getStatus());
                return french ? "Matériel insuffisant : partie nulle" : "Insufficient material: draw";
            case "TIMEOUT_WHITE":
            case "TIMEOUT_BLACK":
                boolean whiteFlags = scenario.equals("TIMEOUT_WHITE");
                play(controller, state, CheckFixtures.checkingMoves(whiteFlags));
                time.addAndGet(60_000_000_000L);
                assertTrue(controller.checkTimeout());
                assertEquals(Status.TIMEOUT, state.getStatus());
                assertEquals(Optional.of(whiteFlags ? PieceColor.BLACK : PieceColor.WHITE), state.getWinner());
                String winner = whiteFlags ? "Taylor" : "Alex";
                return french ? "Temps écoulé : " + winner + " gagne" : "Timeout: " + winner + " wins";
            case "TIMEOUT_DRAW":
                time.addAndGet(60_000_000_000L);
                assertTrue(controller.checkTimeout());
                assertEquals(Status.TIMEOUT, state.getStatus());
                assertEquals(Optional.empty(), state.getWinner());
                return french ? "Temps écoulé : partie nulle" : "Timeout: draw";
            case "CLAIM":
            case "AUTO":
                boolean claim = scenario.equals("CLAIM");
                int count = claim ? 100 : 150;
                for (int i = 0; i < count; i++) {
                    Location[] move = MoveCountFixtures.nextQuietMove(board, state);
                    controller.handleSquareClick(move[0]);
                    controller.handleSquareClick(move[1]);
                    assertEquals(i + 1, state.getHalfmoveClock());
                }
                if (claim) {
                    assertTrue(controller.claimFiftyMoveDraw());
                    assertEquals(Status.FIFTY_MOVE_DRAW, state.getStatus());
                    return french ? "Règle des cinquante coups : partie nulle" : "Fifty-move rule: draw";
                }
                assertEquals(Status.SEVENTY_FIVE_MOVE_DRAW, state.getStatus());
                return french ? "Règle des soixante-quinze coups : partie nulle" : "Seventy-five-move rule: draw";
            default:
                throw new AssertionError(scenario);
        }
    }
}
