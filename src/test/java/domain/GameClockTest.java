package domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import domain.piece.PieceColor;
import java.util.concurrent.atomic.AtomicLong;

public class GameClockTest {

    @Test
    void constructor_NegativeMinutes_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new GameClock(-1));
    }

    @Test
    void constructor_ZeroMinutes_InitializesUntimedGame() {
        GameClock clock = new GameClock(0);

        assertFalse(clock.isTimed());
        assertEquals(-1L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(-1L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void constructor_ThreeMinutes_InitializesBlitzGame() {
        GameClock clock = new GameClock(3);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void constructor_TenMinutes_InitializesRapidGame() {
        GameClock clock = new GameClock(10);

        assertEquals(600L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(600L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void constructor_SixtyMinutes_InitializesClassicalGame() {
        GameClock clock = new GameClock(60);

        assertEquals(3600L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(3600L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void constructor_MaxInteger_InitializesWithoutOverflow() {
        GameClock clock = new GameClock(Integer.MAX_VALUE);
        long expectedSeconds = (long) Integer.MAX_VALUE * 60;

        assertEquals(expectedSeconds, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(expectedSeconds, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void isTimed_UntimedGame_ReturnsFalse() {
        GameClock clock = new GameClock(0);

        assertFalse(clock.isTimed());
    }

    @Test
    void isTimed_MinimumPositiveTime_ReturnsTrue() {
        GameClock clock = new GameClock(1);

        assertTrue(clock.isTimed());
    }

    @Test
    void isTimed_BlitzGame_ReturnsTrue() {
        GameClock clock = new GameClock(3);

        assertTrue(clock.isTimed());
    }

    @Test
    void isTimed_ClassicalGame_ReturnsTrue() {
        GameClock clock = new GameClock(60);

        assertTrue(clock.isTimed());
    }

    @Test
    void constructor_OneMinute_InitializesBothPlayersWith60Seconds() {
        GameClock clock = new GameClock(1);

        assertEquals(60L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(60L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void getRemainingSeconds_NullColor_ThrowsIllegalArgumentException() {
        GameClock clock = new GameClock(3);

        assertThrows(IllegalArgumentException.class, () -> clock.getRemainingSeconds(null));
    }

    @Test
    void countdown_NotStarted_DoesNotDecreaseTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        time.set(5_000_000_000L);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_Start_DecreasesWhiteOnly() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(2_000_000_000L);

        assertEquals(178L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_ZeroElapsedTime_KeepsInitialTime() {
        AtomicLong time = new AtomicLong(42_000_000_000L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_BelowOneSecond_KeepsInitialTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(999_000_000L);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_ExactlyOneSecond_DecreasesWhiteTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(1_000_000_000L);

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_JustAboveOneSecond_Keeps179Seconds() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(1_001_000_000L);

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_JustBeforeExpiration_KeepsOneSecond() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(179_999_000_000L);

        assertEquals(1L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_ExactlyAtExpiration_ReachesZero() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(180_000_000_000L);

        assertEquals(0L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_BeyondExpiration_RemainsZero() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(181_000_000_000L);

        assertEquals(0L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_BlackTimer_RemainsUnchanged() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(181_000_000_000L);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_PauseBeforeStart_DoesNotDecreaseTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.pause();
        time.set(5_000_000_000L);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_PauseActiveCountdown_FreezesRemainingTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(1_000_000_000L);

        clock.pause();
        time.set(11_000_000_000L);

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_ResumePreservesFractionalElapsedTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(500_000_000L);
        clock.pause();

        time.set(10_500_000_000L);
        clock.start();
        time.set(11_000_000_000L);

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_RepeatedStartAndPause_DoNotDoubleCountTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(500_000_000L);
        clock.start();

        time.set(1_000_000_000L);
        clock.pause();

        time.set(6_000_000_000L);
        clock.pause();

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_UntimedGame_DoesNotActivateCountdown() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(0, time::get);

        clock.start();
        time.set(10_000_000_000L);
        clock.pause();

        time.set(20_000_000_000L);

        assertFalse(clock.isTimed());
        assertEquals(-1L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(-1L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void switchTurn_WhiteToBlack_FreezesWhiteAndStartsBlack() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        time.set(2_000_000_000L);

        clock.switchTurn();

        assertRemaining(clock, 178L, 180L);

        time.set(5_000_000_000L);

        assertRemaining(clock, 178L, 177L);
    }

    @Test
    void switchTurn_BlackToWhite_FreezesBlackAndResumesWhite() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();

        time.set(2_000_000_000L);
        clock.switchTurn();

        time.set(5_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 178L, 177L);

        time.set(6_000_000_000L);

        assertRemaining(clock, 177L, 177L);
    }

    @Test
    void switchTurn_RepeatedSwitches_PreservesBothRemainingTimes() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();

        time.set(2_000_000_000L);
        clock.switchTurn();
        assertRemaining(clock, 178L, 180L);

        time.set(5_000_000_000L);
        clock.switchTurn();
        assertRemaining(clock, 178L, 177L);

        time.set(9_000_000_000L);
        clock.switchTurn();
        assertRemaining(clock, 174L, 177L);

        time.set(14_000_000_000L);
        clock.switchTurn();
        assertRemaining(clock, 174L, 172L);

        time.set(15_000_000_000L);
        assertRemaining(clock, 173L, 172L);
    }

    @Test
    void switchTurn_ZeroElapsedTime_DoesNotDeductTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        clock.switchTurn();

        assertRemaining(clock, 180L, 180L);

        time.set(1_000_000_000L);

        assertRemaining(clock, 180L, 179L);
    }

    @Test
    void switchTurn_ConsecutiveSwitches_DoesNotDoubleCountTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();

        time.set(2_000_000_000L);

        clock.switchTurn();
        clock.switchTurn();

        assertRemaining(clock, 178L, 180L);

        time.set(3_000_000_000L);

        assertRemaining(clock, 177L, 180L);
    }

    @Test
    void switchTurn_FractionalWhiteTime_PreservesElapsedNanos() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();

        time.set(600_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 180L, 180L);

        time.set(2_600_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 180L, 178L);

        time.set(3_000_000_000L);

        assertRemaining(clock, 179L, 178L);
    }

    @Test
    void switchTurn_FractionalBlackTime_PreservesElapsedNanos() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        clock.switchTurn();

        time.set(600_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 180L, 180L);

        time.set(2_600_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 178L, 180L);

        time.set(3_000_000_000L);

        assertRemaining(clock, 178L, 179L);
    }

    @Test
    void countdown_BlackBelowOneSecond_KeepsInitialTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        clock.switchTurn();

        time.set(999_999_999L);

        assertRemaining(clock, 180L, 180L);
    }

    @Test
    void countdown_BlackExactlyOneSecond_DecreasesBlackTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        clock.switchTurn();

        time.set(1_000_000_000L);

        assertRemaining(clock, 180L, 179L);
    }

    @Test
    void countdown_BlackJustAboveOneSecond_Keeps179Seconds() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        clock.switchTurn();

        time.set(1_000_000_001L);

        assertRemaining(clock, 180L, 179L);
    }

    @Test
    void countdown_BlackJustBeforeExpiration_KeepsOneSecond() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        clock.switchTurn();

        time.set(179_999_999_999L);

        assertRemaining(clock, 180L, 1L);
    }

    @Test
    void countdown_BlackExactlyAtExpiration_ReachesZero() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        clock.switchTurn();

        time.set(180_000_000_000L);

        assertRemaining(clock, 180L, 0L);
        assertTrue(clock.isTimed());
    }

    @Test
    void countdown_BlackBeyondExpiration_RemainsZero() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();
        clock.switchTurn();

        time.set(180_000_000_001L);

        assertRemaining(clock, 180L, 0L);
    }

    @Test
    void switchTurn_ExpiredWhiteClock_PreservesZeroTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();

        time.set(181_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 0L, 180L);

        time.set(183_000_000_000L);

        assertRemaining(clock, 0L, 178L);
    }

    @Test
    void switchTurn_ExpiredBlackClock_PreservesZeroTime() {
        AtomicLong time = new AtomicLong(0L);
        GameClock clock = new GameClock(3, time::get);

        clock.start();

        time.set(2_000_000_000L);
        clock.switchTurn();

        time.set(183_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 178L, 0L);

        time.set(184_000_000_000L);

        assertRemaining(clock, 177L, 0L);
    }

    private void assertRemaining(GameClock clock,
                                 long whiteSeconds,
                                 long blackSeconds) {
        assertEquals(whiteSeconds,
                clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(blackSeconds,
                clock.getRemainingSeconds(PieceColor.BLACK));
    }
}
