package domain.locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

public class LocaleComboBoxItemTest {
    private Locale originalLocale;
    private LocaleComboBoxItem english;

    @BeforeEach
    void setUp() {
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
        english = new LocaleComboBoxItem(Locale.ENGLISH);
    }

    @AfterEach
    void tearDown() {
        Locale.setDefault(originalLocale);
    }

    @Test
    void constructor_ValidLocale_CreatesItem() {
        assertDoesNotThrow(() -> new LocaleComboBoxItem(Locale.ENGLISH));
    }

    @Test
    void constructor_NullLocale_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new LocaleComboBoxItem(null));
    }

    @Test
    void getLocale_FrenchItem_ReturnsFrench() {
        assertEquals(Locale.FRENCH, new LocaleComboBoxItem(Locale.FRENCH).getLocale());
    }

    @Test
    void supported_ReturnsEnglishThenFrench() {
        assertArrayEquals(expectedSupported(), LocaleComboBoxItem.supported());
    }

    @Test
    void supported_ModifiedArray_DoesNotAffectNextCall() {
        LocaleComboBoxItem[] first = LocaleComboBoxItem.supported();
        first[0] = null;

        assertArrayEquals(expectedSupported(), LocaleComboBoxItem.supported());
    }

    @Test
    void toString_English_ReturnsEnglish() {
        assertEquals("English", english.toString());
    }

    @Test
    void toString_French_ReturnsFrench() {
        assertEquals("French", new LocaleComboBoxItem(Locale.FRENCH).toString());
    }

    @Test
    void toString_RootLocale_ReturnsEmptyString() {
        assertEquals("", new LocaleComboBoxItem(Locale.ROOT).toString());
    }

    @Test
    void equals_SameInstance_ReturnsTrue() {
        assertTrue(english.equals(english));
    }

    @Test
    void equals_EqualLocales_ReturnsTrue() {
        assertEquals(english, new LocaleComboBoxItem(Locale.ENGLISH));
    }

    @Test
    void equals_DifferentLocales_ReturnsFalse() {
        assertNotEquals(english, new LocaleComboBoxItem(Locale.FRENCH));
    }

    @Test
    void equals_Null_ReturnsFalse() {
        assertFalse(english.equals(null));
    }

    @Test
    void equals_DifferentClass_ReturnsFalse() {
        assertFalse(english.equals(Locale.ENGLISH));
    }

    @Test
    void equals_SameLanguageDifferentCountry_ReturnsFalse() {
        assertNotEquals(english, new LocaleComboBoxItem(Locale.US));
    }

    @Test
    void hashCode_EqualItems_ReturnsSameHashCode() {
        assertEquals(english.hashCode(), new LocaleComboBoxItem(Locale.ENGLISH).hashCode());
    }

    @Test
    void hashCode_MatchesLocaleHashCode() {
        assertEquals(Locale.ENGLISH.hashCode(), english.hashCode());
    }

    private static LocaleComboBoxItem[] expectedSupported() {
        return new LocaleComboBoxItem[] {
                new LocaleComboBoxItem(Locale.ENGLISH),
                new LocaleComboBoxItem(Locale.FRENCH)
        };
    }
}