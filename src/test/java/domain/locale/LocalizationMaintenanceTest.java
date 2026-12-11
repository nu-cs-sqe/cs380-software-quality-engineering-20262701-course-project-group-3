package domain.locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocalizationMaintenanceTest {
    @AfterEach
    void resetLocale() {
        I18n.get().setLocale(Locale.ENGLISH);
    }

    @Test
    void unsupportedLocale_UsesEnglishOnFrenchSystem() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.FRENCH);
            I18n.get().setLocale(Locale.GERMAN);
            assertEquals("Welcome to our Chess Game!", I18n.get().t("welcome.welcomeLabel"));
        } finally {
            Locale.setDefault(previous);
        }
    }
}
