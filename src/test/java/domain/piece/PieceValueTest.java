package domain.piece;

import domain.Board;
import domain.Location;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PieceValueTest {

    @Test
    void equals_ClassAndColorPartitions_UsesPieceValue() {
        Piece pawn = new Pawn(PieceColor.WHITE);
        Piece equal = new Pawn(PieceColor.WHITE);
        Piece black = new Pawn(PieceColor.BLACK);

        assertTrue(pawn.equals(pawn));
        assertEquals(pawn, equal);
        assertEquals(equal, pawn);
        assertNotEquals(pawn, black);
        assertNotEquals(pawn, new Rook(PieceColor.WHITE));
        assertFalse(pawn.equals(null));
        assertFalse(pawn.equals("White Pawn"));
        assertEquals(PieceType.PAWN, pawn.getType());
        assertEquals(PieceColor.WHITE, pawn.getColor());
        assertEquals("White Pawn", pawn.toString());
        assertEquals(pawn.hashCode(), equal.hashCode());
        assertEquals(Objects.hash(PieceType.PAWN, PieceColor.WHITE), pawn.hashCode());
        assertEquals(Objects.hash(PieceType.PAWN, PieceColor.BLACK), black.hashCode());
    }

    @Test
    void equals_SameSubclassDifferentType_ReturnsFalse() {
        Piece pawn = new VariablePiece(PieceType.PAWN);
        Piece rook = new VariablePiece(PieceType.ROOK);

        assertNotEquals(pawn, rook);
        assertNotEquals(rook, pawn);
    }

    private static final class VariablePiece extends Piece {

        VariablePiece(PieceType type) {
            super(type, PieceColor.WHITE);
        }

        @Override
        public Piece makeCopy() {
            return new VariablePiece(getType());
        }

        @Override
        public List<Location> getPseudoLegalDestinations(Board board, Location from) {
            return List.of();
        }
    }
}
