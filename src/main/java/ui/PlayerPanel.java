package ui;

import domain.locale.I18n;
import domain.piece.PieceColor;
import domain.piece.PieceType;

import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.FlowLayout;
import java.awt.Component;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * <u>PlayerPanel</u>
 * <p> A panel whose labels and captured pieces are arranged vertically.
 */
class PlayerPanel extends ScalingPanel {
    final JPanel captured = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    final PieceColor capturedColor; // color of the sprites shown here (the opponent's pieces)
    JLabel capturedTitle;
    Map<PieceType, Integer> capturedCounts = new HashMap<>();
    Runnable onRescale;

    PlayerPanel(Color textColor, PieceColor capturedColor) {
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
}
