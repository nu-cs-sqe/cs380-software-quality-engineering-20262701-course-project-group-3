package domain.piece;

import domain.Board;
import domain.Location;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Pawn extends Piece {
    private static final int WHITE_START_ROW = 6;
    private static final int BLACK_START_ROW = 1;
    private static final int BOARD_SIZE = 8;

    public Pawn(PieceColor color) {
        super(PieceType.PAWN, color);
    }

    /**
     * Returns pawn destinations allowed by forward movement and diagonal capture rules.
     * King safety, en passant, promotion execution, and board mutation are outside this method.
     *
     * @param board current board position
     * @param from source square occupied by this pawn
     * @return pseudo-legal destinations without changing the board
     */
    public List<Location> getPseudoLegalDestinations(Board board, Location from) {
        int forwardDirection = getColor() == PieceColor.WHITE ? -1 : 1;
        int nextRow = from.getRow() + forwardDirection;

        if (nextRow < 0 || nextRow >= BOARD_SIZE) {
            return List.of();
        }

        List<Location> destinations = getForwardDestinations(board, from, forwardDirection);

        if (from.getCol() - 1 >= 0) {
            addCaptureIfAvailable(board, new Location(nextRow, from.getCol() - 1), destinations);
        }

        if (from.getCol() + 1 < BOARD_SIZE) {
            addCaptureIfAvailable(board, new Location(nextRow, from.getCol() + 1), destinations);
        }

        return destinations;
    }

    private List<Location> getForwardDestinations(
            Board board, Location from, int direction) {
        List<Location> destinations = new ArrayList<>();
        Location oneStepForward = new Location(from.getRow() + direction, from.getCol());

        if (board.getPiece(oneStepForward).orElse(null) == null) {
            destinations.add(oneStepForward);

            if (isStartingRow(from.getRow())) {
                Location twoStepsForward =
                        new Location(from.getRow() + 2 * direction, from.getCol());

                if (board.getPiece(twoStepsForward).orElse(null) == null) {
                    destinations.add(twoStepsForward);
                }
            }
        }

        return destinations;
    }

    private void addCaptureIfAvailable(
            Board board, Location square, List<Location> destinations) {
        Optional<Piece> occupant = board.getPiece(square);

        if (occupant.isPresent() && occupant.get().getColor() != getColor()) {
            destinations.add(square);
        }
    }

    private boolean isStartingRow(int row) {
        int startingRow = getColor() == PieceColor.WHITE
                ? WHITE_START_ROW : BLACK_START_ROW;

        return row == startingRow;
    }

    @Override
    public Piece makeCopy() {
        return new Pawn(getColor());
    }
}