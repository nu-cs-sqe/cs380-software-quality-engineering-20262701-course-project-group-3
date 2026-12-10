package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import domain.piece.PieceColor;
import java.util.function.LongSupplier;
import org.easymock.EasyMock;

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
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        setTime(timeSource, 5_000_000_000L);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_Start_DecreasesWhiteOnly() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 2_000_000_000L);

        assertEquals(178L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_ZeroElapsedTime_KeepsInitialTime() {
        LongSupplier timeSource = mockTimeSource(42_000_000_000L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_BelowOneSecond_KeepsInitialTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 999_000_000L);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_ExactlyOneSecond_DecreasesWhiteTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 1_000_000_000L);

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_JustAboveOneSecond_Keeps179Seconds() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 1_001_000_000L);

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_JustBeforeExpiration_KeepsOneSecond() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 179_999_000_000L);

        assertEquals(1L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_ExactlyAtExpiration_ReachesZero() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 180_000_000_000L);

        assertEquals(0L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_BeyondExpiration_RemainsZero() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 181_000_000_000L);

        assertEquals(0L, clock.getRemainingSeconds(PieceColor.WHITE));
    }

    @Test
    void countdown_BlackTimer_RemainsUnchanged() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 181_000_000_000L);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_PauseBeforeStart_DoesNotDecreaseTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.pause();
        setTime(timeSource, 5_000_000_000L);

        assertEquals(180L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_PauseActiveCountdown_FreezesRemainingTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 1_000_000_000L);

        clock.pause();
        setTime(timeSource, 11_000_000_000L);

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_ResumePreservesFractionalElapsedTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 500_000_000L);
        clock.pause();

        setTime(timeSource, 10_500_000_000L);
        clock.start();
        setTime(timeSource, 11_000_000_000L);

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_RepeatedStartAndPause_DoNotDoubleCountTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 500_000_000L);
        clock.start();

        setTime(timeSource, 1_000_000_000L);
        clock.pause();

        setTime(timeSource, 6_000_000_000L);
        clock.pause();

        assertEquals(179L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(180L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void countdown_UntimedGame_DoesNotActivateCountdown() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(0, timeSource);

        clock.start();
        setTime(timeSource, 10_000_000_000L);
        clock.pause();

        setTime(timeSource, 20_000_000_000L);

        assertFalse(clock.isTimed());
        assertEquals(-1L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(-1L, clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @Test
    void switchTurn_WhiteToBlack_FreezesWhiteAndStartsBlack() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        setTime(timeSource, 2_000_000_000L);

        clock.switchTurn();

        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 5_000_000_000L);

        assertRemaining(clock, 178L, 177L);
    }

    @Test
    void switchTurn_BlackToWhite_FreezesBlackAndResumesWhite() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        clock.switchTurn();

        setTime(timeSource, 5_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 178L, 177L);

        setTime(timeSource, 6_000_000_000L);

        assertRemaining(clock, 177L, 177L);
    }

    @Test
    void switchTurn_RepeatedSwitches_PreservesBothRemainingTimes() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        clock.switchTurn();
        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 5_000_000_000L);
        clock.switchTurn();
        assertRemaining(clock, 178L, 177L);

        setTime(timeSource, 9_000_000_000L);
        clock.switchTurn();
        assertRemaining(clock, 174L, 177L);

        setTime(timeSource, 14_000_000_000L);
        clock.switchTurn();
        assertRemaining(clock, 174L, 172L);

        setTime(timeSource, 15_000_000_000L);
        assertRemaining(clock, 173L, 172L);
    }

    @Test
    void switchTurn_ZeroElapsedTime_DoesNotDeductTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        assertRemaining(clock, 180L, 180L);

        setTime(timeSource, 1_000_000_000L);

        assertRemaining(clock, 180L, 179L);
    }

    @Test
    void switchTurn_ConsecutiveSwitches_DoesNotDoubleCountTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 2_000_000_000L);

        clock.switchTurn();
        clock.switchTurn();

        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 3_000_000_000L);

        assertRemaining(clock, 177L, 180L);
    }

    @Test
    void switchTurn_FractionalWhiteTime_PreservesElapsedNanos() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 600_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 180L, 180L);

        setTime(timeSource, 2_600_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 180L, 178L);

        setTime(timeSource, 3_000_000_000L);

        assertRemaining(clock, 179L, 178L);
    }

    @Test
    void switchTurn_FractionalBlackTime_PreservesElapsedNanos() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 600_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 180L, 180L);

        setTime(timeSource, 2_600_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 3_000_000_000L);

        assertRemaining(clock, 178L, 179L);
    }

    @Test
    void countdown_BlackBelowOneSecond_KeepsInitialTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 999_999_999L);

        assertRemaining(clock, 180L, 180L);
    }

    @Test
    void countdown_BlackExactlyOneSecond_DecreasesBlackTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 1_000_000_000L);

        assertRemaining(clock, 180L, 179L);
    }

    @Test
    void countdown_BlackJustAboveOneSecond_Keeps179Seconds() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 1_000_000_001L);

        assertRemaining(clock, 180L, 179L);
    }

    @Test
    void countdown_BlackJustBeforeExpiration_KeepsOneSecond() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 179_999_999_999L);

        assertRemaining(clock, 180L, 1L);
    }

    @Test
    void countdown_BlackExactlyAtExpiration_ReachesZero() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 180_000_000_000L);

        assertRemaining(clock, 180L, 0L);
        assertTrue(clock.isTimed());
    }

    @Test
    void countdown_BlackBeyondExpiration_RemainsZero() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 180_000_000_001L);

        assertRemaining(clock, 180L, 0L);
    }

    @Test
    void switchTurn_ExpiredWhiteClock_PreservesZeroTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 181_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 0L, 180L);

        setTime(timeSource, 183_000_000_000L);

        assertRemaining(clock, 0L, 178L);
    }

    @Test
    void switchTurn_ExpiredBlackClock_PreservesZeroTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        clock.switchTurn();

        setTime(timeSource, 183_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 178L, 0L);

        setTime(timeSource, 184_000_000_000L);

        assertRemaining(clock, 177L, 0L);
    }

    @Test
    void switchTurn_RunningClock_ReadsTimeSourceExactlyOnce() {
        LongSupplier timeSource = EasyMock.mock(LongSupplier.class);

        EasyMock.expect(timeSource.getAsLong()).andReturn(0L).once();
        EasyMock.replay(timeSource);

        GameClock clock = new GameClock(3, timeSource);
        clock.start();

        EasyMock.verify(timeSource);
        EasyMock.reset(timeSource);

        EasyMock.expect(timeSource.getAsLong())
                .andReturn(2_000_000_000L).once();
        EasyMock.replay(timeSource);

        clock.switchTurn();

        EasyMock.verify(timeSource);

        setTime(timeSource, 2_000_000_000L);
        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 3_000_000_000L);
        assertRemaining(clock, 178L, 179L);
    }

    @Test
    void pause_BlackTurn_FreezesBothClocks() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        clock.switchTurn();

        setTime(timeSource, 5_000_000_000L);
        clock.pause();

        assertRemaining(clock, 178L, 177L);

        setTime(timeSource, 15_000_000_000L);

        assertRemaining(clock, 178L, 177L);
    }

    @Test
    void start_PausedBlackTurn_ResumesBlackCountdown() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        clock.switchTurn();

        setTime(timeSource, 5_000_000_000L);
        clock.pause();

        setTime(timeSource, 15_000_000_000L);
        clock.start();

        assertRemaining(clock, 178L, 177L);

        setTime(timeSource, 17_000_000_000L);

        assertRemaining(clock, 178L, 175L);
    }

    @Test
    void pause_BlackFractionalTime_PreservesElapsedNanos() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 500_000_000L);
        clock.pause();

        assertRemaining(clock, 180L, 180L);

        setTime(timeSource, 10_500_000_000L);
        clock.start();

        setTime(timeSource, 11_000_000_000L);

        assertRemaining(clock, 180L, 179L);
    }

    @Test
    void countdown_RepeatedBlackStartAndPause_DoesNotDoubleCountTime() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 500_000_000L);
        clock.start();

        setTime(timeSource, 1_000_000_000L);
        clock.pause();

        assertRemaining(clock, 180L, 179L);

        setTime(timeSource, 6_000_000_000L);
        clock.pause();

        assertRemaining(clock, 180L, 179L);
    }

    @Test
    void switchTurn_BeforeFirstStart_ChangesActiveColorWithoutStarting() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        setTime(timeSource, 5_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 180L, 180L);

        setTime(timeSource, 10_000_000_000L);

        assertRemaining(clock, 180L, 180L);

        clock.start();

        setTime(timeSource, 12_000_000_000L);

        assertRemaining(clock, 180L, 178L);
    }

    @Test
    void switchTurn_PausedClock_ChangesActiveColorWithoutResuming() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();

        setTime(timeSource, 2_000_000_000L);
        clock.pause();

        setTime(timeSource, 7_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, 178L, 180L);

        setTime(timeSource, 12_000_000_000L);

        assertRemaining(clock, 178L, 180L);

        clock.start();

        setTime(timeSource, 15_000_000_000L);

        assertRemaining(clock, 178L, 177L);
    }

    @Test
    void countdown_ExpiredBlackPauseAndResume_RemainsZero() {
        LongSupplier timeSource = mockTimeSource(0L);
        GameClock clock = new GameClock(3, timeSource);

        clock.start();
        clock.switchTurn();

        setTime(timeSource, 181_000_000_000L);

        assertRemaining(clock, 180L, 0L);

        clock.pause();

        assertRemaining(clock, 180L, 0L);

        setTime(timeSource, 191_000_000_000L);

        assertRemaining(clock, 180L, 0L);

        clock.start();

        setTime(timeSource, 192_000_000_000L);

        assertRemaining(clock, 180L, 0L);
        assertTrue(clock.isTimed());
    }

    @Test
    void countdown_UntimedLifecycle_DoesNotReadTimeSource() {
        LongSupplier timeSource = EasyMock.mock(LongSupplier.class);
        EasyMock.replay(timeSource);

        GameClock clock = new GameClock(0, timeSource);

        assertRemaining(clock, -1L, -1L);

        clock.start();
        clock.switchTurn();
        clock.switchTurn();

        assertRemaining(clock, -1L, -1L);

        clock.pause();
        clock.switchTurn();
        clock.start();

        assertRemaining(clock, -1L, -1L);
        assertFalse(clock.isTimed());

        EasyMock.verify(timeSource);
    }

    @Test
    void switchTurn_MaxLongNanosMinutes_PreservesRemainingTime() {
        LongSupplier timeSource = mockTimeSource(0L);

        int minutes = 153_722_867;
        long expectedSeconds = minutes * 60L;

        GameClock clock = new GameClock(minutes, timeSource);

        assertRemaining(clock, expectedSeconds, expectedSeconds);

        clock.start();

        setTime(timeSource, 1_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, expectedSeconds - 1L, expectedSeconds);
    }

    @Test
    void switchTurn_MinOverflowMinutes_PreservesRemainingTime() {
        LongSupplier timeSource = mockTimeSource(0L);

        int minutes = 153_722_868;
        long expectedSeconds = minutes * 60L;

        GameClock clock = new GameClock(minutes, timeSource);

        assertRemaining(clock, expectedSeconds, expectedSeconds);

        clock.start();

        setTime(timeSource, 1_000_000_000L);
        clock.switchTurn();

        assertRemaining(clock, expectedSeconds - 1L, expectedSeconds);
    }

    @Test
    void countdown_MaxIntegerMinutes_SwitchesAndPausesWithoutOverflow() {
        LongSupplier timeSource = mockTimeSource(0L);

        long expectedSeconds = Integer.MAX_VALUE * 60L;

        GameClock clock = new GameClock(Integer.MAX_VALUE, timeSource);

        assertRemaining(clock, expectedSeconds, expectedSeconds);

        clock.start();

        setTime(timeSource, 1_000_000_000L);
        clock.switchTurn();

        setTime(timeSource, 3_000_000_000L);
        clock.pause();

        assertRemaining(clock,
                expectedSeconds - 1L,
                expectedSeconds - 2L);
    }

    @Test
    void constructor_NullTimeSource_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new GameClock(3, null));
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 59999999999, false", "WHITE, 60000000000, true",
        "WHITE, 60000000001, true", "WHITE, 90000000000, true",
        "BLACK, 59999999999, false", "BLACK, 60000000000, true",
        "BLACK, 60000000001, true", "BLACK, 90000000000, true"})
    void checkpoint_ActiveDeadline_StopsOnlyAtZero(PieceColor active,
                                                  long elapsed, boolean expired) {
        long start = 7_000_000_000L;
        long sample = start + elapsed;
        LongSupplier source = expired
                ? strictTimeSource(start, sample)
                : strictTimeSource(start, sample, sample, sample + 1L);
        GameClock clock = new GameClock(1, source);
        if (active == PieceColor.BLACK) {
            clock.switchTurn();
        }
        clock.start();

        assertEquals(expired, clock.checkpoint());
        long remaining = expired ? 0L : 1L;
        assertRemaining(clock, active == PieceColor.WHITE ? remaining : 60L,
                active == PieceColor.BLACK ? remaining : 60L);
        if (expired) {
            assertTrue(clock.checkpoint());
        } else {
            assertEquals(0L, clock.getRemainingSeconds(active));
        }
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"0, WHITE, false, 0, -1, false", "1, WHITE, false, 0, 60, false",
        "1, BLACK, false, 0, 60, false", "1, WHITE, true, 2000000000, 58, false",
        "1, BLACK, true, 2000000000, 58, false", "1, WHITE, true, 60000000000, 0, true",
        "1, BLACK, true, 60000000000, 0, true"})
    void checkpoint_InactiveClock_UsesStoredTimeWithoutSampling(int minutes,
            PieceColor active, boolean paused, long elapsed, long remaining, boolean expired) {
        long start = 7_000_000_000L;
        LongSupplier source = paused
                ? strictTimeSource(start, start + elapsed) : strictTimeSource();
        GameClock clock = new GameClock(minutes, source);
        if (active == PieceColor.BLACK) {
            clock.switchTurn();
        }
        if (paused) {
            clock.start();
            clock.pause();
        }
        long other = minutes == 0 ? -1L : 60L;

        assertEquals(expired, clock.checkpoint());
        assertEquals(expired, clock.checkpoint());
        assertRemaining(clock, active == PieceColor.WHITE ? remaining : other,
                active == PieceColor.BLACK ? remaining : other);
        EasyMock.verify(source);
    }

    @Test
    void checkpoint_LargeDurationAndNanoTimeWrap_PreservesElapsedTime() {
        long start = Long.MAX_VALUE - 499_999_999L;
        long sample = Long.MIN_VALUE + 500_000_000L;
        LongSupplier source = strictTimeSource(start, sample, sample);
        GameClock clock = new GameClock(Integer.MAX_VALUE, source);
        long seconds = Integer.MAX_VALUE * 60L;
        clock.start();

        assertFalse(clock.checkpoint());
        assertRemaining(clock, seconds - 1L, seconds);
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE", "BLACK"})
    void finishMove_InTimeCheckpoint_UsesAcceptedTimestamp(PieceColor active) {
        long start = 7_000_000_000L;
        long accepted = start + 59_999_999_999L;
        LongSupplier source = strictTimeSource(start, accepted, accepted + 3_000_000_000L);
        GameClock clock = new GameClock(1, source);
        if (active == PieceColor.BLACK) {
            clock.switchTurn();
        }
        clock.start();
        assertFalse(clock.checkpoint());

        clock.finishMove(false);

        assertRemaining(clock, active == PieceColor.WHITE ? 1L : 57L,
                active == PieceColor.BLACK ? 1L : 57L);
        EasyMock.verify(source);
    }

    @Test
    void finishMove_RepeatedFractionalCheckpoints_PreserveExactDebits() {
        long start = 7_000_000_000L;
        LongSupplier source = strictTimeSource(start, start + 400_000_000L,
                start + 900_000_000L, start + 900_000_000L,
                start + 1_400_000_000L, start + 1_500_000_000L,
                start + 1_500_000_000L, start + 2_400_000_000L,
                start + 2_500_000_000L);
        GameClock clock = new GameClock(1, source);
        clock.start();
        assertFalse(clock.checkpoint());
        assertFalse(clock.checkpoint());
        assertRemaining(clock, 60L, 60L);
        clock.finishMove(false);
        assertFalse(clock.checkpoint());
        clock.finishMove(false);
        assertFalse(clock.checkpoint());

        assertRemaining(clock, 59L, 60L);
        assertEquals(59L, clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(58L, clock.getRemainingSeconds(PieceColor.WHITE));
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"WHITE", "BLACK"})
    void finishMove_TerminalCheckpoint_FreezesBothClocks(PieceColor active) {
        long start = 7_000_000_000L;
        LongSupplier source = strictTimeSource(start, start + 7_250_000_000L);
        GameClock clock = new GameClock(1, source);
        if (active == PieceColor.BLACK) {
            clock.switchTurn();
        }
        clock.start();
        assertFalse(clock.checkpoint());

        clock.finishMove(true);

        assertRemaining(clock, active == PieceColor.WHITE ? 53L : 60L,
                active == PieceColor.BLACK ? 53L : 60L);
        assertFalse(clock.checkpoint());
        clock.pause();
        assertRemaining(clock, active == PieceColor.WHITE ? 53L : 60L,
                active == PieceColor.BLACK ? 53L : 60L);
        EasyMock.verify(source);
    }

    @ParameterizedTest
    @CsvSource({"0, false", "1, false", "1, true"})
    void finishMove_NonRunningClock_DoesNotSampleOrResume(int minutes, boolean paused) {
        long start = 7_000_000_000L;
        long resume = start + 20_000_000_000L;
        LongSupplier source;
        if (minutes == 0) {
            source = strictTimeSource();
        } else if (paused) {
            source = strictTimeSource(start, start + 2_000_000_000L,
                    resume, resume + 3_000_000_000L);
        } else {
            source = strictTimeSource(resume, resume + 3_000_000_000L);
        }
        GameClock clock = new GameClock(minutes, source);
        if (paused) {
            clock.start();
            clock.pause();
        }
        assertFalse(clock.checkpoint());

        clock.finishMove(false);

        if (minutes == 0) {
            clock.start();
            assertFalse(clock.checkpoint());
            clock.finishMove(true);
            assertRemaining(clock, -1L, -1L);
        } else {
            long white = paused ? 58L : 60L;
            assertRemaining(clock, white, 60L);
            assertFalse(clock.checkpoint());
            clock.start();
            assertRemaining(clock, white, 57L);
        }
        EasyMock.verify(source);
    }

    private LongSupplier strictTimeSource(long... timestamps) {
        LongSupplier source = EasyMock.strictMock(LongSupplier.class);
        for (long timestamp : timestamps) {
            EasyMock.expect(source.getAsLong()).andReturn(timestamp);
        }
        EasyMock.replay(source);
        return source;
    }

    private LongSupplier mockTimeSource(long initialNanos) {
        LongSupplier timeSource = EasyMock.mock(LongSupplier.class);
        setTime(timeSource, initialNanos);
        return timeSource;
    }

    private void setTime(LongSupplier timeSource, long nanos) {
        EasyMock.reset(timeSource);
        EasyMock.expect(timeSource.getAsLong()).andStubReturn(nanos);
        EasyMock.replay(timeSource);
    }

    private void assertRemaining(GameClock clock,
                                 long whiteSeconds,
                                 long blackSeconds) {
        assertEquals(whiteSeconds,
                clock.getRemainingSeconds(PieceColor.WHITE));
        assertEquals(blackSeconds,
                clock.getRemainingSeconds(PieceColor.BLACK));
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 1", "BLACK, 1", "WHITE, 0", "BLACK, 0", "WHITE, 2", "BLACK, 2", "WHITE, 3", "BLACK, 3"})
    void freezeAtCheckpoint_AcceptedSample_StopsWithoutSwitching(PieceColor active, int mode) {
        long start = 123L;
        long resume = 90_000_000_123L;
        LongSupplier source;
        if (mode == 0) {
            source = strictTimeSource();
        } else if (mode == 3) {
            source = strictTimeSource(resume, resume + 3_000_000_000L);
        } else {
            source = strictTimeSource(start, start + 7_000_000_000L,
                    resume, resume + 3_000_000_000L);
        }
        GameClock clock = new GameClock(mode == 0 ? 0 : 1, source);
        if (active == PieceColor.BLACK) {
            clock.switchTurn();
        }
        if (mode != 3) {
            clock.start();
        }
        if (mode == 2) {
            clock.pause();
        }
        assertFalse(clock.checkpoint());
        clock.freezeAtCheckpoint();
        clock.freezeAtCheckpoint();
        long charged = mode == 3 ? 60L : 53L;
        long white = mode == 0 ? -1L : active == PieceColor.WHITE ? charged : 60L;
        long black = mode == 0 ? -1L : active == PieceColor.BLACK ? charged : 60L;
        assertRemaining(clock, white, black);
        clock.start();
        assertRemaining(clock, mode != 0 && active == PieceColor.WHITE ? charged - 3L : white,
                mode != 0 && active == PieceColor.BLACK ? charged - 3L : black);
        EasyMock.verify(source);
    }

}
