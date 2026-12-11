package domain.piece;

import domain.Board;
import domain.Location;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class MovementOrderTest {
    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void getPseudoLegalDestinations_KingInteriorSquare_ReturnsRowMajorOrder(PieceColor color) {
        King king = new King(color);
        Board board = new Board(false);
        Location source = new Location(3, 3);
        board.setPiece(source, king);

        List<Location> destinations = king.getPseudoLegalDestinations(board, source);

        assertEquals(List.of(new Location(2, 2), new Location(2, 3), new Location(2, 4),
                new Location(3, 2), new Location(3, 4), new Location(4, 2),
                new Location(4, 3), new Location(4, 4)), destinations);
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void getPseudoLegalDestinations_KnightInteriorSquare_ReturnsRowMajorOrder(PieceColor color) {
        Knight knight = new Knight(color);
        Board board = new Board(false);
        Location source = new Location(3, 3);
        board.setPiece(source, knight);

        List<Location> destinations = knight.getPseudoLegalDestinations(board, source);

        assertEquals(List.of(new Location(1, 2), new Location(1, 4), new Location(2, 1),
                new Location(2, 5), new Location(4, 1), new Location(4, 5),
                new Location(5, 2), new Location(5, 4)), destinations);
    }
}
