package ui;

import domain.piece.PieceColor;
import domain.piece.PieceType;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.swing.ImageIcon;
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

    @Test
    void preload_AllPieceTypes_CachesOriginalsAndScaledSizes() throws ReflectiveOperationException {
        synchronized (SpriteCache.class) {
            clearCaches();
            try {
                SpriteCache.preload();
                Map<?, ?> originals = cache("ORIGINALS");
                assertEquals(PieceColor.values().length, originals.size());
                for (PieceColor color : PieceColor.values()) {
                    Map<?, ?> pieces = (Map<?, ?>) originals.get(color);
                    assertEquals(PieceType.values().length, pieces.size());
                    for (PieceType type : PieceType.values()) {
                        BufferedImage image = SpriteCache.get(color, type);
                        assertTrue(image == pieces.get(type));
                        assertTrue(image.getWidth() > 0);
                        assertTrue(image.getHeight() > 0);
                        Image small = SpriteCache.getScaled(color, type, 18);
                        Image large = SpriteCache.getScaled(color, type, 36);
                        assertTrue(small == SpriteCache.getScaled(color, type, 18));
                        assertFalse(small == large);
                        assertEquals(18, new ImageIcon(small).getIconWidth());
                        assertEquals(36, new ImageIcon(large).getIconHeight());
                    }
                }
            } finally {
                clearCaches();
            }
        }
    }

    @Test
    void readSprite_MissingResource_ThrowsDescriptiveException() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> SpriteCache.readSprite(null, "missing.png"));

        assertTrue(exception.getMessage().contains("missing.png"));
    }

    @Test
    void readSprite_ValidResource_DecodesImage() {
        InputStream resource = SpriteCache.class.getClassLoader()
                .getResourceAsStream("sprites/white_king.png");

        BufferedImage image = SpriteCache.readSprite(resource, "sprites/white_king.png");

        assertTrue(image.getWidth() > 0);
        assertTrue(image.getHeight() > 0);
    }

    @Test
    void readSprite_StreamCloseFails_ReportsResourcePath() {
        InputStream resource = SpriteCache.class.getClassLoader()
                .getResourceAsStream("sprites/white_king.png");
        InputStream failing = new FilterInputStream(resource) {
            @Override
            public void close() throws IOException {
                super.close();
                throw new IOException("Cannot close sprite stream");
            }
        };

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> SpriteCache.readSprite(failing, "sprites/white_king.png"));

        assertTrue(exception.getMessage().contains("sprites/white_king.png"));
        assertTrue(exception.getCause() instanceof IOException);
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
