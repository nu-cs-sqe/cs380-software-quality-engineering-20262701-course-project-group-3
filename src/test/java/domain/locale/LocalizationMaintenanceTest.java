package domain.locale;

import domain.PlayerNameValidator;
import domain.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void validateLength_FrenchOverLimit_FormatsError() {
        I18n.get().setLocale(Locale.FRENCH);
        ValidationException error = assertThrows(ValidationException.class,
                () -> PlayerNameValidator.validateLength("A".repeat(27), "Bob"));
        assertEquals("Le nom du joueur ne peut pas contenir plus de 26 caractères.",
                error.getErrors().get(ValidationException.Field.PLAYER_1));
    }
}
