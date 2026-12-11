# BVA Analysis for PlayerPanel

**Scope:** Player label layout, captured-piece styling, and rescaling notifications.

### Method under test: `PlayerPanel(Color, PieceColor)`, `init(JLabel, JLabel)`

| Test case                        | System under test                           | Expected output                                                            | Implemented?       |
| -------------------------------- | ------------------------------------------- | -------------------------------------------------------------------------- | ------------------ |
| TC01-initialStyle: Player labels | Construct and initialize both player labels | Transparent capture row; bold Arial size 10, correct color, left alignment | :white_check_mark: |

### Method under test: `renderCaptured(Map)`, `onScaleChanged(double)`

| Test case                                   | System under test                             | Expected output                                                                            | Implemented?       |
| ------------------------------------------- | --------------------------------------------- | ------------------------------------------------------------------------------------------ | ------------------ |
| TC01-captureStyle: Multiple captured pieces | Render two pawns                              | Count uses title font, text to right of icon, two-pixel gap; row revalidated and repainted | :white_check_mark: |
| TC02-rescaleCallback: No callback           | Set optional callback to null; notify rescale | Existing captured row remains unchanged                                                    | :white_check_mark: |

Regression suite: `PlayerPanelQualityTest`; existing `PlayerPanelTest` and `CapturedPiecesIntegrationTest` cover counts, color, ordering, rescaling and gameplay integration.
