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
}