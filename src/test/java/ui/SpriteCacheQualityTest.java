package ui;

import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpriteCacheQualityTest {
    @Test
    void get_TurkishSystemLocale_LoadsInvariantResourceName() throws ReflectiveOperationException {
        synchronized (SpriteCache.class) {
            Locale previous = Locale.getDefault();
            clearCaches();
            try {
                Locale.setDefault(Locale.forLanguageTag("tr-TR"));

                BufferedImage sprite = SpriteCache.get(PieceColor.WHITE, PieceType.KING);

                assertTrue(sprite.getWidth() > 0);
                assertTrue(sprite.getHeight() > 0);
            } finally {
                Locale.setDefault(previous);
                clearCaches();
            }
        }
    }

    private static Map<?, ?> cache(String name) throws ReflectiveOperationException {
        Field field = SpriteCache.class.getDeclaredField(name);
        field.setAccessible(true);
        return (Map<?, ?>) field.get(null);
    }

    private static void clearCaches() throws ReflectiveOperationException {
        cache("ORIGINALS").clear();
        cache("SCALED").clear();
    }
}
