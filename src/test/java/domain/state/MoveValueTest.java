package domain.state;

import domain.Location;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoveValueTest {

    @Test
    void equals_NormalMoveFieldPartitions_UsesAllFields() {
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);
        Piece pawn = new Pawn(PieceColor.WHITE);
        Piece captured = new Pawn(PieceColor.BLACK);
        Move move = new Move(from, to, pawn, captured, null, MoveType.NORMAL);

        assertTrue(move.equals(move));
        assertFalse(move.equals(null));
        assertFalse(move.equals(from));
        assertEquals(move, new Move(from, to, pawn, captured, null, MoveType.NORMAL));
        assertNotEquals(move, new Move(new Location(3, 3), to, pawn, captured, null,
                MoveType.NORMAL));
        assertNotEquals(move, new Move(from, new Location(2, 4), pawn, captured, null,
                MoveType.NORMAL));
        assertNotEquals(move, new Move(from, to, new Rook(PieceColor.WHITE), captured, null,
                MoveType.NORMAL));
        assertNotEquals(move, new Move(from, to, pawn, null, null, MoveType.NORMAL));
        assertNotEquals(move, new Move(from, to, pawn, captured, null, MoveType.EN_PASSANT));
    }

    @Test
    void equals_PromotionAndCaptureMetadata_UsesAllFields() {
        Piece pawn = new Pawn(PieceColor.WHITE);
        Piece captured = new Pawn(PieceColor.BLACK);
        Location from = new Location(1, 4);
        Location to = new Location(0, 4);
        Move queen = new Move(from, to, pawn, null, PieceType.QUEEN, MoveType.NORMAL);
        Move knight = new Move(from, to, pawn, null, PieceType.KNIGHT, MoveType.NORMAL);
        Location epFrom = new Location(3, 4);
        Location epTo = new Location(2, 5);
        Move enPassant = new Move(epFrom, epTo, pawn, captured, null, MoveType.EN_PASSANT,
                null, new Location(3, 5));
        Move differentCaptureLocation = new Move(epFrom, epTo, pawn, captured, null,
                MoveType.EN_PASSANT, null, new Location(3, 6));

        assertNotEquals(queen, knight);
        assertNotEquals(enPassant, differentCaptureLocation);
        assertNotEquals(differentCaptureLocation, enPassant);
    }

    @Test
    void toAlgebraicNotation_KingMove_ReturnsKingPrefix() {
        Move move = new Move(new Location(7, 4), new Location(7, 5),
                new King(PieceColor.WHITE), null, null, MoveType.NORMAL);

        assertEquals("Ke1-f1", move.toAlgebraicNotation());
    }

    @Test
    void constructor_EnPassantWithPromotion_RejectsSpecialMoveCombination() {
        Piece pawn = new Pawn(PieceColor.WHITE);
        Piece captured = new Pawn(PieceColor.BLACK);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Move(new Location(1, 4), new Location(0, 5), pawn, captured,
                        PieceType.QUEEN, MoveType.EN_PASSANT));

        assertEquals("En passant cannot include promotion", exception.getMessage());
    }
}
