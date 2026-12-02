package domain;

import domain.piece.Piece;
import domain.piece.Pawn;
import domain.piece.Rook;
import domain.piece.Knight;
import domain.piece.Bishop;
import domain.piece.Queen;
import domain.piece.King;
import domain.state.Move;
import domain.state.MoveType;

import java.util.Objects;
import java.util.Optional;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;

public class Board {

    private static final int TOTAL_ROWS = 8;
    private static final int TOTAL_COLS = 8;

    private Piece[][] pieces;

    public Board(boolean initialize) {
        pieces = new Piece[TOTAL_ROWS][TOTAL_COLS];

        if (initialize) {
            initializeBoard();
        }
    }

    private void initializeBoard(){
        pieces = new Piece[TOTAL_ROWS][TOTAL_COLS];

        // Initialize pawns
        for (int i = 0; i < TOTAL_COLS; i++) {
            pieces[1][i] = new Pawn(BLACK);
            pieces[6][i] = new Pawn(WHITE);
        }

        // Initialize rooks
        pieces[0][0] = new Rook(BLACK);
        pieces[0][7] = new Rook(BLACK);
        pieces[7][0] = new Rook(WHITE);
        pieces[7][7] = new Rook(WHITE);

        // Initialize knights
        pieces[0][1] = new Knight(BLACK);
        pieces[0][6] = new Knight(BLACK);
        pieces[7][1] = new Knight(WHITE);
        pieces[7][6] = new Knight(WHITE);

        // Initialize bishops
        pieces[0][2] = new Bishop(BLACK);
        pieces[0][5] = new Bishop(BLACK);
        pieces[7][2] = new Bishop(WHITE);
        pieces[7][5] = new Bishop(WHITE);

        // Initialize queens and kings
        pieces[0][3] = new Queen(BLACK);
        pieces[0][4] = new King(BLACK);
        pieces[7][3] = new Queen(WHITE);
        pieces[7][4] = new King(WHITE);
    }

    public Piece[][] getSnapshot() {
        Piece[][] snapshot = new Piece[TOTAL_ROWS][TOTAL_COLS];
        for(int i = 0; i < TOTAL_ROWS; i++) {
            for (int j = 0; j < TOTAL_COLS; j++) {
                if (pieces[i][j] != null) {
                    snapshot[i][j] = pieces[i][j].makeCopy();
                }
            }
        }
        return snapshot;
    }

    public void setPiece(Location location, Piece piece) {
        pieces[location.getX()][location.getY()] = piece;
    }

    public Piece getPiece(Location location) {
        return pieces[location.getX()][location.getY()];
    }

    public Board copy() {
        Board boardCopy = new Board(false);

        for (int i = 0; i < TOTAL_ROWS; i++) {
            for (int j = 0; j < TOTAL_COLS; j++) {
                Piece pieceToCopy = pieces[i][j];

                if (pieceToCopy == null) {
                    continue;
                }

                boardCopy.setPiece(new Location(i, j), pieceToCopy.makeCopy());
            }
        }

        return boardCopy;
    }

    public void applyMove(Move move) {
        if (move.getMoveType() == MoveType.CASTLE) {
            throw new UnsupportedOperationException("Castling is not supported yet");
        }
        if (move.getMoveType() == MoveType.EN_PASSANT) {
            throw new UnsupportedOperationException("En passant is not supported yet");
        }
        if (move.getPromotion().isPresent()) {
            throw new UnsupportedOperationException("Promotion is not supported yet");
        }

        Piece movedPiece = Optional.ofNullable(getPiece(move.getFrom()))
            .orElseThrow(() -> new IllegalStateException("Piece must exist on the board"));

        if (!movedPiece.equals(move.getMovedPiece())) {
            throw new IllegalArgumentException("Moved pieces do not match");
        }

        Piece capturedPiece = getPiece(move.getTo());
        Piece moveCapturedPiece = move.getCapturedPiece().orElse(null);

        if (!Objects.equals(capturedPiece, moveCapturedPiece)) {
            throw new IllegalArgumentException("Captured pieces do not match");
        }

        setPiece(move.getFrom(), null);
        setPiece(move.getTo(), movedPiece);
    }
}
