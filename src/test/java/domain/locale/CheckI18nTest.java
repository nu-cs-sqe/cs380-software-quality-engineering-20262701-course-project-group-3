package domain.locale;

import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckI18nTest {
    @Test
    void t_CheckStatus_LocalizesBothLanguages() {
        I18n i18n = I18n.get();
        Locale previous = i18n.getLocale();
        try {
            i18n.setLocale(Locale.ENGLISH);
            assertEquals("Check", i18n.t("gameState.check"));
            i18n.setLocale(Locale.FRENCH);
            assertEquals("Échec", i18n.t("gameState.check"));
        } finally {
            i18n.setLocale(previous);
        }
    }
}
