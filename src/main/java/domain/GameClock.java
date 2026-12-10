package domain;

import domain.piece.PieceColor;
import java.math.BigInteger;
import java.util.Objects;
import java.util.function.LongSupplier;

public final class GameClock {
    public static final long UNLIMITED_SECONDS = -1L;

    private static final BigInteger NANOS_PER_SECOND =
            BigInteger.valueOf(1_000_000_000L);

    private final boolean timed;
    private final LongSupplier nanoTimeSource;

    private BigInteger whiteRemainingNanos;
    private BigInteger blackRemainingNanos;

    private PieceColor activeColor = PieceColor.WHITE;
    private boolean running;
    private long startedAtNanos;

    public GameClock(int minutesPerPlayer) {
        this(minutesPerPlayer, System::nanoTime);
    }

    public GameClock(int minutesPerPlayer,
                     LongSupplier nanoTimeSource) {
        if (minutesPerPlayer < 0) {
            throw new IllegalArgumentException(
                    "Minutes per player cannot be negative.");
        }

        this.nanoTimeSource = Objects.requireNonNull(
                nanoTimeSource, "Time source cannot be null.");

        timed = minutesPerPlayer > 0;

        BigInteger startingNanos =
                BigInteger.valueOf(minutesPerPlayer * 60L)
                        .multiply(NANOS_PER_SECOND);

        whiteRemainingNanos = startingNanos;
        blackRemainingNanos = startingNanos;
    }

    public boolean isTimed() {
        return timed;
    }

    public long getRemainingSeconds(PieceColor color) {
        if (color == null) {
            throw new IllegalArgumentException(
                    "Color cannot be null.");
        }

        if (!isTimed()) {
            return UNLIMITED_SECONDS;
        }

        BigInteger remainingNanos = getRemainingNanos(color);

        if (running && color == activeColor) {
            long elapsedNanos =
                    nanoTimeSource.getAsLong() - startedAtNanos;

            remainingNanos = remainingNanos.subtract(
                    BigInteger.valueOf(elapsedNanos));
        }

        remainingNanos = remainingNanos.max(BigInteger.ZERO);

        return remainingNanos
                .add(NANOS_PER_SECOND.subtract(BigInteger.ONE))
                .divide(NANOS_PER_SECOND)
                .longValueExact();
    }

    public void start() {
        if (!isTimed() || running) {
            return;
        }

        startedAtNanos = nanoTimeSource.getAsLong();
        running = true;
    }

    public void pause() {
        if (!running) {
            return;
        }

        commitElapsedTime(nanoTimeSource.getAsLong());
        running = false;
    }

    /**
     * Accounts for elapsed time at one instant and stops an expired active clock.
     * Returns true if the active timed player has no time remaining.
     */
    public boolean checkpoint() {
        if (!isTimed()) {
            return false;
        }

        if (running) {
            long now = nanoTimeSource.getAsLong();
            commitElapsedTime(now);
            startedAtNanos = now;
        }

        if (getRemainingNanos(activeColor).signum() == 0) {
            running = false;
            return true;
        }
        return false;
    }

    public void switchTurn() {
        if (!isTimed()) {
            return;
        }

        if (running) {
            long now = nanoTimeSource.getAsLong();
            commitElapsedTime(now);
            startedAtNanos = now;
        }

        advanceActiveColor();
    }

    /**
     * Completes an accepted move without resampling the clock. The caller must
     * have obtained a non-expired checkpoint immediately before committing the move.
     */
    public void finishMove(boolean terminal) {
        if (!isTimed()) {
            return;
        }
        advanceActiveColor();
        if (terminal) {
            running = false;
        }
    }

    /**
     * Stops at the most recent checkpoint without resampling or changing ownership.
     * The caller must have accounted for elapsed time immediately before acceptance.
     */
    public void freezeAtCheckpoint() {
        running = false;
    }

    private void advanceActiveColor() {
        activeColor = activeColor == PieceColor.WHITE
                ? PieceColor.BLACK
                : PieceColor.WHITE;
    }

    private BigInteger getRemainingNanos(PieceColor color) {
        return color == PieceColor.WHITE
                ? whiteRemainingNanos
                : blackRemainingNanos;
    }

    private void commitElapsedTime(long now) {
        long elapsedNanos = now - startedAtNanos;

        BigInteger remainingNanos = getRemainingNanos(activeColor)
                .subtract(BigInteger.valueOf(elapsedNanos))
                .max(BigInteger.ZERO);

        if (activeColor == PieceColor.WHITE) {
            whiteRemainingNanos = remainingNanos;
        } else {
            blackRemainingNanos = remainingNanos;
        }
    }
}