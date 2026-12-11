package domain.locale;

import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;

public class LocaleComboBoxItem {
    private final Locale locale;

    public LocaleComboBoxItem(Locale locale) {
        this.locale = Objects.requireNonNull(locale);
    }

    public Locale getLocale() {
        return locale;
    }

    public static LocaleComboBoxItem[] supported() {
        String languageTags = ResourceBundle.getBundle("i18n.locales", Locale.ROOT)
                .getString("supported.locales");
        return Arrays.stream(languageTags.split(","))
                .map(String::trim)
                .map(Locale::forLanguageTag)
                .map(LocaleComboBoxItem::new)
                .toArray(LocaleComboBoxItem[]::new);
    }

    @Override
    public String toString() {
        return locale.getDisplayName(locale);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof LocaleComboBoxItem && ((LocaleComboBoxItem) o).locale.equals(locale);
    }

    @Override
    public int hashCode() {
        return locale.hashCode();
    }
}
