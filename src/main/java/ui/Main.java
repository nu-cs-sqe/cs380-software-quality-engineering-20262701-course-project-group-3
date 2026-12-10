package ui;

import domain.Board;
import domain.GameClock;
import domain.TimeControl;
import domain.locale.I18n;
import domain.state.GameState;
import javax.swing.SwingUtilities;
import java.util.Locale;
import java.util.function.LongSupplier;

public class Main {

    public static void main(String[] args) {
        SpriteCache.preload();

        SwingUtilities.invokeLater(() -> {
            new LanguageSelectView(Main::showWelcome).setVisible(true);
        });
    }

    private static void showWelcome(Locale locale) {
        I18n.get().setLocale(locale);
        new WelcomeView(Main::startGame).setVisible(true);
    }
  
    static GameClock createStartedClock(TimeControl timeControl, LongSupplier nanoTimeSource) {
        GameClock clock = new GameClock(timeControl.getMinutesPerPlayer(), nanoTimeSource);
        clock.start();
        return clock;
    }

    private static void startGame(String player1Name, String player2Name, TimeControl timeControl) {
        Board board = new Board(true);

        GameClock clock = createStartedClock(
                timeControl, System::nanoTime);

        GameState gameState = new GameState(
                player1Name, player2Name, clock);

        BoardController controller = new BoardController(board, gameState);

        GameStatsView statsView = new GameStatsView(
                player1Name, player2Name, clock, controller);

        controller.addListener(statsView);

        BoardView boardView = new BoardView(controller);
        MainView mainView = new MainView(boardView, statsView, timeControl);

        mainView.setVisible(true);
        statsView.startClockUpdates();
    }
}