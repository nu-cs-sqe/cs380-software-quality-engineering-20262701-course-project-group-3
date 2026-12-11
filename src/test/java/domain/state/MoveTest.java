
package domain.state;

import domain.Location;
import domain.piece.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class MoveTest {

    @Test
    void getMoveType_NormalMove_ReturnsNormal() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move move = new Move(from, to, pawn, null, null, MoveType.NORMAL);

        assertEquals(MoveType.NORMAL, move.getMoveType());
    }

    @Test
    void getMoveType_CastlingMove_ReturnsCastle() {
        Location from = new Location(7, 4);
        Location to = new Location(7, 6);
        Piece king = new King(PieceColor.WHITE);

        Move move = new Move(from, to, king, null, null, MoveType.CASTLE);

        assertEquals(MoveType.CASTLE, move.getMoveType());
    }

    @Test
    void getMoveType_EnPassantMove_ReturnsEnPassant() {
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);
        Piece whitePawn = new Pawn(PieceColor.WHITE);
        Piece blackPawn = new Pawn(PieceColor.BLACK);

        Move move = new Move(from, to, whitePawn, blackPawn, null, MoveType.EN_PASSANT);

        assertEquals(MoveType.EN_PASSANT, move.getMoveType());
    }

    @Test
    void capturedPiece_NoCapture_ReturnsEmptyOptional() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move move = new Move(from, to, pawn, null, null, MoveType.NORMAL);

        assertTrue(move.getCapturedPiece().isEmpty());
    }

    @Test
    void capturedPiece_ValidCapture_ReturnsCapturedPiece() {
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);
        Piece whitePawn = new Pawn(PieceColor.WHITE);
        Piece blackPawn = new Pawn(PieceColor.BLACK);

        Move move = new Move(from, to, whitePawn, blackPawn, null, MoveType.NORMAL);

        assertTrue(move.getCapturedPiece().isPresent());
        assertSame(blackPawn, move.getCapturedPiece().get());
    }

    @Test
    void promotion_NoPromotion_ReturnsEmptyOptional() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move move = new Move(from, to, pawn, null, null, MoveType.NORMAL);

        assertTrue(move.getPromotion().isEmpty());
    }

    @Test
    void promotion_PawnPromotesToQueen_ReturnsQueen() {
        Location from = new Location(1, 4);
        Location to = new Location(0, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move move = new Move(from, to, pawn, null, PieceType.QUEEN, MoveType.NORMAL);

        assertTrue(move.getPromotion().isPresent());
        assertEquals(PieceType.QUEEN, move.getPromotion().get());
    }

    @Test
    void constructor_KingPromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(7, 4);
        Location to = new Location(6, 4);
        Piece king = new King(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, king, null, PieceType.QUEEN, MoveType.NORMAL));
    }

    @Test
    void constructor_PawnPromotesToKing_ThrowsIllegalArgumentException() {
        Location from = new Location(1, 4);
        Location to = new Location(0, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, pawn, null, PieceType.KING, MoveType.NORMAL));
    }

    @Test
    void constructor_CastlingWithPromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(1, 4);
        Location to = new Location(0, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, pawn, null, PieceType.QUEEN, MoveType.CASTLE));
    }

    @Test
    void constructor_CastlingWithCapture_ThrowsIllegalArgumentException() {
        Location from = new Location(7, 4);
        Location to = new Location(7, 6);
        Piece king = new King(PieceColor.WHITE);
        Piece blackPawn = new Pawn(PieceColor.BLACK);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, king, blackPawn, null, MoveType.CASTLE));
    }

    @Test
    void constructor_EnPassantWithoutCapture_ThrowsIllegalArgumentException() {
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);
        Piece pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, pawn, null, null, MoveType.EN_PASSANT));
    }

    @Test
    void constructor_EnPassantCapturesNonPawn_ThrowsIllegalArgumentException() {
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);
        Piece whitePawn = new Pawn(PieceColor.WHITE);
        Piece blackKnight = new Knight(PieceColor.BLACK);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, whitePawn, blackKnight, null, MoveType.EN_PASSANT));
    }

    @Test
    void constructor_EnPassantWithNonPawnMover_ThrowsIllegalArgumentException() {
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);
        Piece whiteKing = new King(PieceColor.WHITE);
        Piece blackPawn = new Pawn(PieceColor.BLACK);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, whiteKing, blackPawn, null, MoveType.EN_PASSANT));
    }

    @Test
    void constructor_CastlingWithNonKingMover_ThrowsIllegalArgumentException() {
        Location from = new Location(7, 7);
        Location to = new Location(7, 5);
        Piece rook = new Rook(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, rook, null, null, MoveType.CASTLE));
    }

    @Test
    void constructor_EnPassantWithPromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);
        Piece whitePawn = new Pawn(PieceColor.WHITE);
        Piece blackPawn = new Pawn(PieceColor.BLACK);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, whitePawn, blackPawn,
                        PieceType.QUEEN, MoveType.EN_PASSANT));
    }

    @Test
    void constructor_NullMoveType_ThrowsIllegalArgumentException() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, pawn, null, null, null));
    }

    @Test
    void constructor_PawnPromotesToPawn_ThrowsIllegalArgumentException() {
        Location from = new Location(1, 4);
        Location to = new Location(0, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, pawn, null, PieceType.PAWN, MoveType.NORMAL));
    }

    @Test
    void constructor_NullFromLocation_ThrowsIllegalArgumentException() {
        Location from = new Location(6, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class, () -> {
            new Move(from, null, pawn, null, null, MoveType.NORMAL);
        });
    }

    @Test
    void constructor_NullToLocation_ThrowsIllegalArgumentException() {
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class, () -> {
            new Move(null, to, pawn, null, null, MoveType.NORMAL);
        });
    }

    @Test
    void constructor_NullMovedPiece_ThrowsIllegalArgumentException() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);

        assertThrows(IllegalArgumentException.class, () -> {
            new Move(from, to, null, null, null, MoveType.NORMAL);
        });
    }

    @Test
    void constructor_EnPassantMoveWithPromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(1, 4);
        Location to = new Location(0, 5);
        Piece whitePawn = new Pawn(PieceColor.WHITE);
        Piece blackPawn = new Pawn(PieceColor.BLACK);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Move(from, to, whitePawn, blackPawn,
                        PieceType.QUEEN, MoveType.EN_PASSANT));
        assertEquals("En passant cannot include promotion", ex.getMessage());
    }

    @Test
    void getRookMovement_CastlingMove_ReturnsRookLocations() {
        Location from = new Location(7, 4);
        Location to = new Location(7, 6);
        Piece king = new King(PieceColor.WHITE);

        Location rookFrom = new Location(7, 7);
        Location rookTo = new Location(7, 5);
        RookMovement rookMovement = new RookMovement(rookFrom, rookTo);

        Move move = new Move(from, to, king, null, null,
                MoveType.CASTLE, rookMovement);

        assertTrue(move.getRookMovement().isPresent());
        assertSame(rookFrom, move.getRookMovement().get().getFrom());
        assertSame(rookTo, move.getRookMovement().get().getTo());
    }

    @Test
    void getCapturedLocation_EnPassantMove_ReturnsCapturedPawnLocation() {
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);
        Location capturedLocation = new Location(3, 5);
        Piece whitePawn = new Pawn(PieceColor.WHITE);
        Piece blackPawn = new Pawn(PieceColor.BLACK);

        Move move = new Move(from, to, whitePawn, blackPawn,
                null, MoveType.EN_PASSANT, null, capturedLocation);

        assertTrue(move.getCapturedLocation().isPresent());
        assertSame(capturedLocation, move.getCapturedLocation().get());
    }

    @Test
    void getFrom_ValidFromLocation() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move move = new Move(from, to, pawn, null, null, MoveType.NORMAL);

        Location expectedFromLocation = new Location(6, 4);
        assertEquals(expectedFromLocation, move.getFrom());
    }

    @Test
    void getFrom_ValidToLocation() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move move = new Move(from, to, pawn, null, null, MoveType.NORMAL);

        Location expectedToLocation = new Location(5, 4);
        assertEquals(expectedToLocation, move.getTo());
    }

    @Test
    void getMovedPiece_Pawn() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move move = new Move(from, to, pawn, null, null, MoveType.NORMAL);

        Piece expectedMovedPiece = new Pawn(PieceColor.WHITE);
        assertEquals(expectedMovedPiece, move.getMovedPiece());
    }

    @Test
    void getMovedPiece_Rook() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece rook = new Rook(PieceColor.WHITE);

        Move move = new Move(from, to, rook, null, null, MoveType.NORMAL);

        Piece expectedMovedPiece = new Rook(PieceColor.WHITE);
        assertEquals(expectedMovedPiece, move.getMovedPiece());
    }

    @Test
    void getMovedPiece_Knight() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece knight = new Knight(PieceColor.WHITE);

        Move move = new Move(from, to, knight, null, null, MoveType.NORMAL);

        Piece expectedMovedPiece = new Knight(PieceColor.WHITE);
        assertEquals(expectedMovedPiece, move.getMovedPiece());
    }

    @Test
    void getMovedPiece_Bishop() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece bishop = new Bishop(PieceColor.WHITE);

        Move move = new Move(from, to, bishop, null, null, MoveType.NORMAL);

        Piece expectedMovedPiece = new Bishop(PieceColor.WHITE);
        assertEquals(expectedMovedPiece, move.getMovedPiece());
    }

    @Test
    void getMovedPiece_Queen() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece queen = new Queen(PieceColor.WHITE);

        Move move = new Move(from, to, queen, null, null, MoveType.NORMAL);

        Piece expectedMovedPiece = new Queen(PieceColor.WHITE);
        assertEquals(expectedMovedPiece, move.getMovedPiece());
    }

    @Test
    void getMovedPiece_King() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece king = new King(PieceColor.WHITE);

        Move move = new Move(from, to, king, null, null, MoveType.NORMAL);

        Piece expectedMovedPiece = new King(PieceColor.WHITE);
        assertEquals(expectedMovedPiece, move.getMovedPiece());
    }

    @Test
    void equals_EqualNormalMoves() {
        Location firstFrom = new Location(6, 4);
        Location firstTo = new Location(5, 4);
        Piece firstPiece = new Pawn(PieceColor.WHITE);
        Move firstMove = new Move(firstFrom, firstTo, firstPiece, null, null, MoveType.NORMAL);

        Location secondFrom = new Location(6, 4);
        Location secondTo = new Location(5, 4);
        Piece secondPiece = new Pawn(PieceColor.WHITE);
        Move secondMove = new Move(secondFrom, secondTo, secondPiece, null, null, MoveType.NORMAL);

        assertEquals(firstMove, secondMove);
    }

    @Test
    void equals_EqualPromotionMoves() {
        Location firstFrom = new Location(1, 4);
        Location firstTo = new Location(0, 4);
        Piece firstPawn = new Pawn(PieceColor.WHITE);
        Move firstMove = new Move(firstFrom, firstTo, firstPawn, null, PieceType.QUEEN, MoveType.NORMAL);

        Location secondFrom = new Location(1, 4);
        Location secondTo = new Location(0, 4);
        Piece secondPawn = new Pawn(PieceColor.WHITE);
        Move secondMove = new Move(secondFrom, secondTo, secondPawn, null, PieceType.QUEEN, MoveType.NORMAL);

        assertEquals(firstMove, secondMove);
    }

    @Test
    void equals_EqualCastlingMoves() {
        Location firstFrom = new Location(6, 4);
        Location firstTo = new Location(5, 4);
        Piece firstKing = new King(PieceColor.WHITE);
        Move firstMove = new Move(firstFrom, firstTo, firstKing, null, null, MoveType.CASTLE);

        Location secondFrom = new Location(6, 4);
        Location secondTo = new Location(5, 4);
        Piece secondKing = new King(PieceColor.WHITE);
        Move secondMove = new Move(secondFrom, secondTo, secondKing, null, null, MoveType.CASTLE);

        assertEquals(firstMove, secondMove);
    }

    @Test
    void equals_EqualEnPassantMoves() {
        Location firstFrom = new Location(3, 4);
        Location firstTo = new Location(2, 5);
        Piece firstWhitePawn = new Pawn(PieceColor.WHITE);
        Piece firstBlackPawn = new Pawn(PieceColor.BLACK);
        Move firstMove = new Move(firstFrom, firstTo, firstWhitePawn, firstBlackPawn, null, MoveType.EN_PASSANT);

        Location secondFrom = new Location(3, 4);
        Location secondTo = new Location(2, 5);
        Piece secondWhitePawn = new Pawn(PieceColor.WHITE);
        Piece secondBlackPawn = new Pawn(PieceColor.BLACK);
        Move secondMove = new Move(secondFrom, secondTo, secondWhitePawn, secondBlackPawn, null, MoveType.EN_PASSANT);

        assertEquals(firstMove, secondMove);
    }

    @Test
    void equals_UnequalMoves() {
        Location firstFrom = new Location(6, 4);
        Location firstTo = new Location(5, 4);
        Piece firstPiece = new Pawn(PieceColor.WHITE);
        Move firstMove = new Move(firstFrom, firstTo, firstPiece, null, null, MoveType.NORMAL);

        Location secondFrom = new Location(4, 6);
        Location secondTo = new Location(4, 5);
        Piece secondPiece = new Pawn(PieceColor.WHITE);
        Move secondMove = new Move(secondFrom, secondTo, secondPiece, null, null, MoveType.NORMAL);

        assertNotEquals(firstMove, secondMove);
    }

    @Test
    void toString_NullFields() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);
        Move move = new Move(from, to, pawn, null, null, MoveType.NORMAL);

        assertEquals("Move{from=(6,4), to=(5,4), movedPiece=White Pawn, capturedPiece=null, promotion=null, moveType=Normal, rookMovement=null, capturedLocation=null}", move.toString());
    }

    @Test
    void hashCode_IdenticalFields() {
        Location firstFrom = new Location(6, 4);
        Location firstTo = new Location(5, 4);
        Piece firstPiece = new Pawn(PieceColor.WHITE);
        Move firstMove = new Move(firstFrom, firstTo, firstPiece, null, null, MoveType.NORMAL);

        Location secondFrom = new Location(6, 4);
        Location secondTo = new Location(5, 4);
        Piece secondPiece = new Pawn(PieceColor.WHITE);
        Move secondMove = new Move(secondFrom, secondTo, secondPiece, null, null, MoveType.NORMAL);

        assertEquals(firstMove.hashCode(), secondMove.hashCode());
    }

    @Test
    void hashCode_NonIdenticalFields() {
        Location firstFrom = new Location(6, 4);
        Location firstTo = new Location(5, 4);
        Piece firstPiece = new Pawn(PieceColor.WHITE);
        Move firstMove = new Move(firstFrom, firstTo, firstPiece, null, null, MoveType.NORMAL);

        Location secondFrom = new Location(4, 6);
        Location secondTo = new Location(4, 5);
        Piece secondPiece = new Pawn(PieceColor.WHITE);
        Move secondMove = new Move(secondFrom, secondTo, secondPiece, null, null, MoveType.NORMAL);

        assertNotEquals(firstMove.hashCode(), secondMove.hashCode());
    }

    @Test
    void getResultingPiece_NormalMove_ReturnsOriginalPiece() {
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move move = new Move(
                new Location(6, 4),
                new Location(5, 4),
                pawn, null, null, MoveType.NORMAL);

        assertSame(pawn, move.getResultingPiece());
    }

    @Test
    void getResultingPiece_Promotion_ReturnsSelectedPiece() {
        for (PieceColor color : PieceColor.values()) {
            assertResultingPromotion(
                    color, PieceType.QUEEN, Queen.class);
            assertResultingPromotion(
                    color, PieceType.ROOK, Rook.class);
            assertResultingPromotion(
                    color, PieceType.BISHOP, Bishop.class);
            assertResultingPromotion(
                    color, PieceType.KNIGHT, Knight.class);
        }
    }

    @ParameterizedTest
    @EnumSource(value = PieceType.class, names = {"KING", "PAWN"})
    void getResultingPiece_InvalidPromotionViaReflection_ThrowsIllegalArgumentException(
            PieceType invalidPromotion) throws Exception {
        Move move = new Move(
                new Location(1, 4),
                new Location(0, 4),
                new Pawn(PieceColor.WHITE),
                null,
                PieceType.QUEEN,
                MoveType.NORMAL);

        Field promotionField = Move.class.getDeclaredField("promotion");
        promotionField.setAccessible(true);
        promotionField.set(move, invalidPromotion);

        assertThrows(IllegalArgumentException.class, move::getResultingPiece);
    }

    @Test
    void toAlgebraicNotation_QuietPromotion_ReturnsPromotionNotation() {
        Move move = new Move(
                new Location(1, 4),
                new Location(0, 4),
                new Pawn(PieceColor.WHITE),
                null, PieceType.QUEEN, MoveType.NORMAL);

        assertEquals("e7-e8=Q", move.toAlgebraicNotation());
    }

    @Test
    void toAlgebraicNotation_CapturePromotion_ReturnsCaptureNotation() {
        Move move = new Move(
                new Location(1, 4),
                new Location(0, 5),
                new Pawn(PieceColor.WHITE),
                new Rook(PieceColor.BLACK),
                PieceType.KNIGHT, MoveType.NORMAL);

        assertEquals("e7xf8=N", move.toAlgebraicNotation());
    }

    @Test
    void toAlgebraicNotation_BlackPromotion_ReturnsCorrectNotation() {
        Pawn pawn = new Pawn(PieceColor.BLACK);

        Move quietPromotion = new Move(
                new Location(6, 4),
                new Location(7, 4),
                pawn, null, PieceType.ROOK, MoveType.NORMAL);

        Move capturePromotion = new Move(
                new Location(6, 4),
                new Location(7, 5),
                pawn, new Knight(PieceColor.WHITE),
                PieceType.BISHOP, MoveType.NORMAL);

        assertEquals("e2-e1=R", quietPromotion.toAlgebraicNotation());
        assertEquals("e2xf1=B", capturePromotion.toAlgebraicNotation());
    }

    @Test
    void constructor_WhitePrematurePromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(2, 4);
        Location to = new Location(1, 4);

        Pawn pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(
                        from, to, pawn, null,
                        PieceType.QUEEN, MoveType.NORMAL));
    }

    @Test
    void constructor_BlackPrematurePromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(5, 4);
        Location to = new Location(6, 4);

        Pawn pawn = new Pawn(PieceColor.BLACK);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(
                        from, to, pawn, null,
                        PieceType.QUEEN, MoveType.NORMAL));
    }

    @Test
    void constructor_WhiteOppositeBackRankPromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(6, 4);
        Location to = new Location(7, 4);

        Pawn pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(
                        from, to, pawn, null,
                        PieceType.QUEEN, MoveType.NORMAL));
    }

    @Test
    void constructor_BlackOppositeBackRankPromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Pawn pawn = new Pawn(PieceColor.BLACK);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(
                        from, to, pawn, null,
                        PieceType.QUEEN, MoveType.NORMAL));
    }

    @Test
    void constructor_WhiteFinalRankWithoutPromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(1, 4);
        Location to = new Location(0, 4);

        Pawn pawn = new Pawn(PieceColor.WHITE);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(
                        from, to, pawn, null,
                        null, MoveType.NORMAL));
    }

    @Test
    void constructor_BlackFinalRankWithoutPromotion_ThrowsIllegalArgumentException() {
        Location from = new Location(6, 4);
        Location to = new Location(7, 4);

        Pawn pawn = new Pawn(PieceColor.BLACK);

        assertThrows(IllegalArgumentException.class,
                () -> new Move(
                        from, to, pawn, null,
                        null, MoveType.NORMAL));
    }

    @Test
    void constructor_AdjacentRanksWithoutPromotion_AcceptsMove() {
        Pawn whitePawn = new Pawn(PieceColor.WHITE);
        Pawn blackPawn = new Pawn(PieceColor.BLACK);

        Move whiteMove = new Move(
                new Location(2, 4),
                new Location(1, 4),
                whitePawn, null, null, MoveType.NORMAL);

        Move blackMove = new Move(
                new Location(5, 4),
                new Location(6, 4),
                blackPawn, null, null, MoveType.NORMAL);

        assertTrue(whiteMove.getPromotion().isEmpty());
        assertTrue(blackMove.getPromotion().isEmpty());

        assertSame(whitePawn, whiteMove.getResultingPiece());
        assertSame(blackPawn, blackMove.getResultingPiece());

        assertEquals(MoveType.NORMAL, whiteMove.getMoveType());
        assertEquals(MoveType.NORMAL, blackMove.getMoveType());
    }

    @Test
    void constructor_NonPawnReachesFinalRank_AcceptsMove() {
        Rook rook = new Rook(PieceColor.WHITE);

        Move move = new Move(
                new Location(1, 4),
                new Location(0, 4),
                rook, null, null, MoveType.NORMAL);

        assertTrue(move.getPromotion().isEmpty());

        assertSame(rook, move.getMovedPiece());
        assertSame(rook, move.getResultingPiece());

        assertEquals(MoveType.NORMAL, move.getMoveType());
        assertEquals("Re7-e8", move.toAlgebraicNotation());
    }

    private void assertResultingPromotion(
            PieceColor color,
            PieceType promotion,
            Class<? extends Piece> expectedClass) {

        int fromRow = color == PieceColor.WHITE ? 1 : 6;
        int toRow = color == PieceColor.WHITE ? 0 : 7;

        Pawn pawn = new Pawn(color);

        Move move = new Move(
                new Location(fromRow, 4),
                new Location(toRow, 4),
                pawn, null, promotion, MoveType.NORMAL);

        Piece resultingPiece = move.getResultingPiece();

        assertInstanceOf(expectedClass, resultingPiece);
        assertEquals(color, resultingPiece.getColor());
        assertEquals(promotion, resultingPiece.getType());

        assertSame(pawn, move.getMovedPiece());
        assertEquals(PieceType.PAWN, move.getMovedPiece().getType());
        assertEquals(promotion, move.getPromotion().orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 7, 6, 7, 5, O-O", "WHITE, 7, 2, 0, 3, O-O-O",
        "BLACK, 0, 6, 7, 5, O-O", "BLACK, 0, 2, 0, 3, O-O-O"})
    void toAlgebraicNotation_Castling_ReturnsCorrectNotation(
            PieceColor color, int row, int kingTo, int rookFrom, int rookTo, String notation) {
        Move move = new Move(new Location(row, 4), new Location(row, kingTo),
                new King(color), null, null, MoveType.CASTLE,
                new RookMovement(new Location(row, rookFrom), new Location(row, rookTo)));
        assertEquals(notation, move.toAlgebraicNotation());
    }

    @Test
    void equals_CastlingMoves_ComparesRookMovement() {
        Location from = new Location(7, 4);
        Location to = new Location(7, 6);
        Piece king = new King(PieceColor.WHITE);
        RookMovement metadata = new RookMovement(new Location(7, 7), new Location(7, 5));
        Move original = new Move(from, to, king, null, null, MoveType.CASTLE, metadata);
        Move equivalent = new Move(from, to, king, null, null, MoveType.CASTLE,
                new RookMovement(new Location(7, 7), new Location(7, 5)));
        Move differentSource = new Move(from, to, king, null, null, MoveType.CASTLE,
                new RookMovement(new Location(7, 0), new Location(7, 5)));
        Move differentDestination = new Move(from, to, king, null, null, MoveType.CASTLE,
                new RookMovement(new Location(7, 7), new Location(7, 3)));
        Move absent = new Move(from, to, king, null, null, MoveType.CASTLE);
        assertEquals(original, equivalent);
        assertEquals(original.hashCode(), equivalent.hashCode());
        assertFalse(original.equals(differentSource));
        assertFalse(original.equals(differentDestination));
        assertFalse(original.equals(absent));
        assertFalse(absent.equals(original));
    }

    @Test
    void equals_NullOrDifferentClass_ReturnsFalse() {
        Move move = new Move(
                new Location(6, 4),
                new Location(5, 4),
                new Pawn(PieceColor.WHITE),
                null, null, MoveType.NORMAL);

        assertFalse(move.equals(null));
        assertFalse(move.equals("not a Move"));
    }

    @Test
    void equals_DifferentToLocation_ReturnsFalse() {
        Piece pawn = new Pawn(PieceColor.WHITE);
        Move first = new Move(new Location(6, 4), new Location(5, 4), pawn, null, null, MoveType.NORMAL);
        Move second = new Move(new Location(6, 4), new Location(4, 4), pawn, null, null, MoveType.NORMAL);

        assertNotEquals(first, second);
    }

    @Test
    void equals_DifferentMovedPiece_ReturnsFalse() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Move first = new Move(from, to, new Pawn(PieceColor.WHITE), null, null, MoveType.NORMAL);
        Move second = new Move(from, to, new Rook(PieceColor.WHITE), null, null, MoveType.NORMAL);

        assertNotEquals(first, second);
    }

    @Test
    void equals_DifferentCapturedPiece_ReturnsFalse() {
        Location from = new Location(6, 4);
        Location to = new Location(5, 4);
        Piece movedPiece = new Pawn(PieceColor.WHITE);

        Move withoutCapture = new Move(from, to, movedPiece, null, null, MoveType.NORMAL);
        Move withCapture = new Move(from, to, movedPiece, new Pawn(PieceColor.BLACK), null, MoveType.NORMAL);

        assertFalse(withoutCapture.equals(withCapture));
        assertFalse(withCapture.equals(withoutCapture));
    }

    @Test
    void equals_DifferentPromotion_ReturnsFalse() {
        Location from = new Location(1, 4);
        Location to = new Location(0, 4);
        Piece pawn = new Pawn(PieceColor.WHITE);

        Move queen = new Move(from, to, pawn, null, PieceType.QUEEN, MoveType.NORMAL);
        Move rook = new Move(from, to, pawn, null, PieceType.ROOK, MoveType.NORMAL);

        assertNotEquals(queen, rook);
    }

    @Test
    void equals_DifferentMoveType_ReturnsFalse() {
        Location from = new Location(7, 4);
        Location to = new Location(7, 6);
        Piece king = new King(PieceColor.WHITE);

        Move normal = new Move(from, to, king, null, null, MoveType.NORMAL);
        Move castle = new Move(from, to, king, null, null, MoveType.CASTLE);

        assertNotEquals(normal, castle);
    }

    @Test
    void equals_DifferentCapturedLocation_ReturnsFalse() {
        Piece whitePawn = new Pawn(PieceColor.WHITE);
        Piece blackPawn = new Pawn(PieceColor.BLACK);
        Location from = new Location(3, 4);
        Location to = new Location(2, 5);

        Move first = new Move(from, to, whitePawn, blackPawn, null,
                MoveType.EN_PASSANT, null, new Location(3, 5));
        Move second = new Move(from, to, whitePawn, blackPawn, null,
                MoveType.EN_PASSANT, null, new Location(3, 4));

        assertNotEquals(first, second);
    }
}
