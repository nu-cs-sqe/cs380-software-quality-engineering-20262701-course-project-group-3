# BVA Analysis for PromotionChooser

This functional interface declares a callback; its contract is exercised through controller tests with EasyMock.

### Method under test: `choosePromotion()`

| Test case                 | System under test                                   | Expected output                                                           | Implemented?                                                                                                  |
| ------------------------- | --------------------------------------------------- | ------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------- |
| TC01: Accepted choice     | Legal promotion destination; chooser returns Knight | Chooser invoked once; knight placed and move recorded                     | :white_check_mark: — `BoardControllerTest.handleSquareClick_PromotionSelected_AppliesSelectedPiece`           |
| TC02: Cancelled choice    | Legal promotion destination; chooser returns empty  | Chooser invoked once; no move recorded; selected source remains available | :white_check_mark: — `BoardControllerTest.handleSquareClick_PromotionCanceled_PreservesState`                 |
| TC03: Invalid choice      | Chooser returns an invalid promotion type           | No move recorded                                                          | :white_check_mark: — `BoardControllerTest.handleSquareClick_InvalidPromotionSelection_PreservesState`         |
| TC04: Illegal destination | Destination is not legal for promotion              | Chooser is not invoked                                                    | :white_check_mark: — `BoardControllerTest.handleSquareClick_IllegalPromotionDestination_DoesNotInvokeChooser` |
