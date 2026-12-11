package domain.locale;

import java.util.Locale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocaleComboBoxItemTest {

    @Test
    void constructor_ValidAndNullLocale_EnforcesContract() {
        LocaleComboBoxItem english = new LocaleComboBoxItem(Locale.ENGLISH);
        LocaleComboBoxItem french = new LocaleComboBoxItem(Locale.FRENCH);

        assertEquals(Locale.ENGLISH, english.getLocale());
        assertEquals(Locale.FRENCH, french.getLocale());
        assertEquals("English", english.toString());
        assertEquals(Locale.FRENCH.getDisplayName(Locale.FRENCH), french.toString());
        assertThrows(NullPointerException.class, () -> new LocaleComboBoxItem(null));
    }

    @Test
    void equals_LocalePartitions_UsesLocaleValue() {
        LocaleComboBoxItem english = new LocaleComboBoxItem(Locale.ENGLISH);
        LocaleComboBoxItem equal = new LocaleComboBoxItem(Locale.forLanguageTag("en"));
        LocaleComboBoxItem french = new LocaleComboBoxItem(Locale.FRENCH);

        assertTrue(english.equals(english));
        assertEquals(english, equal);
        assertEquals(equal, english);
        assertNotEquals(english, french);
        assertFalse(english.equals(null));
        assertFalse(english.equals(Locale.ENGLISH));
        assertEquals(english.hashCode(), equal.hashCode());
        assertEquals(Locale.ENGLISH.hashCode(), english.hashCode());
        assertEquals(Locale.FRENCH.hashCode(), french.hashCode());
    }
}
