
package ui;

import domain.GameClock;
import domain.locale.I18n;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.state.Move;
import domain.state.Status;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.KeyboardFocusManager;
import java.util.List;
import java.awt.Component;
import java.awt.BorderLayout;
import javax.swing.Timer;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;
import java.util.Map;
import java.util.Objects;

/**
 * <u>GameStatsView</u>
 * <p> This builds and updates the player information panels around the chess board.
 * The view is split into three panels: <ul>
 *   <li> Black player panel (top)
 *   <li> White player panel (bottom)
 *   <li> History panel (right of the board)
 * </ul>
 * <p> All text and padding scale with the window size so the panels stay consistent
 * with {@link BoardView}. This class is NOT itself a Swing component. Callers use
 * {@link #createContentPanel(Component)} to assemble the game display.
 */
public final class GameStatsView implements GameStateListener {
    private static final int HISTORY_BASE_WIDTH = 200;
    private static final int MOVE_FONT_SIZE = 14;
    private static final Color PLAYER_BACKGROUND_COLOR = new Color(230, 220, 245);

    private final JPanel moveGrid = new JPanel(new GridLayout(0, 3, 8, 2));
    private final JScrollPane moveScrollPane;

    public JLabel currentPlayerLabel;
    public JLabel gameStatusLabel;

    @FunctionalInterface
    interface DrawDialog {
        int show(String title, String prompt, String[] options);
    }

    private final JButton claimDrawButton = new JButton();
    private final JButton offerDrawButton = new JButton();
    private final GameClock clock;
    private final BoardController controller;
    private final String whitePlayerName;
    private final String blackPlayerName;
    private Status status = Status.IN_PROGRESS;
    private final JLabel whiteClockLabel;
    private final JLabel blackClockLabel;
    private Timer clockRefreshTimer;
    private boolean disposed;
    private final JButton newGameButton = new JButton();
    private final JButton rematchButton = new JButton();
    private Runnable newGameAction;
    private Runnable rematchAction;

    private final PlayerPanelView whitePanel = new PlayerPanelView(Color.BLACK, PieceColor.BLACK);
    private final PlayerPanelView blackPanel = new PlayerPanelView(Color.BLACK, PieceColor.WHITE);
    private final JButton resignButton = new JButton(
            I18n.get().t("gameStatsView.resignButton"));

    private final ScalingPanelView historyPanel = new ScalingPanelView(Color.WHITE) {
        @Override
        double computeScale(Container parent) {
            int board = boardSide(parent.getWidth(), parent.getHeight());
            double widthScale = (parent.getWidth() - board) / (double) HISTORY_BASE_WIDTH;
            return Math.max(MIN_SCALE, Math.min(super.computeScale(parent), widthScale));
        }

        @Override
        protected void onScaleChanged(double scale) {
            float size = Math.round(MOVE_FONT_SIZE * scale);
            for (Component cell : moveGrid.getComponents()) {
                cell.setFont(cell.getFont().deriveFont(size));
            }
            moveGrid.revalidate();
            moveGrid.repaint();
        }
    };
    static final double HISTORY_TO_BOARD_RATIO = 0.5; // history width relative to board side

    void startClockUpdates() {
        if (disposed || !clock.isTimed() || status != Status.IN_PROGRESS) {
            return;
        }

        if (clockRefreshTimer == null) {
            clockRefreshTimer = new Timer(200, event -> refreshClocks());
        }

        clockRefreshTimer.start();
    }

    void stopClockUpdates() {
        if (clockRefreshTimer != null) {
            clockRefreshTimer.stop();
        }
    }

    /** Releases this session without changing its recorded game result. */
    void disposeSession() {
        if (disposed) {
            return;
        }
        disposed = true;
        updateReplayButtons();
        newGameAction = null;
        rematchAction = null;
        claimDrawButton.setEnabled(false);
        offerDrawButton.setEnabled(false);
        resignButton.setEnabled(false);
        stopClockUpdates();
        clock.pause();
        if (controller != null) {
            controller.deactivate();
        }
    }

    void configureReplayActions(Runnable newGame, Runnable rematch) {
        newGameAction = Objects.requireNonNull(newGame);
        rematchAction = Objects.requireNonNull(rematch);
        updateReplayButtons();
    }

    private boolean canReplay() {
        return !disposed && controller != null && status != Status.IN_PROGRESS
                && newGameAction != null && rematchAction != null;
    }

    private void updateReplayButtons() {
        boolean available = canReplay();
        newGameButton.setEnabled(available);
        rematchButton.setEnabled(available);
        newGameButton.setVisible(available);
        rematchButton.setVisible(available);
    }

    private void replay(Runnable action) {
        if (!canReplay()) {
            return;
        }
        disposeSession();
        action.run();
    }

    /**
     * <u>boardSide</u>
     * <p> Computes the largest board side length that fits alongside the history panel.
     * The result is rounded down to a multiple of 8 to make tile sizes whole numbers.
     */
    static int boardSide(int width, int height) {
        int side = Math.min(height, (int) (width / (1 + HISTORY_TO_BOARD_RATIO)));
        return Math.max(0, side / 8 * 8);
    }

    /**
     * <u>GameStatsView</u>
     * <p> Creates the player panels and history panel.
     */
    public GameStatsView(String player1Name, String player2Name, GameClock clock) {
        this(player1Name, player2Name, clock, null);
    }

    public GameStatsView(String player1Name, String player2Name, GameClock clock,
                         BoardController controller) {
        this(player1Name, player2Name, clock, controller,
                (title, prompt, options) -> JOptionPane.showOptionDialog(
                        KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow(),
                        prompt, title, JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                        null, options, options[1]));
    }

    GameStatsView(String player1Name, String player2Name, GameClock clock,
                  BoardController controller, DrawDialog drawDialog) {
        Objects.requireNonNull(drawDialog);
        if (clock == null) {
            throw new IllegalArgumentException("Game clock cannot be null.");
        }

        this.clock = clock;
        this.controller = controller;
        whitePlayerName = player1Name;
        blackPlayerName = player2Name;

        // Both player panels use a light background for captured-piece contrast.
        blackPanel.setBackground(PLAYER_BACKGROUND_COLOR);
        whitePanel.setBackground(PLAYER_BACKGROUND_COLOR);

        // Black (top)
        blackClockLabel = new JLabel(I18n.get().t("gameStatsView.clockLabel",
                ClockTimeFormatter.format(clock.getRemainingSeconds(PieceColor.BLACK))));
        blackClockLabel.setName("blackClockLabel");
        JLabel player2Label = new JLabel(I18n.get().t("gameStatsView.player2Name", player2Name));
        blackPanel.init(player2Label, blackClockLabel);

        // White (bottom)
        whiteClockLabel = new JLabel(I18n.get().t("gameStatsView.clockLabel",
                ClockTimeFormatter.format(clock.getRemainingSeconds(PieceColor.WHITE))));
        whiteClockLabel.setName("whiteClockLabel");
        JLabel player1Label = new JLabel(I18n.get().t("gameStatsView.player1Name", player1Name));
        whitePanel.init(player1Label, whiteClockLabel);

        currentPlayerLabel = new JLabel();
        gameStatusLabel = new JLabel();
        historyPanel.addFooterLabel(currentPlayerLabel, 14);
        historyPanel.addFooterLabel(gameStatusLabel, 14);
        claimDrawButton.setText(I18n.get().t("gameStatsView.claimDraw"));
        claimDrawButton.setName("claimDrawButton");
        claimDrawButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (controller != null) {
            claimDrawButton.addActionListener(event -> controller.claimFiftyMoveDraw());
        }
        historyPanel.add(claimDrawButton);
        updateClaimButton();

        offerDrawButton.setText(I18n.get().t("gameStatsView.offerDraw"));
        offerDrawButton.setName("offerDrawButton");
        offerDrawButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (controller != null) {
            offerDrawButton.addActionListener(event -> controller.offerDraw(offerer ->
                    confirmDraw(drawDialog, offerer)));
        }
        historyPanel.add(offerDrawButton);
        updateOfferDrawButton();

        moveGrid.setOpaque(false);

        // NORTH keeps rows at their natural height instead of stretching to fill the viewport
        JPanel moveListWrapper = new JPanel(new BorderLayout());
        moveListWrapper.setOpaque(false);
        moveListWrapper.add(moveGrid, BorderLayout.NORTH);

        moveScrollPane = new JScrollPane(moveListWrapper);
        moveScrollPane.setBorder(null);
        moveScrollPane.setOpaque(false);
        moveScrollPane.getViewport().setOpaque(false);
        moveScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        moveScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        moveScrollPane.setPreferredSize(new java.awt.Dimension(1, 1));
        historyPanel.add(moveScrollPane);

        resignButton.addActionListener(event -> {
            if (controller != null && status == Status.IN_PROGRESS) {
                controller.resign();
            }
        });

        historyPanel.add(resignButton);
        newGameButton.setName("newGameButton");
        newGameButton.setText(I18n.get().t("gameStatsView.newGame"));
        newGameButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        newGameButton.addActionListener(event -> replay(newGameAction));
        historyPanel.add(newGameButton);
        rematchButton.setName("rematchButton");
        rematchButton.setText(I18n.get().t("gameStatsView.rematch"));
        rematchButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        rematchButton.addActionListener(event -> replay(rematchAction));
        historyPanel.add(rematchButton);
        updateReplayButtons();
    }

    /**
     * Refreshes both clock labels using the current remaining times.
     * Must be called on the Swing Event Dispatch Thread.
     */
    void refreshClocks() {
        if (disposed) {
            return;
        }
        if (controller != null) {
            controller.checkTimeout();
        }
        updateClockLabels();
    }

    private void updateClockLabels() {
        whiteClockLabel.setText(I18n.get().t("gameStatsView.clockLabel",
                ClockTimeFormatter.format(clock.getRemainingSeconds(PieceColor.WHITE))));
        blackClockLabel.setText(I18n.get().t("gameStatsView.clockLabel",
                ClockTimeFormatter.format(clock.getRemainingSeconds(PieceColor.BLACK))));
    }



    /**
     * Returns whether the GUI clock refresh timer is running.
     */
    boolean isClockUpdatesRunning() {
        return clockRefreshTimer != null && clockRefreshTimer.isRunning();
    }

    /**
     * <u>createContentPanel</u>
     * <p> Assembles the board, player information, and history panels.
     */
    public JPanel createContentPanel(Component boardView) {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(ScalingPanelView.BACKGROUND_COLOR);

        content.add(blackPanel, BorderLayout.NORTH);

        JPanel center = new JPanel(
                new MainView.BoardWithHistoryLayout(boardView, historyPanel)
        );
        center.setBackground(ScalingPanelView.BACKGROUND_COLOR);
        center.add(boardView);
        center.add(historyPanel);
        content.add(center, BorderLayout.CENTER);

        content.add(whitePanel, BorderLayout.SOUTH);

        return content;
    }

    /**
     * <u>onGameStatusChanged</u>
     * <p> Updates the current status label when the game status changes
     */
    public void onGameStatusChanged(Status status) {
        this.status = status;
        updateReplayButtons();
        updateClaimButton();
        updateOfferDrawButton();
        updateStatusLabel();
        if (status != Status.IN_PROGRESS) {
            stopClockUpdates();
            updateClockLabels();
        }

    }

    private void updateStatusLabel() {
        gameStatusLabel.setText(I18n.get().t("gameStatsView.gameStatusLabel", statusText(status)));
    }

    private String statusText(Status gameStatus) {
        I18n i18n = I18n.get();
        if (gameStatus == Status.TIMEOUT && controller != null) {
            return controller.getWinner()
                    .map(color -> i18n.t("gameState.timeoutWin", playerName(color)))
                    .orElseGet(() -> i18n.t("gameState.timeoutDraw"));
        }
        if (gameStatus == Status.CHECKMATE && controller != null) {
            return controller.getWinner()
                    .map(color -> i18n.t("gameState.checkmate", playerName(color)))
                    .orElseGet(() -> i18n.t("gameState.complete"));
        }
        if (gameStatus == Status.RESIGNATION && controller != null) {
            return controller.getWinner()
                    .map(color -> i18n.t("gameState.resignation", playerName(color)))
                    .orElseGet(() -> i18n.t("gameState.resignationDraw"));
        }
        if (gameStatus == Status.DRAW_AGREEMENT) {
            return i18n.t("gameState.drawAgreement");
        }
        if (gameStatus == Status.STALEMATE) {
            return i18n.t("gameState.stalemate");
        }
        if (gameStatus == Status.INSUFFICIENT_MATERIAL) {
            return i18n.t("gameState.insufficientMaterial");
        }
        if (gameStatus == Status.FIFTY_MOVE_DRAW) {
            return i18n.t("gameState.fiftyMoveDraw");
        }
        if (gameStatus == Status.SEVENTY_FIVE_MOVE_DRAW) {
            return i18n.t("gameState.seventyFiveMoveDraw");
        }
        if (gameStatus == Status.IN_PROGRESS && controller != null
                && controller.getCheckedKingLocation().isPresent()) {
            return i18n.t("gameState.check");
        }
        return gameStatus == Status.IN_PROGRESS
                ? i18n.t("gameState.inProgress") : i18n.t("gameState.complete");
    }

    private void updateClaimButton() {
        claimDrawButton.setEnabled(controller != null && controller.canClaimFiftyMoveDraw());
    }

    private void updateOfferDrawButton() {
        offerDrawButton.setEnabled(controller != null && status == Status.IN_PROGRESS);
    }

    private boolean confirmDraw(DrawDialog dialog, PieceColor offerer) {
        I18n i18n = I18n.get();
        PieceColor opponent = offerer == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
        String[] options = {i18n.t("drawAgreement.accept"), i18n.t("drawAgreement.decline")};
        return dialog.show(i18n.t("drawAgreement.title"),
                i18n.t("drawAgreement.prompt", drawPlayer(offerer), drawPlayer(opponent)),
                options) == 0;
    }

    private String drawPlayer(PieceColor color) {
        return I18n.get().t(color == PieceColor.WHITE ? "drawAgreement.white"
                : "drawAgreement.black", playerName(color));
    }

    private String playerName(PieceColor color) {
        return color == PieceColor.WHITE ? whitePlayerName : blackPlayerName;
    }

    /**
     * <u>onTurnChanged</u>
     * <p> Updates the current player label when the turn changes.
     */
    @Override
    public void onTurnChanged(String activePlayerName) {
        updateClaimButton();
        currentPlayerLabel.setText(I18n.get()
                .t("gameStatsView.currentPlayerLabel", activePlayerName));
    }

    /**
     * <u>onMoveMade</u>
     * <p> Updates history panel to show list of made moves
     */
    public void onMoveMade(List<Move> moveHistory,
                           Map<PieceType, Integer> piecesCapturedByWhitePlayer,
                           Map<PieceType, Integer> piecesCapturedByBlackPlayer) {
        updateStatusLabel();
        moveGrid.removeAll();

        for (int i = 0; i < moveHistory.size(); i++) {
            if (i % 2 == 0) {
                moveGrid.add(moveCell((i / 2 + 1) + ".", true)); // move number, before white's move
            }
            moveGrid.add(moveCell(moveHistory.get(i).toAlgebraicNotation(), false));
        }

        moveGrid.revalidate();
        moveGrid.repaint();

        // scroll to the newest move once layout has run
        SwingUtilities.invokeLater(() -> {
            if (disposed) {
                return;
            }
            var bar = moveScrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });

        whitePanel.renderCaptured(piecesCapturedByWhitePlayer);
        blackPanel.renderCaptured(piecesCapturedByBlackPlayer);
    }

    private JLabel moveCell(String text, boolean bold) {
        JLabel cell = new JLabel(text);
        cell.setForeground(Color.WHITE);
        cell.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN,
                (int) Math.round(MOVE_FONT_SIZE * historyPanel.getScale())));
        return cell;
    }
}
