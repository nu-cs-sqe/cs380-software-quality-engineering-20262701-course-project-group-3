package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.PanelUI;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ScalingPanelQualityTest {
    @Test
    void constructor_TransparentLookAndFeel_EnforcesPanelStyle() {
        SwingTestSupport.onEventThread(() -> {
            Object previous = UIManager.get("PanelUI");
            UIManager.put("PanelUI", TransparentPanelUI.class.getName());
            try {
                assertFalse(new JPanel().isOpaque());
                ScalingPanel panel = new ScalingPanel(Color.WHITE);
                JLabel label = new JLabel("Footer");
                label.setAlignmentX(Component.RIGHT_ALIGNMENT);

                panel.addFooterLabel(label, 17);

                assertTrue(panel.isOpaque());
                assertEquals(BoxLayout.Y_AXIS, ((BoxLayout) panel.getLayout()).getAxis());
                assertEquals(ScalingPanel.BACKGROUND_COLOR, panel.getBackground());
                assertEquals(new Font("Arial", Font.BOLD, 17), label.getFont());
                assertEquals(Component.LEFT_ALIGNMENT, label.getAlignmentX());
                assertEquals(Color.WHITE, label.getForeground());
                assertEquals(1.0, panel.getScale());
            } finally {
                UIManager.put("PanelUI", previous);
            }
            return null;
        });
    }

    @Test
    void addNotify_ResizeAndReattach_ManagesListenerAndScale() {
        SwingTestSupport.onEventThread(() -> {
            TrackingPanel panel = new TrackingPanel();
            JLabel label = new JLabel("Footer");
            panel.addFooterLabel(label, 18);
            JPanel parent = new JPanel();
            parent.setSize(800, 800);
            int initialListeners = parent.getComponentListeners().length;
            parent.add(panel);
            parent.addNotify();
            try {
                assertTrue(panel.isDisplayable());
                assertEquals(initialListeners + 1, parent.getComponentListeners().length);
                assertScale(panel, label, 2.0, 36, 16, 32);
                ComponentListener listener = parent.getComponentListeners()[initialListeners];
                int notifications = panel.notifications;

                resize(parent, 802);
                assertEquals(notifications, panel.notifications);
                assertScale(panel, label, 2.0, 36, 16, 32);
                resize(parent, 100);
                assertEquals(notifications + 1, panel.notifications);
                assertScale(panel, label, 0.5, 9, 4, 8);

                parent.remove(panel);
                assertFalse(panel.isDisplayable());
                assertEquals(initialListeners, parent.getComponentListeners().length);
                listener.componentResized(new ComponentEvent(parent,
                        ComponentEvent.COMPONENT_RESIZED));
                assertScale(panel, label, 0.5, 9, 4, 8);

                parent.setSize(400, 400);
                parent.add(panel);
                assertTrue(panel.isDisplayable());
                assertEquals(initialListeners + 1, parent.getComponentListeners().length);
                assertScale(panel, label, 1.0, 18, 8, 16);
            } finally {
                parent.removeNotify();
            }
            assertEquals(initialListeners, parent.getComponentListeners().length);
            return null;
        });
    }

    @Test
    void removeNotify_UnattachedOrUnregisteredParent_DoesNotLeakListener() {
        SwingTestSupport.onEventThread(() -> {
            ScalingPanel panel = new ScalingPanel(Color.WHITE);
            panel.addNotify();
            assertTrue(panel.isDisplayable());
            panel.removeNotify();
            assertFalse(panel.isDisplayable());

            JPanel parent = new JPanel();
            parent.add(panel);
            int initialListeners = parent.getComponentListeners().length;
            panel.removeNotify();
            assertEquals(initialListeners, parent.getComponentListeners().length);
            return null;
        });
    }

    private static void resize(JPanel parent, int size) {
        parent.setSize(size, size);
        ComponentEvent event = new ComponentEvent(parent, ComponentEvent.COMPONENT_RESIZED);
        for (ComponentListener listener : parent.getComponentListeners()) {
            listener.componentResized(event);
        }
    }

    private static void assertScale(ScalingPanel panel, JLabel label, double scale,
            int fontSize, int vertical, int horizontal) {
        assertEquals(scale, panel.getScale());
        assertEquals(fontSize, label.getFont().getSize());
        assertEquals(new Insets(vertical, horizontal, vertical, horizontal), panel.getInsets());
    }

    private static final class TrackingPanel extends ScalingPanel {
        private int notifications;

        TrackingPanel() {
            super(Color.WHITE);
        }

        @Override
        protected void onScaleChanged(double scale) {
            super.onScaleChanged(scale);
            notifications++;
        }
    }

    public static final class TransparentPanelUI extends PanelUI {
        public static ComponentUI createUI(JComponent component) {
            return new TransparentPanelUI();
        }

        @Override
        public void installUI(JComponent component) {
            component.setOpaque(false);
        }
    }
}
