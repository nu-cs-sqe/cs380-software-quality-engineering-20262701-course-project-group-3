package domain;

import domain.piece.Bishop;
import domain.piece.King;
import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Queen;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BoardAttackBoundaryTest {
    @ParameterizedTest
    @CsvSource({"BISHOP, WHITE, 0, 4, 2, 2", "BISHOP, BLACK, 4, 0, 2, 2",
        "KING, WHITE, 0, 4, 1, 4", "KING, BLACK, 4, 0, 4, 1",
        "KNIGHT, WHITE, 0, 4, 2, 3", "KNIGHT, BLACK, 4, 0, 3, 2",
        "QUEEN, WHITE, 0, 4, 2, 4", "QUEEN, BLACK, 4, 0, 4, 2",
        "PAWN, BLACK, 0, 4, 1, 3", "PAWN, WHITE, 4, 0, 3, 1"})
    void isSquareAttacked_LowerBoardBoundary_DetectsAttacker(PieceType type, PieceColor color,
            int attackerRow, int attackerCol, int targetRow, int targetCol) {
        Board board = new Board(false);
        Location attacker = new Location(attackerRow, attackerCol);
        Location target = new Location(targetRow, targetCol);
        board.setPiece(attacker, createPiece(type, color));

        assertTrue(board.isSquareAttacked(target, color));

        board.setPiece(attacker, null);
        assertFalse(board.isSquareAttacked(target, color));
    }

    private static Piece createPiece(PieceType type, PieceColor color) {
        switch (type) {
            case BISHOP: return new Bishop(color);
            case KING: return new King(color);
            case KNIGHT: return new Knight(color);
            case PAWN: return new Pawn(color);
            case QUEEN: return new Queen(color);
            default: throw new IllegalArgumentException("Unexpected test piece: " + type);
        }
    }
}
