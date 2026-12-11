package ui;

import domain.piece.PieceColor;
import domain.piece.PieceType;

import javax.imageio.ImageIO;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * <u>SpriteCache</u>
 * <p> Loads each piece sprite once and shares it across all views.
 */
public final class SpriteCache {
    private static final Map<PieceColor, Map<PieceType, BufferedImage>> ORIGINALS =
            new EnumMap<>(PieceColor.class);
    private static final Map<String, Image> SCALED = new HashMap<>();

    private SpriteCache() {
    }

    /** Returns the full-size sprite. Never null; throws if the resource is missing. */
    public static synchronized BufferedImage get(PieceColor color, PieceType type) {
        return ORIGINALS
                .computeIfAbsent(color, c -> new EnumMap<>(PieceType.class))
                .computeIfAbsent(type, t -> load(color, t));
    }

    /** Returns a square, smoothly scaled copy of the sprite, cached per size. */
    public static synchronized Image getScaled(PieceColor color, PieceType type, int size) {
        String key = color + "_" + type + "_" + size;
        return SCALED.computeIfAbsent(key,
                k -> get(color, type).getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }

    /** Optional: call once at startup so a missing sprite fails immediately, not mid-game. */
    public static void preload() {
        for (PieceColor color : PieceColor.values()) {
            for (PieceType type : PieceType.values()) {
                get(color, type);
            }
        }
    }

    private static BufferedImage load(PieceColor color, PieceType type) {
        String path = "sprites/" + color.name().toLowerCase(Locale.ROOT) + "_"
                + type.name().toLowerCase(Locale.ROOT) + ".png";

        return readSprite(SpriteCache.class.getClassLoader().getResourceAsStream(path), path);
    }

    static BufferedImage readSprite(InputStream resource, String path) {
        try (InputStream in = resource) {
            if (in == null) {
                throw new IllegalStateException("Missing sprite resource: " + path);
            }
            return ImageIO.read(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read sprite: " + path, e);
        }
    }
}