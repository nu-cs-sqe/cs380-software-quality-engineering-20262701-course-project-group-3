package ui;

import domain.locale.I18n;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlayerPanelTest {
    private static final PieceType[] ORDER = {PieceType.QUEEN, PieceType.ROOK,
        PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN};

    @ParameterizedTest
    @CsvSource({"WHITE, 1", "BLACK, 1", "WHITE, 3", "BLACK, 3"})
    void renderCaptured_CountColorTypeAndRescale_MatchesSprites(PieceColor color, int count) {
        SwingTestSupport.onEventThread(() -> {
            PlayerPanelView panel = new PlayerPanelView(Color.WHITE, color);
            panel.init(new JLabel("Player"), new JLabel("Clock"));
            JPanel parent = new JPanel();
            parent.setSize(400, 400);
            parent.add(panel);
            assertEquals(I18n.get().t("gameStatsView.capturedLabel"), panel.capturedTitle.getText());
            assertCaptured(panel, Map.of(), 18);
            panel.renderCaptured(Map.of(PieceType.PAWN, 0));
            assertCaptured(panel, Map.of(), 18);
            Map<PieceType, Integer> counts = new EnumMap<>(PieceType.class);
            for (PieceType type : ORDER) {
                counts.put(type, count);
            }
            panel.renderCaptured(counts);
            assertCaptured(panel, counts, 18);
            Map<PieceType, Integer> replacement = Map.of(PieceType.ROOK, 1, PieceType.PAWN, 2,
                    PieceType.QUEEN, 0);
            panel.renderCaptured(replacement);
            assertCaptured(panel, replacement, 18);
            parent.addNotify();
            try {
                resize(parent, 100);
                assertCaptured(panel, replacement, 9);
                resize(parent, 800);
                assertCaptured(panel, replacement, 36);
                panel.renderCaptured(Map.of());
                assertCaptured(panel, Map.of(), 36);
            } finally {
                parent.removeNotify();
            }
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

    static void assertCaptured(PlayerPanelView panel, Map<PieceType, Integer> counts, int size) {
        assertSame(panel.capturedTitle, panel.captured.getComponent(0));
        int index = 1;
        for (PieceType type : ORDER) {
            int count = counts.getOrDefault(type, 0);
            if (count > 0) {
                JLabel label = (JLabel) panel.captured.getComponent(index++);
                ImageIcon icon = (ImageIcon) label.getIcon();
                assertEquals(size, icon.getIconWidth());
                assertEquals(size, icon.getIconHeight());
                assertSame(SpriteCache.getScaled(panel.capturedColor, type, size), icon.getImage());
                if (count > 1) {
                    assertEquals("x" + count, label.getText());
                } else {
                    assertTrue(label.getText() == null || label.getText().isEmpty());
                }
            }
        }
        assertEquals(index, panel.captured.getComponentCount());
    }
}
