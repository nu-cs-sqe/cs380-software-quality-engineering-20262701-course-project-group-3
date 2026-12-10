package ui;

import domain.Board;
import domain.GameClock;
import domain.TimeControl;
import domain.locale.I18n;
import domain.state.GameState;
import javax.swing.SwingUtilities;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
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
        showSetup();
    }

    private static void showSetup() {
        new WelcomeView(onceStart(Main::startGame)).setVisible(true);
    }

    static GameStartHandler onceStart(GameStartHandler start) {
        AtomicBoolean started = new AtomicBoolean();
        return (white, black, timeControl) -> {
            if (started.compareAndSet(false, true)) {
                start.start(white, black, timeControl);
            }
        };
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
        private final String white;
        private final String black;
        private final TimeControl timeControl;

        Session(String white, String black, TimeControl timeControl, LongSupplier nanoTimeSource) {
            this.white = white;
            this.black = black;
            this.timeControl = timeControl;
            board = new Board(true);
            clock = createStartedClock(timeControl, nanoTimeSource);
            state = new GameState(white, black, clock);
            controller = new BoardController(board, state);
            statsView = new GameStatsView(white, black, clock, controller);
            controller.addListener(statsView);
            boardView = new BoardView(controller);
        }

        void configureReplay(Runnable closeWindow, Runnable setup, GameStartHandler start) {
            statsView.configureReplayActions(() -> {
                closeWindow.run();
                setup.run();
            }, () -> {
                closeWindow.run();
                start.start(white, black, timeControl);
            });
        }
    }

    private static void startGame(String player1Name, String player2Name, TimeControl timeControl) {
        Session session = createSession(player1Name, player2Name, timeControl, System::nanoTime);
        MainView mainView = new MainView(session.boardView, session.statsView, timeControl);
        session.configureReplay(mainView::dispose, Main::showSetup, Main::startGame);
        mainView.setVisible(true);
        session.statsView.startClockUpdates();
    }
}
