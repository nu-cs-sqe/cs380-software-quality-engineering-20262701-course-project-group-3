package ui;

import domain.locale.I18n;
import domain.piece.PieceType;

import java.awt.KeyboardFocusManager;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.swing.JOptionPane;

public final class PromotionDialogView implements PromotionChooser {

    private static final List<PieceType> TYPES = List.of(
            PieceType.QUEEN,
            PieceType.ROOK,
            PieceType.BISHOP,
            PieceType.KNIGHT);

    @FunctionalInterface
    interface OptionDialog {

        int show(String title, String prompt, String[] options);
    }

    private final OptionDialog dialog;

    public PromotionDialogView() {
        this((title, prompt, options) -> JOptionPane.showOptionDialog(
                KeyboardFocusManager.getCurrentKeyboardFocusManager()
                        .getActiveWindow(),
                prompt,
                title,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                null));
    }

    PromotionDialogView(OptionDialog dialog) {
        this.dialog = Objects.requireNonNull(dialog);
    }

    @Override
    public Optional<PieceType> choosePromotion() {
        I18n i18n = I18n.get();

        String[] options = {
                i18n.t("promotion.queen"),
                i18n.t("promotion.rook"),
                i18n.t("promotion.bishop"),
                i18n.t("promotion.knight"),
                i18n.t("promotion.cancel")
        };

        int selected = dialog.show(
                i18n.t("promotion.title"),
                i18n.t("promotion.prompt"),
                options);

        if (selected < 0 || selected >= TYPES.size()) {
            return Optional.empty();
        }

        return Optional.of(TYPES.get(selected));
    }
}