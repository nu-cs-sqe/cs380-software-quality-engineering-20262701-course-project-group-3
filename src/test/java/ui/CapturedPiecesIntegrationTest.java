package ui;

import domain.Board;
import domain.GameClock;
import domain.Location;
import domain.piece.King;
import domain.piece.Pawn;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import domain.piece.Rook;
import domain.state.GameState;
import domain.state.Move;
import domain.state.MoveType;
import domain.state.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CapturedPiecesIntegrationTest {
    @ParameterizedTest
    @CsvSource({"NORMAL", "WHITE_EP", "BLACK_EP", "PROMOTION_CAPTURE", "BLACK_PROMOTION_CAPTURE",
        "QUIET_PROMOTION", "CASTLE", "TERMINAL"})
    void onMoveMade_IntegratedCaptures_UpdatesCorrectPanel(String scenario) {
        SwingTestSupport.onEventThread(() -> {
            Board board = new Board(!scenario.equals("PROMOTION_CAPTURE")
                    && !scenario.equals("BLACK_PROMOTION_CAPTURE")
                    && !scenario.equals("QUIET_PROMOTION") && !scenario.equals("TERMINAL"));
            if (scenario.equals("PROMOTION_CAPTURE") || scenario.equals("QUIET_PROMOTION")) {
                board.setPiece(square("h1"), new King(PieceColor.WHITE));
                board.setPiece(square("h8"), new King(PieceColor.BLACK));
                board.setPiece(square("b7"), new Pawn(PieceColor.WHITE));
                board.setPiece(square("c8"), new Rook(PieceColor.BLACK));
                if (scenario.equals("PROMOTION_CAPTURE")) {
                    board.setPiece(square("a8"), new Rook(PieceColor.BLACK));
                }
            } else if (scenario.equals("BLACK_PROMOTION_CAPTURE")) {
                board.setPiece(square("h1"), new King(PieceColor.WHITE));
                board.setPiece(square("h8"), new King(PieceColor.BLACK));
                board.setPiece(square("b2"), new Pawn(PieceColor.BLACK));
                board.setPiece(square("a1"), new Rook(PieceColor.WHITE));
                board.setPiece(square("c1"), new Rook(PieceColor.WHITE));
            } else if (scenario.equals("TERMINAL")) {
                board.setPiece(square("g7"), new King(PieceColor.WHITE));
                board.setPiece(square("a8"), new King(PieceColor.BLACK));
                board.setPiece(square("h8"), new Rook(PieceColor.BLACK));
            }
            GameClock clock = new GameClock(0);
            GameState state = new GameState("White", "Black", clock);
            BoardController controller = new BoardController(board, state, () -> Optional.of(PieceType.QUEEN));
            GameStatsView view = new GameStatsView("White", "Black", clock, controller);
            JPanel content = view.createContentPanel(new JPanel());
            BorderLayout layout = (BorderLayout) content.getLayout();
            PlayerPanelView white = (PlayerPanelView) layout.getLayoutComponent(BorderLayout.SOUTH);
            PlayerPanelView black = (PlayerPanelView) layout.getLayoutComponent(BorderLayout.NORTH);
            assertEquals(PieceColor.BLACK, white.capturedColor);
            assertEquals(PieceColor.WHITE, black.capturedColor);
            controller.addListener(view);
            assertDisplay(state, content, white, black);
            Map<PieceType, Integer> expectedWhite = Map.of();
            Map<PieceType, Integer> expectedBlack = Map.of();
            String moves;
            switch (scenario) {
                case "NORMAL":
                    moves = "e2e4 d7d5 e4d5 d8d5 b1c3 d5g2 f1g2 e7e6 c3b1";
                    expectedWhite = Map.of(PieceType.PAWN, 1, PieceType.QUEEN, 1);
                    expectedBlack = Map.of(PieceType.PAWN, 2);
                    break;
                case "WHITE_EP":
                    moves = "e2e4 a7a6 e4e5 d7d5 e5d6";
                    expectedWhite = Map.of(PieceType.PAWN, 1);
                    break;
                case "BLACK_EP":
                    moves = "a2a3 e7e5 a3a4 e5e4 d2d4 e4d3";
                    expectedBlack = Map.of(PieceType.PAWN, 1);
                    break;
                case "PROMOTION_CAPTURE":
                    moves = "b7a8 c8a8";
                    expectedWhite = Map.of(PieceType.ROOK, 1);
                    expectedBlack = Map.of(PieceType.QUEEN, 1);
                    break;
                case "BLACK_PROMOTION_CAPTURE":
                    moves = "h1h2 b2a1 c1a1";
                    expectedWhite = Map.of(PieceType.QUEEN, 1);
                    expectedBlack = Map.of(PieceType.ROOK, 1);
                    break;
                case "QUIET_PROMOTION":
                    moves = "b7b8";
                    break;
                case "CASTLE":
                    moves = "g1f3 g8f6 g2g3 g7g6 f1g2 f8g7 e1g1 e8g8";
                    break;
                case "TERMINAL":
                    moves = "g7h8";
                    expectedWhite = Map.of(PieceType.ROOK, 1);
                    break;
                default:
                    throw new AssertionError(scenario);
            }
            for (String move : moves.split(" ")) {
                int before = state.getMoveHistory().size();
                Location from = square(move.substring(0, 2));
                Location to = square(move.substring(2));
                controller.handleSquareClick(from);
                assertTrue(controller.getLegalDestinations().contains(to), move);
                controller.handleSquareClick(to);
                assertEquals(before + 1, state.getMoveHistory().size(), move);
                assertDisplay(state, content, white, black);
            }
            if (scenario.endsWith("_EP")) {
                assertEquals(MoveType.EN_PASSANT, controller.getLastMove().orElseThrow().getMoveType());
            } else if (scenario.equals("CASTLE")) {
                assertEquals(MoveType.CASTLE, controller.getLastMove().orElseThrow().getMoveType());
            } else if (scenario.equals("QUIET_PROMOTION")) {
                assertEquals(Optional.of(PieceType.QUEEN), controller.getLastMove().orElseThrow().getPromotion());
            }
            PlayerPanelTest.assertCaptured(white, expectedWhite, 18);
            PlayerPanelTest.assertCaptured(black, expectedBlack, 18);
            assertEquals(scenario.equals("TERMINAL") ? Status.INSUFFICIENT_MATERIAL : Status.IN_PROGRESS,
                    state.getStatus());
            int historySize = state.getMoveHistory().size();
            controller.handleSquareClick(square("e4"));
            controller.handleSquareClick(square("e4"));
            assertEquals(historySize, state.getMoveHistory().size());
            assertFalse(controller.checkTimeout());
            assertEquals(scenario.equals("TERMINAL") ? Status.INSUFFICIENT_MATERIAL : Status.IN_PROGRESS,
                    state.getStatus());
            assertDisplay(state, content, white, black);
            PlayerPanelTest.assertCaptured(white, expectedWhite, 18);
            PlayerPanelTest.assertCaptured(black, expectedBlack, 18);
            return null;
        });
    }

    private static Location square(String algebraic) {
        return new Location('8' - algebraic.charAt(1), algebraic.charAt(0) - 'a');
    }

    private static void assertDisplay(GameState state, JPanel content, PlayerPanelView white, PlayerPanelView black) {
        PlayerPanelTest.assertCaptured(white, state.getPiecesCapturedByWhitePlayer(), 18);
        PlayerPanelTest.assertCaptured(black, state.getPiecesCapturedByBlackPlayer(), 18);
        List<String> expected = new ArrayList<>();
        List<Move> moves = state.getMoveHistory();
        for (int i = 0; i < moves.size(); i++) {
            if (i % 2 == 0) {
                expected.add((i / 2 + 1) + ".");
            }
            expected.add(moves.get(i).toAlgebraicNotation());
        }
        JScrollPane scroll = findScroll(content);
        assertNotNull(scroll);
        List<String> actual = new ArrayList<>();
        collectLabels((Container) scroll.getViewport().getView(), actual);
        assertEquals(expected, actual);
    }

    private static JScrollPane findScroll(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JScrollPane) {
                return (JScrollPane) child;
            }
            if (child instanceof Container) {
                JScrollPane scroll = findScroll((Container) child);
                if (scroll != null) {
                    return scroll;
                }
            }
        }
        return null;
    }

    private static void collectLabels(Container root, List<String> labels) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel) {
                labels.add(((JLabel) child).getText());
            } else if (child instanceof Container) {
                collectLabels((Container) child, labels);
            }
        }
    }
}
