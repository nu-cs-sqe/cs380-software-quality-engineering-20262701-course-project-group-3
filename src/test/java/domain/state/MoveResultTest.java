package domain.state;

import domain.Location;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

public class MoveResultTest {
    private Move move;
    private MoveResult moveResult;

    @BeforeEach
    void setUp() {
        move = new Move(
                new Location(6, 4),
                new Location(5, 4),
                new Pawn(PieceColor.WHITE),
                null, null, MoveType.NORMAL);
        moveResult = new MoveResult(MoveResult.Status.SUCCESS, move);
    }

    @Test
    void equals_SameInstance_ReturnsTrue() {
        assertTrue(moveResult.equals(moveResult));
    }

    @Test
    void equals_Null_ReturnsFalse() {
        assertFalse(moveResult.equals(null));
    }

    @Test
    void equals_DifferentClass_ReturnsFalse() {
        assertFalse(moveResult.equals("different class"));
    }

    @Test
    void equals_EquivalentResults_ReturnsTrue() {
        Move otherMove = new Move(
                new Location(6, 4),
                new Location(5, 4),
                new Pawn(PieceColor.WHITE),
                null, null, MoveType.NORMAL);

        MoveResult other = new MoveResult(MoveResult.Status.SUCCESS, otherMove);

        assertEquals(moveResult, other);
    }

    @ParameterizedTest
    @EnumSource(value = MoveResult.Status.class,
            mode = EnumSource.Mode.EXCLUDE, names = "SUCCESS")
    void equals_DifferentStatus_ReturnsFalse(MoveResult.Status status) {
        MoveResult other = new MoveResult(status, move);

        assertNotEquals(moveResult, other);
    }

    @Test
    void equals_DifferentMove_ReturnsFalse() {
        Move otherMove = new Move(
                new Location(6, 4),
                new Location(4, 4),
                new Pawn(PieceColor.WHITE),
                null, null, MoveType.NORMAL);

        MoveResult other = new MoveResult(MoveResult.Status.SUCCESS, otherMove);

        assertNotEquals(moveResult, other);
    }

    @Test
    void equals_BothMovesNull_ReturnsTrue() {
        MoveResult first = new MoveResult(MoveResult.Status.SUCCESS, null);
        MoveResult second = new MoveResult(MoveResult.Status.SUCCESS, null);

        assertEquals(first, second);
    }

    @Test
    void equals_OneMoveNull_ReturnsFalse() {
        MoveResult withoutMove = new MoveResult(MoveResult.Status.SUCCESS, null);

        assertNotEquals(moveResult, withoutMove);
        assertNotEquals(withoutMove, moveResult);
    }

    @Test
    void hashCode_EqualResults_ReturnsSameHashCode() {
        Move otherMove = new Move(
                new Location(6, 4),
                new Location(5, 4),
                new Pawn(PieceColor.WHITE),
                null, null, MoveType.NORMAL);

        MoveResult other = new MoveResult(MoveResult.Status.SUCCESS, otherMove);

        assertEquals(moveResult.hashCode(), other.hashCode());
    }
}
