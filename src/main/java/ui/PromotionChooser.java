package ui;

import domain.piece.PieceType;
import java.util.Optional;

@FunctionalInterface
public interface PromotionChooser {

    Optional<PieceType> choosePromotion();
}