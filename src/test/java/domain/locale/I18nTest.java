package domain.locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

public class I18nTest {
    @AfterEach
    void ResetLocale() {
        I18n.get().setLocale(Locale.ENGLISH);
    }

    @Test
    public void SetLocale_English() {
        assertEquals(Locale.ENGLISH, I18n.get().getLocale());

        I18n.get().setLocale(Locale.ENGLISH);

        assertEquals(Locale.ENGLISH, I18n.get().getLocale());
    }

    @Test
    public void SetLocale_French() {
        assertEquals(Locale.ENGLISH, I18n.get().getLocale());

        I18n.get().setLocale(Locale.FRENCH);

        assertEquals(Locale.FRENCH, I18n.get().getLocale());
    }

    @Test
    public void SetLocale_German() {
        assertEquals(Locale.ENGLISH, I18n.get().getLocale());

        I18n.get().setLocale(Locale.GERMAN);

        assertEquals(Locale.GERMAN, I18n.get().getLocale());
    }

    @Test
    public void T_UnformattedText() {
        assertEquals("Welcome to our Chess Game!", I18n.get().t("welcome.welcomeLabel"));
    }

    @Test
    public void T_NonExistent_UnformattedText() {
        assertEquals("!welcome.randomKey!", I18n.get().t("welcome.randomKey"));
    }

    @Test
    public void T_Translated_UnformattedText() {
        I18n.get().setLocale(Locale.FRENCH);
        assertEquals("Bienvenue dans notre jeu d'échecs !", I18n.get().t("welcome.welcomeLabel"));
    }

    @Test
    public void T_NonExistent_Translated_UnformattedText() {
        I18n.get().setLocale(Locale.FRENCH);
        assertEquals("!welcome.randomKey!", I18n.get().t("welcome.randomKey"));
    }

    @Test
    public void T_Unsupported_UnformattedText() {
        I18n.get().setLocale(Locale.GERMAN);
        assertEquals("Welcome to our Chess Game!", I18n.get().t("welcome.welcomeLabel"));
    }

    @Test
    public void T_Unsupported_NonExistent_UnformattedText() {
        I18n.get().setLocale(Locale.GERMAN);
        assertEquals("!welcome.randomKey!", I18n.get().t("welcome.randomKey"));
    }

    @Test
    public void T_FormattedText_OnePlaceholder_OneArgument() {
        assertEquals("Player 1: Test Player", I18n.get().t("gameStatsView.player1Name", "Test Player"));
    }

    @Test
    public void T_FormattedText_OnePlaceholder_ZeroArguments() {
        assertEquals("Player 1: {0}", I18n.get().t("gameStatsView.player1Name"));
    }

    @Test
    public void T_FormattedText_OnePlaceholder_TwoArguments() {
        assertEquals("Player 1: Test Player 1", I18n.get().t("gameStatsView.player1Name", "Test Player 1", "Test Player 2"));
    }

    @Test
    void t_TerminalResultsAndClocks_LocalizesBothLanguages() {
        I18n i18n = I18n.get();
        Locale previous = i18n.getLocale();
        try {
            i18n.setLocale(Locale.ENGLISH);
            assertEquals("Timeout: Taylor wins", i18n.t("gameState.timeoutWin", "Taylor"));
            assertEquals("Timeout: draw", i18n.t("gameState.timeoutDraw"));
            assertEquals("Checkmate: Alex wins", i18n.t("gameState.checkmate", "Alex"));
            assertEquals("Stalemate: draw", i18n.t("gameState.stalemate"));
            assertEquals("Time: 00:00", i18n.t("gameStatsView.clockLabel", "00:00"));
            assertEquals("Time: 00:01", i18n.t("gameStatsView.clockLabel", "00:01"));
            i18n.setLocale(Locale.FRENCH);
            assertEquals("Temps écoulé : Taylor gagne", i18n.t("gameState.timeoutWin", "Taylor"));
            assertEquals("Temps écoulé : partie nulle", i18n.t("gameState.timeoutDraw"));
            assertEquals("Échec et mat : Alex gagne", i18n.t("gameState.checkmate", "Alex"));
            assertEquals("Pat : partie nulle", i18n.t("gameState.stalemate"));
            assertEquals("Temps : 00:00", i18n.t("gameStatsView.clockLabel", "00:00"));
            assertEquals("Temps : 00:01", i18n.t("gameStatsView.clockLabel", "00:01"));
        } finally {
            i18n.setLocale(previous);
        }
    }

    @Test
    void t_InsufficientMaterial_LocalizesBothLanguages() {
        I18n i18n = I18n.get();
        Locale previous = i18n.getLocale();
        try {
            i18n.setLocale(Locale.ENGLISH);
            assertEquals("Insufficient material: draw", i18n.t("gameState.insufficientMaterial"));
            i18n.setLocale(Locale.FRENCH);
            assertEquals("Matériel insuffisant : partie nulle",
                    i18n.t("gameState.insufficientMaterial"));
        } finally {
            i18n.setLocale(previous);
        }
    }

    @Test
    void t_MoveCountDraws_LocalizesBothLanguages() {
        I18n i18n = I18n.get();
        Locale previous = i18n.getLocale();
        try {
            i18n.setLocale(Locale.ENGLISH);
            assertEquals("Claim draw", i18n.t("gameStatsView.claimDraw"));
            assertEquals("Fifty-move rule: draw", i18n.t("gameState.fiftyMoveDraw"));
            assertEquals("Seventy-five-move rule: draw", i18n.t("gameState.seventyFiveMoveDraw"));
            i18n.setLocale(Locale.FRENCH);
            assertEquals("Réclamer la nulle", i18n.t("gameStatsView.claimDraw"));
            assertEquals("Règle des cinquante coups : partie nulle", i18n.t("gameState.fiftyMoveDraw"));
            assertEquals("Règle des soixante-quinze coups : partie nulle", i18n.t("gameState.seventyFiveMoveDraw"));
        } finally {
            i18n.setLocale(previous);
        }
    }

}
