package domain.piece;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class PieceTest {

    @Test
    void equals_DifferentType_ReturnsFalse() {
        assertNotEquals(new Pawn(PieceColor.WHITE), new Rook(PieceColor.WHITE));
    }

    @Test
    void equals_DifferentColor_ReturnsFalse() {
        assertNotEquals(new Pawn(PieceColor.WHITE), new Pawn(PieceColor.BLACK));
    }

    @Test
    void equals_SameTypeAndColor_ReturnsTrue() {
        assertEquals(new Pawn(PieceColor.WHITE), new Pawn(PieceColor.WHITE));
    }

    @Test
    void equals_SameClassDifferentType_ReturnsFalse() throws Exception {
        Piece first = new Pawn(PieceColor.WHITE);
        Piece second = new Pawn(PieceColor.WHITE);

        Field typeField = Piece.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(second, PieceType.ROOK);

        assertNotEquals(first, second);
    }
}