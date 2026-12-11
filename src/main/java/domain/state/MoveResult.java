package domain.state;

import java.util.Objects;
import java.util.Optional;

public final class MoveResult {
    public enum Status {
        SUCCESS,
        NO_PIECE,
        NOT_YOUR_PIECE,
        ILLEGAL_MOVE,
        GAME_OVER,
        RESIGNED,
        TIMED_OUT,
        ALREADY_OVER
    }

    private final Status status;
    private final Move move;

    public MoveResult(Status status, Move move) {
        this.status = status;
        this.move = move;
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }

    public Status getStatus() {
        return status;
    }

    public Optional<Move> getMove() {
        return Optional.ofNullable(move);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        MoveResult other = (MoveResult) obj;

        return status == other.status && Objects.equals(move, other.move);
    }

    @Override
    public int hashCode() {
        return Objects.hash(status, move);
    }
}
