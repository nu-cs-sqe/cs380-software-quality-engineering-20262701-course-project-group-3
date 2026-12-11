package ui;

import domain.Board;
import domain.Location;
import domain.state.CheckFixtures;
import domain.state.GameState;
import domain.state.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static domain.state.CheckFixtures.square;
import static org.junit.jupiter.api.Assertions.*;
import static ui.CheckControllerTest.play;

class CheckBoardViewTest {
    private static final int CHECK_RGB = new Color(198, 40, 40).getRGB();
    private static final int LAST_MOVE_RGB = new Color(255, 215, 64).getRGB();
    private static final int SELECTED_RGB = new Color(164, 149, 195).getRGB();

    @ParameterizedTest
    @CsvSource({"true, 40", "false, 40", "true, 64", "false, 64"})
    void paintComponent_CheckIndicator_UsesCurrentSquare(boolean whiteChecked, int tile) {
        SwingTestSupport.onEventThread(() -> {
            GameState state = new GameState("White", "Black");
            BoardController controller = new BoardController(new Board(true), state);
            BoardView view = new BoardView(controller);
            view.setSize(8 * tile, 8 * tile + 20);
            assertOutline(paint(view), tile, null);
            play(controller, state, CheckFixtures.checkingMoves(whiteChecked));
            Location king = square(whiteChecked ? "e1" : "e8");
            controller.handleSquareClick(king);
            assertTrue(controller.getSelectedLocation().isEmpty());
            BufferedImage unselected = paint(view);
            assertOutline(unselected, tile, king);
            assertNotEquals(SELECTED_RGB, unselected.getRGB(king.getCol() * tile + 1,
                    10 + king.getRow() * tile + 1));

            Location pawn = square(whiteChecked ? "c2" : "c7");
            controller.handleSquareClick(pawn);
            BufferedImage image = paint(view);
            assertOutline(image, tile, king);
            assertEquals(SELECTED_RGB, image.getRGB(pawn.getCol() * tile + 1,
                    10 + pawn.getRow() * tile + 1));
            Location last = controller.getLastMove().orElseThrow().getTo();
            assertEquals(LAST_MOVE_RGB, image.getRGB(last.getCol() * tile,
                    10 + last.getRow() * tile));
            Location response = square(whiteChecked ? "c3" : "c6");
            assertTrue(controller.getLegalDestinations().contains(response));
            int before = state.getMoveHistory().size();
            controller.handleSquareClick(response);
            assertEquals(before + 1, state.getMoveHistory().size());
            assertOutline(paint(view), tile, null);

            GameState mate = new GameState("White", "Black");
            BoardController mateController = new BoardController(new Board(true), mate);
            BoardView mateView = new BoardView(mateController);
            mateView.setSize(view.getSize());
            play(mateController, mate, "f2f3 e7e5 g2g4 d8h4");
            assertEquals(Status.CHECKMATE, mate.getStatus());
            assertOutline(paint(mateView), tile, null);
            return null;
        });
    }

    private static BufferedImage paint(BoardView view) {
        BufferedImage image = new BufferedImage(view.getWidth(), view.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            view.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static void assertOutline(BufferedImage image, int tile, Location checked) {
        int thickness = Math.max(1, tile / 20);
        int inset = 2 * thickness;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int x = col * tile + tile / 2;
                int y = 10 + row * tile + inset;
                boolean expected = new Location(row, col).equals(checked);
                assertEquals(expected, image.getRGB(x, y) == CHECK_RGB, "square " + row + "," + col);
            }
        }
    }
}
