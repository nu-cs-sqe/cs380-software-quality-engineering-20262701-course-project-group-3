
package ui;

import domain.TimeControl;
import domain.locale.I18n;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager;
import javax.swing.JFrame;

/**
 * <u>MainView</u>
 * <p> The main window of the chess game. It arranges the black player panel (top),
 * the board with the history panel (center), and the white player panel (bottom).
 *
 * <p> The board and history panel are placed by {@link BoardWithHistoryLayout} so the
 * history panel stays flush against the board and fills the remaining width.
 */
public class MainView extends JFrame {

    private final GameStatsView gameStatsView;

    /**
     * <u>MainView</u>
     * <p> Creates the window and places the board and the stats panels in it.
     */
    public MainView(BoardView boardView,
                    GameStatsView gameStatsView,
                    TimeControl timeControl) {
        this.gameStatsView = gameStatsView;

        configureMainView(timeControl);
        add(gameStatsView.createContentPanel(boardView), BorderLayout.CENTER);
        validate();
    }

    /**
     * Releases session resources before disposing of the game window.
     */
    @Override
    public void dispose() {
        if (gameStatsView != null) {
            gameStatsView.disposeSession();
        }
        super.dispose();
    }

    /**
     * <u>configureMainView</u>
     * <p> Sets the window title, close behavior, size, and position.
     */
    private void configureMainView(TimeControl timeControl) {
        String duration = timeControl.getMinutesPerPlayer() == 0
                ? I18n.get().t("main.untimedDuration")
                : I18n.get().t("main.duration", timeControl.getMinutesPerPlayer());

        setTitle(I18n.get().t("main.title", duration));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 800);
        setLocationRelativeTo(null);
    }

    /**
     * <u>BoardWithHistoryLayout</u>
     * <p> A layout manager that places a square board on the left and a history panel
     * directly to its right. The history panel matches the board's height and fills
     * the rest of the width.
     */
    static class BoardWithHistoryLayout implements LayoutManager {
        private final Component board;
        private final Component history;

        /**
         * <u>BoardWithHistoryLayout</u>
         * <p> Creates a layout that manages the given board and history components.
         */
        BoardWithHistoryLayout(Component board, Component history) {
            this.board = board;
            this.history = history;
        }

        /**
         * <u>layoutContainer</u>
         * <p> Sizes the board as the largest square that fits, centers it vertically,
         * and gives the history panel the same height and all remaining width.
         */
        @Override
        public void layoutContainer(Container parent) {
            int side = GameStatsView.boardSide(
                    parent.getWidth(), parent.getHeight());
            int y = (parent.getHeight() - side) / 2;
            board.setBounds(0, y, side, side);

            // Same top and height as the board, width fills everything to the right.
            history.setBounds(side, y, parent.getWidth() - side, side);
        }

        /**
         * <u>preferredLayoutSize</u>
         * <p> Returns the board's preferred size, widened to leave room for the history panel.
         */
        @Override
        public Dimension preferredLayoutSize(Container parent) {
            Dimension b = board.getPreferredSize();
            int width = (int) (b.width * (1 + GameStatsView.HISTORY_TO_BOARD_RATIO));
            return new Dimension(width, b.height);
        }

        /**
         * <u>minimumLayoutSize</u>
         * <p> Returns zero size, so the container can shrink freely.
         */
        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return new Dimension(0, 0);
        }

        /** NOT USED: Just here to fulfill interface requirements. */
        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        /** NOT USED: Just here to fulfill interface requirements. */
        @Override
        public void removeLayoutComponent(Component comp) {
        }
    }
}
