package ui;

import domain.Location;
import domain.piece.Piece;
import domain.piece.PieceType;
import domain.state.Move;
import domain.state.Status;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.BasicStroke;
import java.awt.Stroke;
import java.util.List;
import java.util.Map;

public final class BoardView extends JPanel implements GameStateListener {
    private static final int BOARD_SIZE = 8;
    private static final int PREFERRED_TILE_SIZE = 50; // initial window size
    private static final Color LIGHT_SQUARE_COLOR = new Color(240, 217, 181);
    private static final Color DARK_SQUARE_COLOR = new Color(181, 136, 99);
    private static final Color SELECTED_SQUARE_COLOR = new Color(164, 149, 195); // NU Purple 40
    private static final Color LEGAL_MOVE_DOT_COLOR = new Color(0, 0, 0, 70); // translucent dark
    private static final double LEGAL_MOVE_DOT_RATIO = 0.3; // dot diameter as a fraction of a tile
    private static final double CAPTURE_RING_RATIO = 0.9; // outer diameter as a fraction of a tile
    private static final float CAPTURE_RING_STROKE_RATIO
            = 0.08f; // stroke width as a fraction of a tile
    private static final double LAST_MOVE_BORDER_RATIO = 0.0625;
    private static final Color CHECK_COLOR = new Color(198, 40, 40);

    private static final Color LAST_MOVE_COLOR =
            new Color(255, 215, 64);

    private final BoardController boardController;

    public BoardView(BoardController boardController) {
        int preferredSide = BOARD_SIZE * PREFERRED_TILE_SIZE;
        setPreferredSize(new Dimension(preferredSide, preferredSide));
        this.boardController = boardController;
        addMouseListener(new BoardMouseListener());
        boardController.addListener(this);
    }

    @Override
    public void onGameStatusChanged(Status status) {
        repaint();
    }

    @Override
    public void onMoveMade(List<Move> moveHistory,
                           Map<PieceType, Integer> piecesCapturedByWhitePlayer,
                           Map<PieceType, Integer> piecesCapturedByBlackPlayer) {
        repaint();
    }

    private int tileSize() {
        return Math.min(getWidth(), getHeight()) / BOARD_SIZE;
    }

    // Left edge of the board
    private int originX(int tile) {
        return 0;
    }

    // Top edge of the board.
    private int originY(int tile) {
        return (getHeight() - tile * BOARD_SIZE) / 2;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int tile = tileSize();
        if (tile <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int ox = originX(tile);
        int oy = originY(tile);

        drawBoard(g2, tile, ox, oy);
        drawSelectedSquare(g2, tile, ox, oy);
        drawLastMove(g2, tile, ox, oy);
        drawPieces(g2, tile, ox, oy);
        drawCheckedKing(g2, tile, ox, oy);
        drawLegalDestinations(g2, tile, ox, oy);

        g2.dispose();

    }

    private void drawBoard(Graphics2D g, int tile, int ox, int oy) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                g.setColor((row + col) % 2 == 0 ? LIGHT_SQUARE_COLOR : DARK_SQUARE_COLOR);
                g.fillRect(ox + col * tile, oy + row * tile, tile, tile);
            }
        }
    }

    private void drawSelectedSquare(
            Graphics2D g, int tile, int ox, int oy) {

        boardController.getSelectedLocation().ifPresent(location -> {
            g.setColor(SELECTED_SQUARE_COLOR);

            g.fillRect(
                    ox + location.getCol() * tile,
                    oy + location.getRow() * tile,
                    tile, tile);
        });
    }

    private void drawLastMove(
            Graphics2D g, int tile, int ox, int oy) {

        boardController.getLastMove().ifPresent(move -> {
            g.setColor(LAST_MOVE_COLOR);

            drawLastMoveSquare(g, move.getFrom(), tile, ox, oy);
            drawLastMoveSquare(g, move.getTo(), tile, ox, oy);
        });
    }

    private void drawLastMoveSquare(
            Graphics2D g, Location location,
            int tile, int ox, int oy) {

        int x = ox + location.getCol() * tile;
        int y = oy + location.getRow() * tile;

        int thickness = Math.max(1, (int) (tile * LAST_MOVE_BORDER_RATIO));

        g.fillRect(x, y, tile, thickness);
        g.fillRect(x, y + tile - thickness, tile, thickness);
        g.fillRect(x, y, thickness, tile);
        g.fillRect(x + tile - thickness, y, thickness, tile);
    }

    private void drawCheckedKing(Graphics2D g, int tile, int ox, int oy) {
        if (tile < 8) {
            return;
        }
        boardController.getCheckedKingLocation().ifPresent(location -> {
            int thickness = Math.max(1, tile / 20);
            int inset = 2 * thickness;
            int x = ox + location.getCol() * tile + inset;
            int y = oy + location.getRow() * tile + inset;
            int side = tile - 2 * inset;
            g.setColor(CHECK_COLOR);
            g.fillRect(x, y, side, thickness);
            g.fillRect(x, y + side - thickness, side, thickness);
            g.fillRect(x, y, thickness, side);
            g.fillRect(x + side - thickness, y, thickness, side);
        });
    }

    private void drawPieces(Graphics2D g, int tile, int ox, int oy) {

        Piece[][] boardSnapshot = boardController.getBoardSnapshot();

        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                Piece piece = boardSnapshot[r][c];
                if (piece != null) {
                    Image pieceImage = SpriteCache.get(piece.getColor(), piece.getType());
                    g.drawImage(pieceImage, ox + c * tile, oy + r * tile, tile, tile, this);
                }
            }
        }
    }

    private void drawLegalDestinations(Graphics2D g, int tile, int ox, int oy) {
        // filled dot (quiet moves)
        int dotDiameter = (int) (tile * LEGAL_MOVE_DOT_RATIO);
        int dotInset = (tile - dotDiameter) / 2;

        // ring (captures)
        float strokeWidth = Math.max(2f, tile * CAPTURE_RING_STROKE_RATIO);
        // a stroke is centered on the path, so subtract it to keep the outer edge inside the tile
        int ringDiameter = (int) (tile * CAPTURE_RING_RATIO - strokeWidth);
        int ringInset = (tile - ringDiameter) / 2;

        Stroke originalStroke = g.getStroke();
        g.setColor(LEGAL_MOVE_DOT_COLOR);

        for (Location dest : boardController.getLegalDestinations()) {
            int row = dest.getRow();
            int col = dest.getCol();
            boolean isCapture = boardController.isCaptureDestination(dest);

            if (isCapture) {
                g.setStroke(new BasicStroke(strokeWidth));
                g.drawOval(ox + col * tile + ringInset, oy + row * tile + ringInset,
                        ringDiameter, ringDiameter);
            } else {
                g.setStroke(originalStroke);
                g.fillOval(ox + col * tile + dotInset, oy + row * tile + dotInset,
                        dotDiameter, dotDiameter);
            }
        }

        g.setStroke(originalStroke);
    }

    private class BoardMouseListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {

            int tile = tileSize();
            if (tile <= 0) {
                return;
            }

            int x = e.getX() - originX(tile);
            int y = e.getY() - originY(tile);

            // ignore clicks in the margin outside the board
            if (x < 0 || y < 0 || x >= tile * BOARD_SIZE || y >= tile * BOARD_SIZE) {
                return;
            }

            int col = x / tile;
            int row = y / tile;

            boardController.handleSquareClick(new Location(row, col));

            repaint();
        }
    }
}
