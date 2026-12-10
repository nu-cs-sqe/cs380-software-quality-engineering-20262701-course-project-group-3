package ui;

import domain.Board;
import domain.Location;
import domain.TimeControl;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.state.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewGameSessionTest {
    private static final long SECOND = 1_000_000_000L;

    @ParameterizedTest
    @CsvSource({"UNTIMED, -1", "BLITZ_3_MIN, 180", "RAPID_10_MIN, 600",
        "CLASSICAL_60_MIN, 3600"})
    void createSession_AllPresets_CreatesIndependentInitialState(TimeControl preset, int seconds) {
        SwingTestSupport.onEventThread(() -> {
            AtomicLong time = new AtomicLong(123L);
            AtomicInteger samples = new AtomicInteger();
            LongSupplier source = () -> {
                samples.incrementAndGet();
                return time.get();
            };
            Main.Session old = Main.createSession("Alice", "Bob", preset, source);
            time.addAndGet(2 * SECOND);
            Main.Session fresh = Main.createSession("Cara", "Dan", preset, source);
            assertTrue(old.board != fresh.board);
            assertTrue(old.state != fresh.state);
            assertTrue(old.clock != fresh.clock);
            assertTrue(old.controller != fresh.controller);
            assertTrue(old.statsView != fresh.statsView);
            assertTrue(old.boardView != fresh.boardView);
            assertEquals("Cara", fresh.state.getActivePlayerName());
            assertEquals(PieceColor.WHITE, fresh.state.getActiveColor());
            assertEquals(Status.IN_PROGRESS, fresh.state.getStatus());
            assertInitialBoard(fresh.board);
            assertEquals((long) seconds, fresh.clock.getRemainingSeconds(PieceColor.WHITE));
            assertEquals((long) seconds, fresh.clock.getRemainingSeconds(PieceColor.BLACK));
            assertEquals(seconds < 0 ? -1L : seconds - 2L,
                    old.clock.getRemainingSeconds(PieceColor.WHITE));
            time.addAndGet(SECOND);
            assertEquals(seconds < 0 ? -1L : seconds - 1L,
                    fresh.clock.getRemainingSeconds(PieceColor.WHITE));
            assertEquals((long) seconds, fresh.clock.getRemainingSeconds(PieceColor.BLACK));
            if (seconds < 0) {
                assertEquals(0, samples.get());
            }
            old.clock.pause();
            fresh.clock.pause();
            return null;
        });
    }

    private static void assertInitialBoard(Board board) {
        PieceType[] back = {PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP,
            PieceType.QUEEN, PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK};
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Optional<Piece> piece = board.getPiece(new Location(row, col));
                if (row >= 2 && row <= 5) {
                    assertTrue(piece.isEmpty());
                } else {
                    assertEquals(row < 2 ? PieceColor.BLACK : PieceColor.WHITE,
                            piece.orElseThrow().getColor());
                    assertEquals(row == 1 || row == 6 ? PieceType.PAWN : back[col],
                            piece.orElseThrow().getType());
                }
            }
        }
    }
}
