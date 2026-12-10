package ui;

import domain.piece.PieceType;
import domain.state.Move;
import domain.state.Status;

import java.util.List;
import java.util.Map;

public interface GameStateListener {
    default void onTurnChanged(String activePlayerName) {
    }

    default void onGameStatusChanged(Status status) {
    }

    default void onMoveMade(List<Move> moveHistory,
                            Map<PieceType, Integer> piecesCapturedByWhitePlayer,
                            Map<PieceType, Integer> piecesCapturedByBlackPlayer) {
    }
}
