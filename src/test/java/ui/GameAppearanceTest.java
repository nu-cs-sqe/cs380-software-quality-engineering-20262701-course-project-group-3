package ui;

import domain.TimeControl;
import domain.locale.I18n;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.Locale;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameAppearanceTest {
    @ParameterizedTest
    @CsvSource({"false", "true"})
    void createContentPanel_InitialTerminalAndReplay_UsesConsistentPalette(boolean french) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();
            I18n.get().setLocale(french ? Locale.FRENCH : Locale.ENGLISH);
            Main.Session old = Main.createSession("Alice", "Bob", TimeControl.UNTIMED, () -> 123L);
            try {
                JPanel content = old.statsView.createContentPanel(old.boardView);
                assertPalette(content, old.statsView);
                old.controller.resign();
                assertPalette(content, old.statsView);
                old.statsView.disposeSession();
                Main.Session fresh = Main.createSession("Alice", "Bob", TimeControl.UNTIMED,
                        () -> 456L);
                try {
                    assertPalette(fresh.statsView.createContentPanel(fresh.boardView),
                            fresh.statsView);
                } finally {
                    fresh.statsView.disposeSession();
                }
            } finally {
                old.statsView.disposeSession();
                I18n.get().setLocale(previous);
            }
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({"false, 0, Chess - Untimed", "false, 3, Chess - 3 min",
        "true, 0, Échecs - Sans limite de temps", "true, 3, Échecs - 3 min"})
    void t_MainTitle_LocalizesChessAndDuration(boolean french, int minutes, String expected) {
        I18n i18n = I18n.get();
        Locale previous = i18n.getLocale();
        try {
            i18n.setLocale(french ? Locale.FRENCH : Locale.ENGLISH);
            String duration = minutes == 0 ? i18n.t("main.untimedDuration")
                    : i18n.t("main.duration", minutes);
            assertEquals(expected, i18n.t("main.title", duration));
        } finally {
            i18n.setLocale(previous);
        }
    }

    private static void assertPalette(JPanel content, GameStatsView view) {
        Color purple = new Color(104, 76, 150);
        Color lavender = new Color(230, 220, 245);
        BorderLayout layout = (BorderLayout) content.getLayout();
        PlayerPanelView black = (PlayerPanelView) layout.getLayoutComponent(BorderLayout.NORTH);
        PlayerPanelView white = (PlayerPanelView) layout.getLayoutComponent(BorderLayout.SOUTH);
        assertEquals(purple, content.getBackground());
        assertEquals(purple, layout.getLayoutComponent(BorderLayout.CENTER).getBackground());
        assertEquals(purple, view.gameStatusLabel.getParent().getBackground());
        assertEquals(Color.WHITE, view.gameStatusLabel.getForeground());
        assertEquals(Color.WHITE, view.currentPlayerLabel.getForeground());
        assertEquals(lavender, white.getBackground());
        assertEquals(lavender, black.getBackground());
        assertEquals(Color.BLACK, white.capturedTitle.getForeground());
        assertEquals(Color.BLACK, black.capturedTitle.getForeground());
        assertEquals(PieceColor.BLACK, white.capturedColor);
        assertEquals(PieceColor.WHITE, black.capturedColor);
        // The captured count labels inherit the player text color.
        white.renderCaptured(Map.of(PieceType.PAWN, 2));
        black.renderCaptured(Map.of(PieceType.PAWN, 2));
        JLabel whiteCapture = (JLabel) white.captured.getComponent(1);
        JLabel blackCapture = (JLabel) black.captured.getComponent(1);
        assertEquals(Color.BLACK, whiteCapture.getForeground());
        assertEquals(Color.BLACK, blackCapture.getForeground());
        assertTrue(whiteCapture.getIcon() != null);
        assertTrue(blackCapture.getIcon() != null);
    }
}
