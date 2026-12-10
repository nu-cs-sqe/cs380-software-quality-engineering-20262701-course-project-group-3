package domain.state;

import domain.Board;
import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Pawn;
import domain.piece.King;
import domain.piece.Rook;
import domain.GameClock;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import java.util.Objects;
import java.util.EnumSet;

public class GameState {
    private final String whitePlayerName;
    private final String blackPlayerName;
    private PieceColor activeColor = PieceColor.WHITE;

    private PieceColor resignedColor;
    private PieceColor resignationWinner;
    private Status status = Status.IN_PROGRESS;
    private PieceColor timeoutWinner;
    private int halfmoveClock = 0;
    private int fullmoveNumber = 1;
    private Location enPassantTarget;
    private final EnumSet<PieceColor> kingsideCastlingRights = EnumSet.allOf(PieceColor.class);
    private final EnumSet<PieceColor> queensideCastlingRights = EnumSet.allOf(PieceColor.class);

    private final GameClock clock;

    private final List<Move> moveHistory = new ArrayList<>();

    private final Map<PieceType, Integer> piecesCapturedByWhitePlayer = new HashMap<>();
    private final Map<PieceType, Integer> piecesCapturedByBlackPlayer = new HashMap<>();

    public GameState(String whitePlayerName, String blackPlayerName) {
        this(whitePlayerName, blackPlayerName, new GameClock(0));
    }

    public GameState(String whitePlayerName, String blackPlayerName,
                     GameClock clock) {
        this.whitePlayerName = whitePlayerName;
        this.blackPlayerName = blackPlayerName;
        this.clock = Objects.requireNonNull(
                clock, "Game clock cannot be null.");

        for (PieceType type : PieceType.values()) {
            piecesCapturedByWhitePlayer.put(type, 0);
            piecesCapturedByBlackPlayer.put(type, 0);
        }
    }

    public String getActivePlayerName() {
        return activeColor == PieceColor.WHITE ? whitePlayerName : blackPlayerName;
    }

    public List<Move> getMoveHistory() {
        return List.copyOf(moveHistory);
    }

    public Map<PieceType, Integer> getPiecesCapturedByWhitePlayer() {
        return Map.copyOf(piecesCapturedByWhitePlayer);
    }

    public Map<PieceType, Integer> getPiecesCapturedByBlackPlayer() {
        return Map.copyOf(piecesCapturedByBlackPlayer);
    }

    public Status getStatus() {
        return status;
    }

    public boolean isGameOver() {
        return status != Status.IN_PROGRESS;
    }

    /** Returns the checked active king only while gameplay is in progress. */
    public Optional<Location> getCheckedKingLocation(Board board) {
        if (isGameOver() || !board.isKingAttacked(activeColor)) {
            return Optional.empty();
        }
        return board.findKing(activeColor);
    }

    public Optional<PieceColor> getWinner() {
        if (status == Status.CHECKMATE) {
            return Optional.of(opposingColor());
        }
        if (status == Status.TIMEOUT) {
            return Optional.ofNullable(timeoutWinner);
        }
        if (status == Status.RESIGNATION) {
            return Optional.ofNullable(resignationWinner);
        }
        return Optional.empty();
    }

    private PieceColor oppositeColor(PieceColor color) {
        return color == PieceColor.WHITE
                ? PieceColor.BLACK : PieceColor.WHITE;
    }

    public MoveResult resign(Board board, PieceColor resigningColor) {
        Objects.requireNonNull(board, "Board cannot be null.");
        Objects.requireNonNull(resigningColor, "Resigning color cannot be null.");

        if (isGameOver()) {
            return new MoveResult(MoveResult.Status.ALREADY_OVER, null);
        }

        // A timeout takes precedence over a resignation.
        if (checkTimeout(board)) {
            clock.pause();
            return new MoveResult(MoveResult.Status.TIMED_OUT, null);
        }

        resignedColor = resigningColor;

        PieceColor winnerColor = oppositeColor(resigningColor);
        resignationWinner = board.hasInsufficientMatingMaterial(winnerColor)
                ? null
                : winnerColor;

        status = Status.RESIGNATION;
        clock.freezeAtCheckpoint();

        return new MoveResult(MoveResult.Status.RESIGNED, null);
    }

    /** Returns true only when this call terminates the game by timeout. */
    public boolean checkTimeout(Board board) {
        if (isGameOver() || !clock.checkpoint()) {
            return false;
        }
        PieceColor opponent = opposingColor();
        timeoutWinner = board.hasInsufficientMatingMaterial(opponent) ? null : opponent;
        status = Status.TIMEOUT;
        return true;
    }

    private PieceColor opposingColor() {
        return activeColor == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
    }

    public boolean canClaimFiftyMoveDraw() {
        return !isGameOver() && halfmoveClock >= 100;
    }

    /** Claims a draw only after a non-expired checkpoint and 100 completed halfmoves. */
    public boolean claimFiftyMoveDraw(Board board) {
        if (checkTimeout(board) || !canClaimFiftyMoveDraw()) {
            return false;
        }
        clock.freezeAtCheckpoint();
        status = Status.FIFTY_MOVE_DRAW;
        return true;
    }

    /** Completes a mutually accepted draw unless the game has already ended or expired. */
    public boolean agreeDraw(Board board) {
        Objects.requireNonNull(board, "Board cannot be null.");
        if (isGameOver() || checkTimeout(board)) {
            return false;
        }
        status = Status.DRAW_AGREEMENT;
        clock.freezeAtCheckpoint();
        return true;
    }

    public int getHalfmoveClock() {
        return halfmoveClock;
    }

    public int getFullmoveNumber() {
        return fullmoveNumber;
    }

    public Optional<Location> getEnPassantTarget() {
        return Optional.ofNullable(enPassantTarget);
    }

    boolean hasCastlingRight(PieceColor color, boolean kingside) {
        return (kingside ? kingsideCastlingRights : queensideCastlingRights).contains(color);
    }

    void setStatus(Status status) {
        this.status = status;
        if (isGameOver()) {
            clock.pause();
        }
    }

    public PieceColor getActiveColor() {
        return activeColor;
    }

    public int getCapturedPieceCount(PieceColor color, PieceType type) {
        switch (color) {
            case WHITE:
                return piecesCapturedByWhitePlayer.get(type);
            case BLACK:
                return piecesCapturedByBlackPlayer.get(type);
            default:
                throw new IllegalArgumentException("Invalid piece color");
        }
    }

    public boolean leavesKingAttacked(Board board, PieceColor mover, Move move) {
        Board simulatedBoard = board.copy();

        if (move.getMoveType() == MoveType.CASTLE) {
            simulatedBoard.applyMove(move);
            return simulatedBoard.isKingAttacked(mover);
        }

        // Remove the piece from its original position
        simulatedBoard.setPiece(move.getFrom(), null);

        // Handle en passant captures
        if (move.getMoveType() == MoveType.EN_PASSANT) {
            Location capturedLocation = move.getCapturedLocation()
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "En passant requires a captured location"));

            simulatedBoard.setPiece(capturedLocation, null);
        }

        // Place the moved piece at its destination
        simulatedBoard.setPiece(move.getTo(), move.getResultingPiece());

        // Check whether the mover's king is attacked
        return simulatedBoard.isKingAttacked(mover);
    }

    private boolean isLegalCandidate(Board board, PieceColor mover, Move move) {
        if (move.getMoveType() == MoveType.CASTLE) {
            if (board.isKingAttacked(mover)) {
                return false;
            }
            Location transit = new Location(move.getFrom().getRow(),
                    (move.getFrom().getCol() + move.getTo().getCol()) / 2);
            Move transitMove = new Move(move.getFrom(), transit, move.getMovedPiece(),
                    null, null, MoveType.NORMAL);
            if (leavesKingAttacked(board, mover, transitMove)) {
                return false;
            }
        }
        return !leavesKingAttacked(board, mover, move);
    }

    public List<Move> filterLegal(
            Board board, PieceColor mover, List<Move> candidates) {

        List<Move> legalMoves = new ArrayList<>();

        for (Move move : candidates) {
            if (isLegalCandidate(board, mover, move)) {
                legalMoves.add(move);
            }
        }

        return legalMoves;
    }

    Move createMove(Board board, Location from, Location to) {
        return createMove(board, from, to, null);
    }

    Move createMove(
            Board board, Location from, Location to,
            PieceType promotion) {

        if (from == null || to == null) {
            throw new IllegalArgumentException(
                    "Invalid from and/or to Locations");
        }

        Piece movedPiece = board.getPiece(from)
                .orElseThrow(() ->
                        new IllegalArgumentException("No piece at " + from));

        if (isCastlingGeometry(movedPiece, from, to)) {
            return new Move(from, to, movedPiece, null, promotion, MoveType.CASTLE,
                    castlingRookMovement(to));
        }

        if (isEnPassantCapture(board, movedPiece, from, to)) {
            Location capturedLocation = new Location(from.getRow(), to.getCol());
            Piece capturedPawn = board.getPiece(capturedLocation).orElseThrow();
            return new Move(from, to, movedPiece, capturedPawn, promotion,
                    MoveType.EN_PASSANT, null, capturedLocation);
        }

        Piece capturedPiece = board.getPiece(to).orElse(null);

        return new Move(
                from, to, movedPiece, capturedPiece,
                promotion, MoveType.NORMAL);
    }

    private boolean isCastlingGeometry(Piece piece, Location from, Location to) {
        return isCastlingKingAtHome(piece, from)
                && to.getRow() == from.getRow()
                && (to.getCol() == 6 || to.getCol() == 2);
    }

    private boolean isCastlingKingAtHome(Piece piece, Location from) {
        return piece instanceof King && from.getRow() == castlingHomeRow(piece.getColor())
                && from.getCol() == 4;
    }

    private RookMovement castlingRookMovement(Location kingDestination) {
        int row = kingDestination.getRow();
        boolean kingside = kingDestination.getCol() == 6;
        return new RookMovement(new Location(row, kingside ? 7 : 0),
                new Location(row, kingside ? 5 : 3));
    }

    private boolean isEnPassantCapture(
            Board board, Piece piece, Location from, Location to) {
        if (!(piece instanceof Pawn) || !to.equals(enPassantTarget)
                || board.getPiece(to).isPresent()) {
            return false;
        }

        int direction = piece.getColor() == PieceColor.WHITE ? -1 : 1;
        if (to.getRow() - from.getRow() != direction
                || Math.abs(to.getCol() - from.getCol()) != 1) {
            return false;
        }

        Location capturedLocation = new Location(from.getRow(), to.getCol());
        Piece capturedPiece = board.getPiece(capturedLocation).orElse(null);
        return capturedPiece instanceof Pawn && capturedPiece.getColor() != piece.getColor();
    }

    List<Location> getPseudoLegalDestinations(
            Board board, Piece piece, Location from) {
        List<Location> destinations = new ArrayList<>(
                piece.getPseudoLegalDestinations(board, from));
        if (enPassantTarget != null && isEnPassantCapture(board, piece, from, enPassantTarget)) {
            destinations.add(enPassantTarget);
        }
        if (isCastlingKingAtHome(piece, from)) {
            addCastlingDestination(board, piece, from, true, destinations);
            addCastlingDestination(board, piece, from, false, destinations);
        }
        return destinations;
    }

    private void addCastlingDestination(Board board, Piece king, Location from,
                                        boolean kingside, List<Location> destinations) {
        if (!hasCastlingRight(king.getColor(), kingside)) {
            return;
        }

        Location to = new Location(from.getRow(), kingside ? 6 : 2);
        RookMovement rookMovement = castlingRookMovement(to);
        Piece rook = board.getPiece(rookMovement.getFrom()).orElse(null);
        if (!(rook instanceof Rook) || rook.getColor() != king.getColor()) {
            return;
        }

        int firstCol = kingside ? 5 : 1;
        int lastCol = kingside ? 6 : 3;
        for (int col = firstCol; col <= lastCol; col++) {
            if (board.getPiece(new Location(from.getRow(), col)).isPresent()) {
                return;
            }
        }
        destinations.add(to);
    }

    List<Move> createCandidates(
            Board board, Location from, Location to) {

        Piece piece = board.getPiece(from).orElseThrow();

        if (!Move.requiresPromotion(piece, to)) {
            return List.of(createMove(board, from, to));
        }

        return List.of(
                createMove(board, from, to, PieceType.QUEEN),
                createMove(board, from, to, PieceType.ROOK),
                createMove(board, from, to, PieceType.BISHOP),
                createMove(board, from, to, PieceType.KNIGHT));
    }

    public boolean hasLegalMove(Board board, PieceColor color) {
        Piece[][] pieces = board.getSnapshot();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Location from = new Location(row, col);
                Piece piece = pieces[row][col];

                if (piece == null || piece.getColor() != color) {
                    continue;
                }

                List<Location> destinations =
                        getPseudoLegalDestinations(board, piece, from);

                for (Location to : destinations) {
                    for (Move candidate :
                            createCandidates(board, from, to)) {

                        if (isLegalCandidate(board, color, candidate)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public void evaluatePosition(Board board) {
        if (isGameOver()) {
            return;
        }
        updatePositionStatus(board);
        if (isGameOver()) {
            clock.pause();
        }
    }

    private void updatePositionStatus(Board board) {
        // Check whether the active player's king is attacked
        boolean inCheck = board.isKingAttacked(activeColor);

        // Check whether the active player has any legal moves
        boolean hasLegalMoves = hasLegalMove(board, activeColor);

        if (inCheck && !hasLegalMoves) {
            status = Status.CHECKMATE;
        } else if (!inCheck && !hasLegalMoves) {
            status = Status.STALEMATE;
        } else if (board.hasInsufficientMatingMaterial(PieceColor.WHITE)
                && board.hasInsufficientMatingMaterial(PieceColor.BLACK)) {
            status = Status.INSUFFICIENT_MATERIAL;
        } else if (halfmoveClock >= 150) {
            status = Status.SEVENTY_FIVE_MOVE_DRAW;
        } else {
            status = Status.IN_PROGRESS;
        }
    }

    public MoveResult makeMove(Board board, Location from, Location to) {
        return makeMove(board, from, to, null);
    }

    public MoveResult makeMove(
            Board board, Location from, Location to,
            PieceType promotion) {
        if (isGameOver() || checkTimeout(board)) {
            return new MoveResult(MoveResult.Status.GAME_OVER, null);
        }

        Optional<Piece> movedPiece = board.getPiece(from);
        if (movedPiece.isEmpty()) {
            return new MoveResult(MoveResult.Status.NO_PIECE, null);
        }

        if (movedPiece.get().getColor() != activeColor) {
            return new MoveResult(MoveResult.Status.NOT_YOUR_PIECE, null);
        }

        List<Location> legalDestinations =
                getPseudoLegalDestinations(board, movedPiece.get(), from);

        if (!legalDestinations.contains(to)) {
            return new MoveResult(MoveResult.Status.ILLEGAL_MOVE, null);
        }

        boolean requiresPromotion =
                Move.requiresPromotion(movedPiece.get(), to);

        if (requiresPromotion == (promotion == null)
                || promotion == PieceType.KING
                || promotion == PieceType.PAWN) {
            return new MoveResult(MoveResult.Status.ILLEGAL_MOVE, null);
        }

        Move move = createMove(board, from, to, promotion);

        List<Move> candidates = List.of(move);
        if (!filterLegal(board, activeColor, candidates).contains(move)) {
            return new MoveResult(MoveResult.Status.ILLEGAL_MOVE, null);
        }

        if (checkTimeout(board)) {
            return new MoveResult(MoveResult.Status.GAME_OVER, null);
        }

        board.applyMove(move);

        moveHistory.add(move);

        if (move.getCapturedPiece().isPresent()) {
            PieceType capturedPieceType = move.getCapturedPiece().get().getType();

            Map<PieceType, Integer> targetMap = (activeColor == PieceColor.WHITE)
                    ? piecesCapturedByWhitePlayer
                    : piecesCapturedByBlackPlayer;

            // Increment captured count for captured piece type
            targetMap.merge(capturedPieceType, 1, Integer::sum);
        }

        updateCastlingRights(move);
        updateCountersAndEnPassant(move);

        activeColor = activeColor == PieceColor.WHITE
                ? PieceColor.BLACK
                : PieceColor.WHITE;

        updatePositionStatus(board);

        clock.finishMove(isGameOver());

        return new MoveResult(MoveResult.Status.SUCCESS, move);
    }

    private void updateCastlingRights(Move move) {
        Piece piece = move.getMovedPiece();
        if (piece instanceof King) {
            kingsideCastlingRights.remove(piece.getColor());
            queensideCastlingRights.remove(piece.getColor());
        }
        revokeRookCastlingRight(piece, move.getFrom());
        move.getCapturedPiece().ifPresent(
                captured -> revokeRookCastlingRight(captured, move.getTo()));
    }

    private void revokeRookCastlingRight(Piece piece, Location location) {
        if (!(piece instanceof Rook) || location.getRow() != castlingHomeRow(piece.getColor())) {
            return;
        }

        if (location.getCol() == 7) {
            kingsideCastlingRights.remove(piece.getColor());
        } else if (location.getCol() == 0) {
            queensideCastlingRights.remove(piece.getColor());
        }
    }

    private int castlingHomeRow(PieceColor color) {
        return color == PieceColor.WHITE ? 7 : 0;
    }

    void updateCountersAndEnPassant(Move move) {
        boolean pawnMove = move.getMovedPiece() instanceof Pawn;
        boolean capture = move.getCapturedPiece().isPresent();

        int fromRow = move.getFrom().getRow();
        int toRow = move.getTo().getRow();

        if (pawnMove && Math.abs(toRow - fromRow) == 2) {
            enPassantTarget = new Location(
                    (fromRow + toRow) / 2,
                    move.getFrom().getCol());
        } else {
            enPassantTarget = null;
        }

        if (pawnMove || capture) {
            halfmoveClock = 0;
        } else {
            halfmoveClock++;
        }

        if (activeColor == PieceColor.BLACK) {
            fullmoveNumber++;
        }
    }

    public List<Location> getLegalDestinations(
            Board board, Location from) {

        ArrayList<Location> legalDestinations = new ArrayList<>();

        if (isGameOver() || board.getPiece(from).isEmpty()) {
            return legalDestinations;
        }

        Piece piece = board.getPiece(from).get();

        if (piece.getColor() != activeColor) {
            return legalDestinations;
        }

        List<Location> pseudoLegalDestinations =
                getPseudoLegalDestinations(board, piece, from);

        List<Move> candidates = new ArrayList<>();

        for (Location to : pseudoLegalDestinations) {
            candidates.addAll(createCandidates(board, from, to));
        }

        List<Move> filteredMoves =
                filterLegal(board, activeColor, candidates);

        for (Move move : filteredMoves) {
            if (!legalDestinations.contains(move.getTo())) {
                legalDestinations.add(move.getTo());
            }
        }

        return legalDestinations;
    }

    public Optional<PieceColor> getResignedColor() {
        return Optional.ofNullable(resignedColor);
    }
}
