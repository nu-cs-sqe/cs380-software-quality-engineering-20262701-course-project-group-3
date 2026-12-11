package domain.state;

import domain.Location;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class MoveResultTest {

    private Move pawnMove(int row) {
        return new Move(new Location(6, 4), new Location(row, 4),
                new Pawn(PieceColor.WHITE), null, null, MoveType.NORMAL);
    }

    @ParameterizedTest
    @EnumSource(MoveResult.Status.class)
    void isSuccess_AllStatuses_OnlySuccessIsTrue(MoveResult.Status status) {
        Move move = status == MoveResult.Status.SUCCESS ? pawnMove(4) : null;
        MoveResult result = new MoveResult(status, move);

        assertEquals(status, result.getStatus());
        assertEquals(status == MoveResult.Status.SUCCESS, result.isSuccess());
        assertEquals(move, result.getMove().orElse(null));
    }

    @Test
    void equals_ResultPartitions_UsesStatusAndMove() {
        Move move = pawnMove(4);
        MoveResult result = new MoveResult(MoveResult.Status.SUCCESS, move);
        MoveResult equal = new MoveResult(MoveResult.Status.SUCCESS, pawnMove(4));
        MoveResult failure = new MoveResult(MoveResult.Status.ILLEGAL_MOVE, null);

        assertTrue(result.equals(result));
        assertEquals(result, equal);
        assertEquals(equal, result);
        assertNotEquals(result, new MoveResult(MoveResult.Status.NO_PIECE, move));
        assertNotEquals(result, new MoveResult(MoveResult.Status.SUCCESS, pawnMove(5)));
        assertNotEquals(result, new MoveResult(MoveResult.Status.SUCCESS, null));
        assertFalse(result.equals(null));
        assertFalse(result.equals(move));
        assertEquals(failure, new MoveResult(MoveResult.Status.ILLEGAL_MOVE, null));
        assertEquals(result.hashCode(), equal.hashCode());
        assertEquals(Objects.hash(MoveResult.Status.SUCCESS, move), result.hashCode());
        assertEquals(Objects.hash(MoveResult.Status.ILLEGAL_MOVE, null), failure.hashCode());
    }
}
