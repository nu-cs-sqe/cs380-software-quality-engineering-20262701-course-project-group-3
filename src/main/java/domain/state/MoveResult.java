package domain.state;

import java.util.Optional;

public final class MoveResult {
    public enum Status {
        SUCCESS, NO_PIECE, NOT_YOUR_PIECE, ILLEGAL_MOVE, GAME_OVER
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
}
