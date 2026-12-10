package ui;

import domain.locale.I18n;
import domain.piece.PieceType;

import java.util.Locale;
import java.util.Optional;

import javax.swing.JOptionPane;

import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromotionDialogViewTest {

    private void withLocale(Locale locale, Runnable action) {
        SwingTestSupport.onEventThread(() -> {
            Locale previous = I18n.get().getLocale();

            try {
                I18n.get().setLocale(locale);
                action.run();
            } finally {
                I18n.get().setLocale(previous);
            }

            return null;
        });
    }

    @Test
    void choosePromotion_OpensDialog_OffersFourPieceChoices() {
        withLocale(Locale.ENGLISH, () -> {
            PromotionDialogView.OptionDialog dialog =
                    EasyMock.mock(PromotionDialogView.OptionDialog.class);

            String[] expectedOptions = {
                    "Queen", "Rook", "Bishop", "Knight", "Cancel"
            };

            EasyMock.expect(dialog.show(
                            EasyMock.anyString(),
                            EasyMock.anyString(),
                            EasyMock.aryEq(expectedOptions)))
                    .andReturn(JOptionPane.CLOSED_OPTION)
                    .once();

            EasyMock.replay(dialog);

            PromotionDialogView view =
                    new PromotionDialogView(dialog);

            assertTrue(view.choosePromotion().isEmpty());

            EasyMock.verify(dialog);
        });
    }

    @Test
    void choosePromotion_EnglishLocale_DisplaysEnglishStrings() {
        withLocale(Locale.ENGLISH, () -> {
            String[] options = {
                    "Queen", "Rook", "Bishop", "Knight", "Cancel"
            };

            assertDialogChoice(
                    "Pawn promotion",
                    "Choose a promotion piece:",
                    options,
                    0,
                    Optional.of(PieceType.QUEEN));
        });
    }

    @Test
    void choosePromotion_FrenchLocale_DisplaysFrenchStrings() {
        withLocale(Locale.FRENCH, () -> {
            String[] options = {
                    "Dame", "Tour", "Fou", "Cavalier", "Annuler"
            };

            assertDialogChoice(
                    "Promotion du pion",
                    "Choisissez une pièce de promotion :",
                    options,
                    3,
                    Optional.of(PieceType.KNIGHT));
        });
    }

    @Test
    void choosePromotion_ValidOption_ReturnsCorrespondingPiece() {
        withLocale(Locale.ENGLISH, () ->
                assertAllPromotionChoices(
                        "Pawn promotion",
                        "Choose a promotion piece:",
                        new String[]{
                                "Queen", "Rook", "Bishop", "Knight", "Cancel"
                        }));

        withLocale(Locale.FRENCH, () ->
                assertAllPromotionChoices(
                        "Promotion du pion",
                        "Choisissez une pièce de promotion :",
                        new String[]{
                                "Dame", "Tour", "Fou", "Cavalier", "Annuler"
                        }));
    }

    private void assertAllPromotionChoices(
            String title, String prompt, String[] options) {

        assertDialogChoice(
                title, prompt, options, 0,
                Optional.of(PieceType.QUEEN));

        assertDialogChoice(
                title, prompt, options, 1,
                Optional.of(PieceType.ROOK));

        assertDialogChoice(
                title, prompt, options, 2,
                Optional.of(PieceType.BISHOP));

        assertDialogChoice(
                title, prompt, options, 3,
                Optional.of(PieceType.KNIGHT));
    }

    private void assertDialogChoice(
            String title,
            String prompt,
            String[] options,
            int selectedIndex,
            Optional<PieceType> expected) {

        PromotionDialogView.OptionDialog dialog =
                EasyMock.mock(PromotionDialogView.OptionDialog.class);

        EasyMock.expect(dialog.show(
                        EasyMock.eq(title),
                        EasyMock.eq(prompt),
                        EasyMock.aryEq(options)))
                .andReturn(selectedIndex)
                .once();

        EasyMock.replay(dialog);

        PromotionDialogView view =
                new PromotionDialogView(dialog);

        assertEquals(expected, view.choosePromotion());

        EasyMock.verify(dialog);
    }
}