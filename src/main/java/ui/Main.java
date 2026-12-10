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

    static Session createSession(String white, String black, TimeControl timeControl,
                                 LongSupplier nanoTimeSource) {
        return new Session(white, black, timeControl, nanoTimeSource);
    }

    static final class Session {
        final Board board;
        final GameClock clock;
        final GameState state;
        final BoardController controller;
        final GameStatsView statsView;
        final BoardView boardView;

        Session(String white, String black, TimeControl timeControl, LongSupplier nanoTimeSource) {
            board = new Board(true);
            clock = createStartedClock(timeControl, nanoTimeSource);
            state = new GameState(white, black, clock);
            controller = new BoardController(board, state);
            statsView = new GameStatsView(white, black, clock, controller);
            controller.addListener(statsView);
            boardView = new BoardView(controller);
        }
    }

    private static void startGame(String player1Name, String player2Name, TimeControl timeControl) {
        Session session = createSession(player1Name, player2Name, timeControl, System::nanoTime);
        MainView mainView = new MainView(session.boardView, session.statsView, timeControl);
        mainView.setVisible(true);
        session.statsView.startClockUpdates();
    }
}
