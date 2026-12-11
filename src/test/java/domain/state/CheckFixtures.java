package domain.state;

import domain.Board;
import domain.Location;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Legal opening sequences that give a nonterminal check to either active king. */
public final class CheckFixtures {
    private CheckFixtures() {
    }

    public static Location square(String name) {
        return new Location('8' - name.charAt(1), name.charAt(0) - 'a');
    }

    public static String checkingMoves(boolean whiteChecked) {
        return whiteChecked ? "d2d4 e7e5 d4e5 f8b4" : "e2e4 d7d5 f1b5";
    }

    public static String response(boolean whiteChecked) {
        return whiteChecked ? "c2c3" : "c7c6";
    }

    public static void play(Board board, GameState state, String moves) {
        for (String move : moves.split(" ")) {
            assertEquals(MoveResult.Status.SUCCESS, state.makeMove(board,
                    square(move.substring(0, 2)), square(move.substring(2))).getStatus(), move);
        }
    }
}
