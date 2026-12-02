package domain;

import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.Rook;
import domain.piece.Bishop;
import domain.piece.Queen;
import domain.piece.King;
import domain.piece.PieceColor;
import domain.state.Move;
import domain.state.MoveType;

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

    private void initializeBoard() {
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
        for (int i = 0; i < TOTAL_ROWS; i++) {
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

    public Optional<Piece> getPiece(Location location) {
        return Optional.ofNullable(pieces[location.getX()][location.getY()]);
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

        Piece movedPiece = getPiece(move.getFrom())
                .orElseThrow(() -> new IllegalStateException("Piece must exist on the board"));

        if (!movedPiece.equals(move.getMovedPiece())) {
            throw new IllegalArgumentException("Moved pieces do not match");
        }

        Optional<Piece> capturedPiece = getPiece(move.getTo());

        if (!capturedPiece.equals(move.getCapturedPiece())) {
            throw new IllegalArgumentException("Captured pieces do not match");
        }

        setPiece(move.getFrom(), null);
        setPiece(move.getTo(), movedPiece);
    }

    public boolean attackedByPawn(Location square, PieceColor attackerColor) {
        int row = square.getX();
        int col = square.getY();

        // Determine the row where attacking pawns must be located
        int pawnRow = attackerColor == PieceColor.WHITE ? row + 1 : row - 1;

        // Check both diagonal positions
        for (int colOffset : new int[]{-1, 1}) {
            int pawnCol = col + colOffset;

            // Ensure the potential pawn position is within board boundaries
            if (pawnRow >= 0 && pawnRow < 8 && pawnCol >= 0 && pawnCol < 8) {
                Piece piece = getPiece(new Location(pawnRow, pawnCol)).orElse(null);

                // Check whether the piece is a pawn of the attacking color
                if (piece instanceof Pawn && piece.getColor() == attackerColor) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean attackedByKnight(Location square, PieceColor attackerColor) {
        int row = square.getX();
        int col = square.getY();

        // All eight possible knight offsets
        int[][] offsets = {
                {-2, -1},
                {-2, 1},
                {-1, -2},
                {-1, 2},
                {1, -2},
                {1, 2},
                {2, -1},
                {2, 1}
        };

        for (int[] offset : offsets) {
            int newRow = row + offset[0];
            int newCol = col + offset[1];

            // Check that the position is within board boundaries
            if (newRow >= 0 && newRow < 8 && newCol >= 0 && newCol < 8) {
                Piece piece = getPiece(new Location(newRow, newCol)).orElse(null);

                // Check whether the piece is a knight of the attacking color
                if (piece instanceof Knight && piece.getColor() == attackerColor) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean attackedByKing(Location square, PieceColor attackerColor) {
        int[][] directions = {
                {-1, -1}, {-1, 0}, {-1, 1},
                {0, -1}, {0, 1},
                {1, -1}, {1, 0}, {1, 1}
        };

        int row = square.getX();
        int col = square.getY();

        for (int[] direction : directions) {
            int newRow = row + direction[0];
            int newCol = col + direction[1];

            // Check that the adjacent square is within board boundaries
            if (newRow < 0 || newRow >= 8 || newCol < 0 || newCol >= 8) {
                continue;
            }

            Piece piece = getPiece(new Location(newRow, newCol)).orElse(null);

            // Check whether the adjacent piece is a king of the attacking color
            if (piece instanceof King && piece.getColor() == attackerColor) {
                return true;
            }
        }

        return false;
    }

    public boolean attackedByQueen(Location square, PieceColor attackerColor) {
        int targetRow = square.getX();
        int targetCol = square.getY();

        // Check all eight possible directions
        int[][] directions = {
                {-1, 0},  // Up
                {1, 0},   // Down
                {0, -1},  // Left
                {0, 1},   // Right
                {-1, -1}, // Up-left
                {-1, 1},  // Up-right
                {1, -1},  // Down-left
                {1, 1}    // Down-right
        };

        for (int[] direction : directions) {
            int row = targetRow + direction[0];
            int col = targetCol + direction[1];

            // Continue searching in this direction until reaching a piece or board edge
            while (row >= 0 && row < 8 && col >= 0 && col < 8) {
                Piece piece = getPiece(new Location(row, col)).orElse(null);

                if (piece != null) {
                    // Only an attacking queen of the specified color counts
                    if (piece instanceof Queen && piece.getColor() == attackerColor) {
                        return true;
                    }

                    // Any piece blocks the queen's attack
                    break;
                }

                row += direction[0];
                col += direction[1];
            }
        }

        return false;
    }

    public boolean attackedByBishop(Location square, PieceColor attackerColor) {
        // Four diagonal directions
        int[][] directions = {
                {-1, -1},
                {-1, 1},
                {1, -1},
                {1, 1}
        };

        for (int[] direction : directions) {
            int row = square.getX() + direction[0];
            int col = square.getY() + direction[1];

            // Continue along the diagonal while inside the board
            while (row >= 0 && row < 8 && col >= 0 && col < 8) {
                Piece piece = getPiece(new Location(row, col)).orElse(null);

                if (piece != null) {
                    // A bishop of the attacking color attacks the square
                    if (piece instanceof Bishop && piece.getColor() == attackerColor) {
                        return true;
                    }

                    // Any piece blocks the diagonal
                    break;
                }

                row += direction[0];
                col += direction[1];
            }
        }

        return false;
    }

    public boolean attackedByRook(Location square, PieceColor attackerColor) {
        int row = square.getX();
        int col = square.getY();

        // Check all four directions: up, down, left, right
        int[][] directions = {
                {-1, 0},
                {1, 0},
                {0, -1},
                {0, 1}
        };

        for (int[] direction : directions) {
            int currentRow = row + direction[0];
            int currentCol = col + direction[1];

            while (currentRow >= 0 && currentRow < 8 && currentCol >= 0 && currentCol < 8) {
                Piece piece = getPiece(new Location(currentRow, currentCol)).orElse(null);

                if (piece != null) {
                    // A piece blocks the path, so only check whether it is an attacking rook
                    if (piece instanceof Rook && piece.getColor() == attackerColor) {
                        return true;
                    }

                    // Any piece blocks further attacks in this direction
                    break;
                }

                currentRow += direction[0];
                currentCol += direction[1];
            }
        }

        return false;
    }

    public boolean isSquareAttacked(Location square, PieceColor attackerColor) {
        return attackedByPawn(square, attackerColor)
                || attackedByKnight(square, attackerColor)
                || attackedByKing(square, attackerColor)
                || attackedByQueen(square, attackerColor)
                || attackedByBishop(square, attackerColor)
                || attackedByRook(square, attackerColor);
    }

    public Optional<Location> findKing(PieceColor color) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Location location = new Location(row, col);
                Piece piece = getPiece(location).orElse(null);

                if (piece instanceof King && piece.getColor() == color) {
                    return Optional.of(location);
                }
            }
        }

        return Optional.empty();
    }

    public boolean isKingAttacked(PieceColor color) {
        Optional<Location> kingLocation = findKing(color);

        if (kingLocation.isEmpty()) {
            return false;
        }

        PieceColor attackerColor = (color == WHITE) ? BLACK : WHITE;

        return isSquareAttacked(kingLocation.get(), attackerColor);
    }
}