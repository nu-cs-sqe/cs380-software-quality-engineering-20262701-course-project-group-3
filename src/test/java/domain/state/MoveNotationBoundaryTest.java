package domain.state;

import domain.Board;
import domain.Location;
import domain.piece.King;
import domain.piece.Rook;
import org.junit.jupiter.api.Test;

import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.*;

class MoveNotationBoundaryTest {
    @Test
    void toAlgebraicNotation_SameFileCastleMetadata_UsesExistingFallback() {
        Location from = new Location(7, 4);
        Location to = new Location(6, 4);
        King king = new King(WHITE);
        RookMovement rook = new RookMovement(new Location(7, 0), new Location(7, 3));
        Move move = new Move(from, to, king, null, null, MoveType.CASTLE, rook);
        Board board = new Board(false);
        board.setPiece(from, king);
        board.setPiece(rook.getFrom(), new Rook(WHITE));

        assertEquals("O-O-O", move.toAlgebraicNotation());
        assertThrows(IllegalArgumentException.class, () -> board.applyMove(move));
        assertEquals(king, board.getPiece(from).orElseThrow());
        assertTrue(board.getPiece(to).isEmpty());
    }
}
