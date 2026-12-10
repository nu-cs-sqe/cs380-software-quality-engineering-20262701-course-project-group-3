# BVA Analysis for CapturedPiecesGUI

## Task 22: Captured Piece Rendering

**Scope:** Verify existing captured-piece rendering for both players, including ordinary and special captures,
quantity, sprite color, ordering, resizing, history synchronization and terminal retention. Execute automated cases
on the Swing EDT with real board, controller and view components.

**BVA / equivalence partitions:** Missing/zero, one and multiple captured pieces of each supported type;
White/Black captured color; empty, mixed and rebuilt rows; minimum and larger scale; capture/noncapture/rejection;
normal, en passant, promotion capture and captured promoted piece; live/terminal game.

### Method under test: `PlayerPanel.renderCaptured(Map<PieceType, Integer>)`, `onScaleChanged(double)`

| Test case                         | System under test                                                                  | Expected output                                                              | Implemented? |
|-----------------------------------|------------------------------------------------------------------------------------|------------------------------------------------------------------------------|--------------|
| TC01: Captured counts and sprites | Initial empty row; missing/zero counts; one and multiple of each type; both colors | Title retained; correct cached sprite; xN only for N>1; Q/R/B/N/P order      | :white_check_mark:          |
| TC02: Rebuild and resize          | Change counts; resize parent to small and large dimensions                         | No stale or duplicate icons; correct types, quantities and scaled dimensions | :white_check_mark:          |

### Methods under test: `GameStatsView.onMoveMade(...)`, `BoardController.handleSquareClick(Location)`

| Test case                             | System under test                                                         | Expected output                                                                    | Implemented? |
|---------------------------------------|---------------------------------------------------------------------------|------------------------------------------------------------------------------------|--------------|
| TC03: Ordinary captures by both sides | Real moves with repeated captures of one type and mixed types             | Correct opponent sprites and quantities in both panels; history synchronized       | :white_check_mark:          |
| TC04: Special captures                | White/Black en passant; promotion capture; capture of a promoted piece    | Correct captured pawn, original captured type and actual promoted type displayed   | :white_check_mark:          |
| TC05: Noncapture and terminal display | Quiet move, castling, quiet promotion, rejected move and terminal capture | No false icons; prior captures and history retained; final capture remains visible | :white_check_mark:          |

### Manual GUI verification

| Test case                     | System under test                                                | Expected output                                                         | Implemented? |
|-------------------------------|------------------------------------------------------------------|-------------------------------------------------------------------------|--------------|
| TC06: Captured row legibility | Resize actual game after captures on both panels; English/French | Icons, quantities and labels legible; board/history/clocks unobstructed | :white_check_mark:          |
