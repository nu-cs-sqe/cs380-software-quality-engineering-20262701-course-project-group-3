package domain;

import domain.piece.Knight;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.Rook;
import domain.piece.Bishop;
import domain.piece.Queen;
import domain.piece.King;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.state.Move;
import domain.state.MoveType;
import domain.state.RookMovement;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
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
        pieces[location.getRow()][location.getCol()] = piece;
    }

    public Optional<Piece> getPiece(Location location) {
        return Optional.ofNullable(pieces[location.getRow()][location.getCol()]);
    }

    /**
     * Tests material-based mating impossibility for the specified side.
     * A false result does not prove that a legal mating continuation exists.
     */
    public boolean hasInsufficientMatingMaterial(PieceColor color) {
        List<PieceType> own = nonKingMaterial(color);
        if (own.isEmpty()) {
            return true;
        }
        List<PieceType> opponent = nonKingMaterial(color == WHITE ? BLACK : WHITE);
        if (own.size() == 1 && own.contains(PieceType.KNIGHT)) {
            return opponent.stream().allMatch(type -> type == PieceType.QUEEN);
        }
        return own.stream().allMatch(type -> type == PieceType.BISHOP)
                && !opponent.contains(PieceType.PAWN)
                && !opponent.contains(PieceType.KNIGHT)
                && bishopComplexes().size() == 1;
    }

    private List<PieceType> nonKingMaterial(PieceColor color) {
        List<PieceType> material = new ArrayList<>();
        for (Piece[] row : pieces) {
            for (Piece piece : row) {
                if (piece != null && piece.getColor() == color && !(piece instanceof King)) {
                    material.add(piece.getType());
                }
            }
        }
        return material;
    }

    private Set<Integer> bishopComplexes() {
        Set<Integer> complexes = new HashSet<>();
        for (int row = 0; row < TOTAL_ROWS; row++) {
            for (int col = 0; col < TOTAL_COLS; col++) {
                if (pieces[row][col] instanceof Bishop) {
                    complexes.add((row + col) % 2);
                }
            }
        }
        return complexes;
    }

    public Board copy() {
        Board boardCopy = new Board(false);

        for (int row = 0; row < TOTAL_ROWS; row++) {
            for (int col = 0; col < TOTAL_COLS; col++) {
                Piece pieceToCopy = pieces[row][col];

                if (pieceToCopy == null) {
                    continue;
                }

                boardCopy.setPiece(new Location(row, col), pieceToCopy.makeCopy());
            }
        }

        return boardCopy;
    }

    public void applyMove(Move move) {
        Piece movedPiece = getPiece(move.getFrom())
                .orElseThrow(() ->
                        new IllegalStateException("Piece must exist on the board"));

        if (!movedPiece.equals(move.getMovedPiece())) {
            throw new IllegalArgumentException("Moved pieces do not match");
        }

        if (move.getMoveType() == MoveType.CASTLE) {
            applyCastle(move, movedPiece);
            return;
        }

        boolean enPassant = move.getMoveType() == MoveType.EN_PASSANT;
        Location capturedLocation = enPassant
                ? move.getCapturedLocation().orElseThrow(() ->
                        new IllegalArgumentException("En passant requires a captured location"))
                : move.getTo();
        if (enPassant && getPiece(move.getTo()).isPresent()) {
            throw new IllegalArgumentException("En passant destination must be empty");
        }

        if (enPassant && !capturedLocation.equals(
                new Location(move.getFrom().getRow(), move.getTo().getCol()))) {
            throw new IllegalArgumentException("En passant captured location does not match");
        }

        Optional<Piece> capturedPiece = getPiece(capturedLocation);

        if (!capturedPiece.equals(move.getCapturedPiece())) {
            throw new IllegalArgumentException("Captured pieces do not match");
        }

        if (enPassant && capturedPiece.orElseThrow().getColor() == movedPiece.getColor()) {
            throw new IllegalArgumentException("En passant requires an opposing pawn");
        }

        Piece resultingPiece = move.getPromotion().isPresent()
                ? move.getResultingPiece() : movedPiece;

        setPiece(move.getFrom(), null);
        if (enPassant) {
            setPiece(capturedLocation, null);
        }
        setPiece(move.getTo(), resultingPiece);
    }

    private void applyCastle(Move move, Piece king) {
        RookMovement rookMovement = move.getRookMovement().orElseThrow(() ->
                new IllegalArgumentException("Castling requires rook movement"));
        validateCastlingGeometry(move, rookMovement, king.getColor());
        Piece rook = getPiece(rookMovement.getFrom()).orElseThrow(() ->
                new IllegalArgumentException("Castling requires a rook"));
        if (!(rook instanceof Rook) || rook.getColor() != king.getColor()) {
            throw new IllegalArgumentException("Castling requires a friendly rook");
        }
        if (getPiece(move.getTo()).isPresent() || getPiece(rookMovement.getTo()).isPresent()) {
            throw new IllegalArgumentException("Castling destinations must be empty");
        }

        setPiece(move.getFrom(), null);
        setPiece(rookMovement.getFrom(), null);
        setPiece(move.getTo(), king);
        setPiece(rookMovement.getTo(), rook);
    }

    private void validateCastlingGeometry(Move move, RookMovement rookMovement,
                                          PieceColor color) {
        int row = color == WHITE ? 7 : 0;
        boolean kingside = move.getTo().getCol() == 6;
        if (!move.getFrom().equals(new Location(row, 4))
                || !move.getTo().equals(new Location(row, kingside ? 6 : 2))
                || !rookMovement.getFrom().equals(new Location(row, kingside ? 7 : 0))
                || !rookMovement.getTo().equals(new Location(row, kingside ? 5 : 3))) {
            throw new IllegalArgumentException("Invalid castling geometry");
        }
    }

    public boolean attackedByPawn(Location square, PieceColor attackerColor) {
        int row = square.getRow();
        int col = square.getCol();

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
        int row = square.getRow();
        int col = square.getCol();

        for (int[] offset : Knight.OFFSETS) {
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
        int row = square.getRow();
        int col = square.getCol();

        for (int[] direction : King.DIRECTIONS) {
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
        int targetRow = square.getRow();
        int targetCol = square.getCol();

        for (int[] direction : Queen.DIRECTIONS) {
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
        for (int[] direction : Bishop.DIRECTIONS) {
            int row = square.getRow() + direction[0];
            int col = square.getCol() + direction[1];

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
        int row = square.getRow();
        int col = square.getCol();

        for (int[] direction : Rook.DIRECTIONS) {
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