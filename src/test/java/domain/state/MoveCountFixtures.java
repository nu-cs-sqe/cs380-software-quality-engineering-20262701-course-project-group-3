package domain.state;

import domain.Board;
import domain.Location;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Real reversible knight moves on the standard board; repetition is outside this task. */
public final class MoveCountFixtures {
    private MoveCountFixtures() {
    }

    public static Location[] nextQuietMove(Board board, GameState state) {
        int row = state.getMoveHistory().size() % 2 == 0 ? 7 : 0;
        int destinationRow = row == 7 ? 5 : 2;
        Location home = new Location(row, 6);
        Location away = new Location(destinationRow, 5);
        return board.getPiece(home).isPresent()
                ? new Location[]{home, away} : new Location[]{away, home};
    }

    public static void advanceTo(Board board, GameState state, int target) {
        while (state.getHalfmoveClock() < target) {
            int before = state.getHalfmoveClock();
            Location[] move = nextQuietMove(board, state);
            assertEquals(MoveResult.Status.SUCCESS,
                    state.makeMove(board, move[0], move[1]).getStatus());
            assertEquals(before + 1, state.getHalfmoveClock());
        }
        assertEquals(target, state.getHalfmoveClock());
    }
}
