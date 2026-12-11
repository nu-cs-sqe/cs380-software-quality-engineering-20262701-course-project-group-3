package ui;

import domain.locale.I18n;
import domain.piece.PieceColor;
import domain.piece.PieceType;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;
import java.awt.FlowLayout;
import java.awt.Component;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * <u>PlayerPanel</u>
 * <p> A panel whose labels and captured pieces are arranged vertically.
 */
class PlayerPanelView extends ScalingPanelView {
    private static final int CAPTURED_ICON_SIZE = 18;
    private static final PieceType[] CAPTURED_DISPLAY_ORDER = {
        PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN
    };

    final JPanel captured = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    final PieceColor capturedColor; // color of the sprites shown here (the opponent's pieces)
    JLabel capturedTitle;
    Map<PieceType, Integer> capturedCounts = new HashMap<>();
    Runnable onRescale = () -> this.renderCaptured(capturedCounts);

    PlayerPanelView(Color textColor, PieceColor capturedColor) {
        super(textColor);
        this.capturedColor = capturedColor;
        captured.setOpaque(false);
    }

    @Override
    protected void onScaleChanged(double scale) {
        if (onRescale != null) {
            onRescale.run();
        }
    }

    void init(JLabel nameLabel, JLabel clockLabel) {
        style(nameLabel, 10, textColor);
        style(clockLabel, 10, textColor);

        capturedTitle = new JLabel(I18n.get().t("gameStatsView.capturedLabel"));
        style(capturedTitle, 10, textColor);
        captured.add(capturedTitle);
        captured.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(nameLabel);
        add(clockLabel);
        add(captured);
    }

    /**
     * Rebuilds a player's captured-pieces row. The pieces a player has captured
     * are the opponent's color, so capturedColor is the color of the sprites to draw.
     */
    void renderCaptured(Map<PieceType, Integer> capturedCounts) {
        this.capturedCounts = capturedCounts;

        JPanel row = captured;
        row.removeAll();
        row.add(capturedTitle);

        int size = Math.max(8, (int) Math.round(CAPTURED_ICON_SIZE * getScale()));

        for (PieceType type : CAPTURED_DISPLAY_ORDER) {
            int count = capturedCounts.getOrDefault(type, 0);
            if (count <= 0) {
                continue;
            }

            JLabel icon = new JLabel(new ImageIcon(
                    SpriteCache.getScaled(capturedColor, type, size)));
            if (count > 1) {
                icon.setText("x" + count);
                icon.setFont(capturedTitle.getFont()); // already rescaled by ScalingPanel
                icon.setForeground(textColor);
                icon.setHorizontalTextPosition(SwingConstants.RIGHT);
                icon.setIconTextGap(2);
            }
            row.add(icon);
        }

        row.revalidate();
        row.repaint();
    }
}
