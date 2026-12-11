package ui;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JComponent;
import javax.swing.BoxLayout;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.Component;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * <u>ScalingPanel</u>
 * <p> A panel whose fonts and padding scale with the size of its parent container.
 *
 * <p> Components added through {@link #addFooterLabel} are
 * registered with a base font size and rescaled whenever the parent is resized.
 */
class ScalingPanelView extends JPanel {
    static final double MIN_SCALE = 0.5;

    private static final int BASE_SIZE = 400;
    static final Color BACKGROUND_COLOR = new Color(104, 76, 150); // NU Purple 80

    private final List<JComponent> labels = new ArrayList<>();
    private final List<Integer> baseSizes = new ArrayList<>();
    private transient ComponentAdapter parentListener;

    private double lastScale = -1;
    protected final Color textColor;

    /**
     * <u>ScalingPanel</u>
     * <p> Creates a panel that'll organize stats vertically.
     */
    ScalingPanelView(Color textColor) {
        this.textColor = textColor;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(true);
        setBackground(BACKGROUND_COLOR);
    }

    /**
     * <u>addFooterLabel</u>
     * <p> Used to add text to a panel (allows text to scale).
     */
    void addFooterLabel(JLabel label, int baseSize) {
        style(label, baseSize, Color.WHITE);
        add(label);
    }

    /**
     * <u>style</u>
     * <p> Applies the font, color, and alignment shared by all labels and registers
     * the label for scaling.
     */
    protected void style(JLabel label, int baseSize, Color textcolor) {
        label.setFont(new Font("Arial", Font.BOLD, baseSize));
        label.setForeground(textcolor);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        labels.add(label);
        baseSizes.add(baseSize);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        Container parent = getParent();
        if (parent != null) {
            if (parentListener == null) {
                parentListener = new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        applyScale();
                    }
                };
            }
            parent.addComponentListener(parentListener);
            applyScale();
        }
    }

    @Override
    public void removeNotify() {
        Container parent = getParent();
        if (parent != null && parentListener != null) {
            parent.removeComponentListener(parentListener);
        }
        super.removeNotify();
    }

    /**
     * <u>applyScale</u>
     * <p> Rescales all registered fonts and padding to match the parent's size.
     * Does nothing if the scale changed by less than 1%.
     */
    private void applyScale() {
        Container parent = getParent();
        if (parent == null){
            return;
        }

        double scale = computeScale(parent);
        if (Math.abs(scale - lastScale) < 0.01){
            return;
        }
        lastScale = scale;

        for (int i = 0; i < labels.size(); i++) {
            JComponent c = labels.get(i);
            c.setFont(c.getFont().deriveFont((float) Math.round(baseSizes.get(i) * scale)));
        }

        int pad = (int) Math.round(8 * scale);
        setBorder(new EmptyBorder(pad, pad * 2, pad, pad * 2));
        onScaleChanged(scale);
    }

    /**
     * <u>computeScale</u>
     * <p> Computes the scale factor from the parent's smaller dimension. Subclasses
     * override this to base scaling on something else.
     */
    double computeScale(Container parent) {
        int size = Math.min(parent.getWidth(), parent.getHeight());
        return Math.max(MIN_SCALE, size / (double) BASE_SIZE);
    }

    protected double getScale() {
        return lastScale > 0 ? lastScale : 1.0;
    }

    protected void onScaleChanged(double scale) {
    }
}
