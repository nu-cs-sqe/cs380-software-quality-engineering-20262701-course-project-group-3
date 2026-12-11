package domain.locale;

import domain.PlayerNameValidator;
import domain.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    @Test
    void supported_UsesResourceConfiguration() {
        Locale spanish = Locale.forLanguageTag("es");
        LocaleComboBoxItem[] items = LocaleComboBoxItem.supported();
        assertEquals(List.of(Locale.ENGLISH, Locale.FRENCH, spanish),
                Arrays.stream(items).map(LocaleComboBoxItem::getLocale)
                        .collect(Collectors.toList()));
        assertEquals("English", items[0].toString());
        assertEquals("français", items[1].toString());
        assertEquals("español", items[2].toString());
        I18n.get().setLocale(items[2].getLocale());
        assertEquals("Bienvenido al ajedrez", I18n.get().t("welcome.welcomeLabel"));
    }

    @Test
    void t_LanguageSelectionText_LocalizesBothLanguages() {
        I18n i18n = I18n.get();
        i18n.setLocale(Locale.ENGLISH);
        assertEquals("Language", i18n.t("language.title"));
        assertEquals("Select Language", i18n.t("language.prompt"));
        assertEquals("Continue", i18n.t("language.continue"));
        i18n.setLocale(Locale.FRENCH);
        assertEquals("Langue", i18n.t("language.title"));
        assertEquals("Choisir la langue", i18n.t("language.prompt"));
        assertEquals("Continuer", i18n.t("language.continue"));
    }

    @Test
    void bundles_EnglishAndFrench_HaveMatchingKeysAndFormats() throws IOException {
        Properties english = loadMessages("/i18n/messages.properties");
        Properties french = loadMessages("/i18n/messages_fr.properties");
        assertEquals(english.stringPropertyNames(), french.stringPropertyNames());
        for (String key : english.stringPropertyNames()) {
            String en = english.getProperty(key);
            String fr = french.getProperty(key);
            assertFalse(en.isBlank(), key);
            assertFalse(fr.isBlank(), key);
            if (en.contains("{") || fr.contains("{")) {
                assertEquals(new MessageFormat(en, Locale.ENGLISH).getFormatsByArgumentIndex().length,
                        new MessageFormat(fr, Locale.FRENCH).getFormatsByArgumentIndex().length, key);
            }
        }
    }

    private static Properties loadMessages(String path) throws IOException {
        Properties messages = new Properties();
        try (InputStreamReader reader = new InputStreamReader(Objects.requireNonNull(
                LocalizationMaintenanceTest.class.getResourceAsStream(path)), StandardCharsets.UTF_8)) {
            messages.load(reader);
        }
        return messages;
    }
}
