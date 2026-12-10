
package domain.state;

import domain.Location;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.Piece;
import domain.piece.PieceType;
import domain.piece.PieceColor;

import domain.piece.Queen;
import domain.piece.Rook;
import domain.piece.Bishop;
import domain.piece.Knight;

import java.util.Objects;
import java.util.Optional;

public final class Move {
    private final Location from;
    private final Location to;
    private final Piece movedPiece;
    private final Piece capturedPiece;
    private final PieceType promotion;
    private final MoveType moveType;
    private final RookMovement rookMovement;
    private final Location capturedLocation;

    public Move(Location from, Location to, Piece movedPiece,
                Piece capturedPiece, PieceType promotion, MoveType moveType) {
        this(from, to, movedPiece, capturedPiece, promotion, moveType, null, null);
    }

    public Move(Location from, Location to, Piece movedPiece,
                Piece capturedPiece, PieceType promotion, MoveType moveType,
                RookMovement rookMovement) {
        this(from, to, movedPiece, capturedPiece, promotion,
                moveType, rookMovement, null);
    }

    public Move(Location from, Location to, Piece movedPiece,
                Piece capturedPiece, PieceType promotion, MoveType moveType,
                RookMovement rookMovement, Location capturedLocation)
            throws IllegalArgumentException {
        this.from = Optional.ofNullable(from)
                .orElseThrow(() -> new IllegalArgumentException("From location must not be null"));
        this.to = Optional.ofNullable(to)
                .orElseThrow(() -> new IllegalArgumentException("To location must not be null"));
        this.movedPiece = Optional.ofNullable(movedPiece)
                .orElseThrow(() -> new IllegalArgumentException("Moved piece must not be null"));
        this.moveType = Optional.ofNullable(moveType)
                .orElseThrow(() -> new IllegalArgumentException("Move type must not be null"));
        this.capturedPiece = capturedPiece;
        this.promotion = promotion;
        this.rookMovement = rookMovement;
        this.capturedLocation = capturedLocation;

        validatePromotion(movedPiece, to, promotion);
        validateSpecialMove(moveType, movedPiece, capturedPiece, promotion);
    }

    private static void validatePromotion(
            Piece movedPiece, Location to, PieceType promotion) {

        if (promotion == null) {
            if (requiresPromotion(movedPiece, to)) {
                throw new IllegalArgumentException(
                        "Pawn must promote on its final rank");
            }

            return;
        }

        if (!(movedPiece instanceof Pawn)) {
            throw new IllegalArgumentException("Only pawns can promote");
        }

        if (promotion == PieceType.KING || promotion == PieceType.PAWN) {
            throw new IllegalArgumentException("Invalid promotion piece");
        }

        if (!requiresPromotion(movedPiece, to)) {
            throw new IllegalArgumentException(
                    "Promotion requires the final rank");
        }
    }

    private static void validateSpecialMove(
            MoveType moveType, Piece movedPiece, Piece capturedPiece,
            PieceType promotion) {
        switch (moveType) {
            case NORMAL:
                break;
            case CASTLE:
                if (promotion != null) {
                    throw new IllegalArgumentException("Castling cannot include promotion");
                }
                if (capturedPiece != null) {
                    throw new IllegalArgumentException("Castling cannot capture pieces");
                }
                if (!(movedPiece instanceof King)) {
                    throw new IllegalArgumentException("Only kings can castle");
                }
                break;
            case EN_PASSANT:
                if (!(capturedPiece instanceof Pawn)) {
                    throw new IllegalArgumentException("En passant requires a captured pawn");
                }
                if (!(movedPiece instanceof Pawn)) {
                    throw new IllegalArgumentException("Only pawns can perform en passant");
                }
                if (promotion != null) {
                    throw new IllegalArgumentException("En passant cannot include promotion");
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported move type");
        }
    }

    public Location getFrom() {
        return from;
    }

    public Location getTo() {
        return to;
    }

    public Piece getMovedPiece() {
        return movedPiece;
    }

    public Piece getResultingPiece() {
        if (promotion == null) {
            return movedPiece;
        }

        switch (promotion) {
            case QUEEN:
                return new Queen(movedPiece.getColor());
            case ROOK:
                return new Rook(movedPiece.getColor());
            case BISHOP:
                return new Bishop(movedPiece.getColor());
            case KNIGHT:
                return new Knight(movedPiece.getColor());
            default:
                throw new IllegalArgumentException(
                        "Invalid promotion piece");
        }
    }

    public static boolean requiresPromotion(
            Piece piece, Location to) {

        return piece instanceof Pawn
                && to.getRow() ==
                (piece.getColor() == PieceColor.WHITE ? 0 : 7);
    }

    public MoveType getMoveType() {
        return moveType;
    }

    public Optional<Piece> getCapturedPiece() {
        return Optional.ofNullable(capturedPiece);
    }

    public Optional<PieceType> getPromotion() {
        return Optional.ofNullable(promotion);
    }

    public Optional<RookMovement> getRookMovement() {
        return Optional.ofNullable(rookMovement);
    }

    public Optional<Location> getCapturedLocation() {
        return Optional.ofNullable(capturedLocation);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Move other = (Move) obj;

        return from.equals(other.from)
                && to.equals(other.to)
                && movedPiece.equals(other.movedPiece)
                && Objects.equals(capturedPiece, other.capturedPiece)
                && promotion == other.promotion
                && moveType == other.moveType
                && Objects.equals(rookMovement, other.rookMovement)
                && Objects.equals(capturedLocation, other.capturedLocation);
    }

    public String toAlgebraicNotation() {
        if (moveType == MoveType.CASTLE) {
            return to.getCol() > from.getCol() ? "O-O" : "O-O-O";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(pieceLetter(movedPiece.getType()));
        sb.append(square(from));
        sb.append(getCapturedPiece().isPresent() ? "x" : "-"); // also covers en passant
        sb.append(square(to));
        getPromotion().ifPresent(p -> sb.append("=").append(pieceLetter(p)));
        return sb.toString();
    }

    private String square(Location loc) {
        return "" + (char) ('a' + loc.getCol()) + (8 - loc.getRow());
    }

    private String pieceLetter(PieceType type) {
        switch (type) {
            case KING: return "K";
            case QUEEN: return "Q";
            case ROOK: return "R";
            case BISHOP: return "B";
            case KNIGHT: return "N";
            default: return ""; // pawns have no letter
        }
    }

    @Override
    public String toString() {
        return String.format(
                "Move{from=%s, to=%s, movedPiece=%s, capturedPiece=%s, promotion=%s, "
                        + "moveType=%s, rookMovement=%s, capturedLocation=%s}",
                from, to, movedPiece, capturedPiece, promotion,
                moveType, rookMovement, capturedLocation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, movedPiece, capturedPiece, promotion,
                moveType, rookMovement, capturedLocation);
    }
}
