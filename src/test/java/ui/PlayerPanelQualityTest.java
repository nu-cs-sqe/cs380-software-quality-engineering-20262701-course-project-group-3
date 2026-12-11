package ui;

import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.RepaintManager;
import javax.swing.SwingConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerPanelQualityTest {
    @Test
    void init_PlayerLabels_UsesConsistentStyles() {
        SwingTestSupport.onEventThread(() -> {
            PlayerPanel panel = new PlayerPanel(Color.BLACK, PieceColor.WHITE);
            JLabel name = new JLabel("Alice");
            JLabel clock = new JLabel("03:00");

            panel.init(name, clock);

            assertFalse(panel.captured.isOpaque());
            assertEquals(Component.LEFT_ALIGNMENT, panel.captured.getAlignmentX());
            for (JLabel label : new JLabel[]{name, clock, panel.capturedTitle}) {
                assertEquals(new Font("Arial", Font.BOLD, 10), label.getFont());
                assertEquals(Color.BLACK, label.getForeground());
                assertEquals(Component.LEFT_ALIGNMENT, label.getAlignmentX());
            }
            return null;
        });
    }

    @Test
    void renderCaptured_MultiplePieces_StylesCountAndRefreshesRow() {
        SwingTestSupport.onEventThread(() -> {
            PlayerPanel panel = new PlayerPanel(Color.BLACK, PieceColor.WHITE);
            panel.init(new JLabel("Alice"), new JLabel("03:00"));
            RepaintManager previous = RepaintManager.currentManager(panel);
            RowRepaintManager manager = new RowRepaintManager(panel.captured);
            RepaintManager.setCurrentManager(manager);
            try {
                panel.renderCaptured(Map.of(PieceType.PAWN, 2));

                JLabel count = (JLabel) panel.captured.getComponent(1);
                assertEquals("x2", count.getText());
                assertEquals(panel.capturedTitle.getFont(), count.getFont());
                assertEquals(SwingConstants.RIGHT, count.getHorizontalTextPosition());
                assertEquals(2, count.getIconTextGap());
                assertTrue(manager.invalidated);
                assertTrue(manager.repainted);
            } finally {
                RepaintManager.setCurrentManager(previous);
            }
            return null;
        });
    }

    @Test
    void onScaleChanged_MissingCallback_LeavesCapturedRowUnchanged() {
        SwingTestSupport.onEventThread(() -> {
            PlayerPanel panel = new PlayerPanel(Color.BLACK, PieceColor.WHITE);
            panel.init(new JLabel("Alice"), new JLabel("03:00"));
            panel.renderCaptured(Map.of(PieceType.PAWN, 1));
            Component icon = panel.captured.getComponent(1);
            panel.onRescale = null;

            panel.onScaleChanged(2.0);

            assertTrue(icon == panel.captured.getComponent(1));
            return null;
        });
    }

    private static final class RowRepaintManager extends RepaintManager {
        private final JComponent target;
        private boolean invalidated;
        private boolean repainted;

        RowRepaintManager(JComponent target) {
            this.target = target;
        }

        @Override
        public synchronized void addInvalidComponent(JComponent component) {
            if (component == target) {
                invalidated = true;
            }
            super.addInvalidComponent(component);
        }

        @Override
        public void addDirtyRegion(JComponent component, int x, int y, int width, int height) {
            if (component == target) {
                repainted = true;
            }
            super.addDirtyRegion(component, x, y, width, height);
        }
    }
}
