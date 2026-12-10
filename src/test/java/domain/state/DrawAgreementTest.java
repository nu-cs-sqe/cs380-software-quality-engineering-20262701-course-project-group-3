package domain.state;

import domain.Board;
import domain.GameClock;
import domain.piece.PieceColor;
import org.easymock.EasyMock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;
import java.util.function.LongSupplier;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.*;

class DrawAgreementTest {
    private static final long START = 123L;
    private static final long SECOND = 1_000_000_000L;

    @ParameterizedTest
    @CsvSource({"WHITE, false", "WHITE, true", "BLACK, false", "BLACK, true"})
    void agreeDraw_LiveNonRunningClock_EndsWithoutSampling(PieceColor active, boolean timed) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        if (timed) {
            EasyMock.expect(source.getAsLong()).andReturn(START);
            EasyMock.expect(source.getAsLong()).andReturn(START + 2 * SECOND);
        }
        EasyMock.replay(source);
        GameClock clock = new GameClock(timed ? 1 : 0, source);
        GameState state = new GameState("Alice", "Bob", clock);
        Board board = new Board(true);
        clock.start();
        clock.pause();
        CheckFixtures.play(board, state, "e2e4 d7d5 e4d5");
        if (active == WHITE) {
            CheckFixtures.play(board, state, "g8f6");
        }
        assertEquals(active, state.getActiveColor());
        List<Object> before = position(state, board);
        assertThrows(NullPointerException.class, () -> state.agreeDraw(null));
        assertEquals(Status.IN_PROGRESS, state.getStatus());
        assertEquals(before, position(state, board));
        assertTrue(state.agreeDraw(board));
        assertEquals(Status.DRAW_AGREEMENT, state.getStatus());
        assertTrue(state.isGameOver());
        assertTrue(state.getWinner().isEmpty());
        assertTrue(state.getResignedColor().isEmpty());
        assertEquals(before, position(state, board));
        assertEquals(timed ? 58L : -1L, clock.getRemainingSeconds(WHITE));
        assertEquals(timed ? 60L : -1L, clock.getRemainingSeconds(BLACK));
        EasyMock.verify(source);
    }

    private static List<Object> position(GameState state, Board board) {
        return List.of(Arrays.deepToString(board.getSnapshot()), state.getActiveColor(),
                state.getActivePlayerName(), state.getMoveHistory(),
                state.getPiecesCapturedByWhitePlayer(), state.getPiecesCapturedByBlackPlayer(),
                state.getHalfmoveClock(), state.getFullmoveNumber(), state.getEnPassantTarget(),
                state.hasCastlingRight(WHITE, true), state.hasCastlingRight(WHITE, false),
                state.hasCastlingRight(BLACK, true), state.hasCastlingRight(BLACK, false));
    }
}
