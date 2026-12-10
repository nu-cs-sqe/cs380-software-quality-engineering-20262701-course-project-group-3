# BVA Analysis for BoardController
# Author: Sebastian Pacheco

**Scope:** Controller selection, promotion chooser dependency, success-only notifications, and last-move state. Proposed injectable chooser returns `Optional<PieceType>`; empty means canceled. Use headless controller tests; use EasyMock for time source.

### Method under test: `handleSquareClick(Location)` (including proposed chooser injection)

| Test case                  | System under test                                                        | Expected output                                                                       | Implemented?       |
|----------------------------|--------------------------------------------------------------------------|---------------------------------------------------------------------------------------|--------------------|
| TC01: Ordinary move        | Select ordinary pawn and legal destination                               | Chooser not invoked; one move and notification sequence                               | :white_check_mark: |
| TC02: Promotion selection  | Select promotable pawn and legal final square; chooser returns KNIGHT    | Chooser once; one promotion move; turn and history listeners each notified once       | :white_check_mark: |
| TC03: Cancel or close      | Chooser returns Optional.empty()                                         | No move, no notifications, unchanged domain state; source remains selected for retry  | :white_check_mark: |
| TC04: Invalid selection    | Injected chooser returns KING or PAWN                                    | No move, no successful-move events; selection retained                                | :white_check_mark: |
| TC05: Illegal destination  | Select pinned pawn then rejected final destination                       | No chooser, no move, no successful-move events                                        | :white_check_mark: |
| TC06: Timed selection      | Advance mocked time while chooser runs; then select valid promotion      | Mover time decreases during selection; clock switches once after acceptance           | :white_check_mark: |
| TC07: Timed cancellation   | Advance mocked time while chooser runs; then cancel                      | Mover remains active; elapsed time not refunded; no turn switch                       | :white_check_mark: |
| TC08: Last successful move | Make a promotion, then select another square or cancel another promotion | Last move remains prior accepted move; source and destination available for rendering | :white_check_mark: |
| TC09: Initial last move    | New controller before any move                                           | No last move available                                                                | :white_check_mark: |
| TC10: Failed move result   | Attempt a move that GameState rejects after selection                    | No success notifications; no last-move update                                         | :white_check_mark: |

## Task 17: En Passant Capture (#83)

**Scope:** Headless controller integration, capture classification for an empty en passant destination, successful-move notifications and last-move state. Use real board and game state; EasyMock for listeners and PromotionChooser when verifying interactions. Account for the initial synchronization callbacks in `addListener()` separately from move notifications. Pure visual behavior (capture ring, board redraw, last-move highlighting and captured-piece panel) is verified manually.

**BVA / equivalence partitions:** Selected/unselected source; legal/illegal destination; legal capture onto occupied square/empty en passant square; quiet move; no promotion prompt for en passant.

### Method under test: `handleSquareClick(Location)`, `isCaptureDestination(Location)` (proposed)

| Test case                                  | System under test                                                                                                                             | Expected output                                                                                                                                                                                                                                  | Implemented?        |
|--------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------|
| TC11: En passant selection and execution   | White e5; Black d7-d5; select e5, then d6                                                                                                     | d6 classified as capture despite empty square; one successful move; updated snapshot/history/captured maps; correct last move; selection cleared; chooser never called; turn and move listeners each notified once after initial synchronization | :white_check_mark:  |
| TC12: Capture classification partitions    | Query ordinary legal capture, quiet legal move, illegal destination (including an occupied square), or destination without a selected source  | True only for legal capture destinations; false otherwise; board and history unchanged                                                                                                                                                           | :white_check_mark:  | 

## Task 18: Castling (#84)

**BVA / equivalence partitions:** Legal castling as quiet selection, versus illegal castling not highlighted; both colors and both sides. Real domain objects with EasyMock PromotionChooser and GameStateListener; distinguish initial synchronization from notifications after a move.

### Methods under test: `handleSquareClick(Location)`, `isCaptureDestination(Location)`, `getLastMove()`, `getBoardSnapshot()`

| Test case                                    | System under test                                                                            | Expected output                                                                                                                                                                                                             | Implemented?         |
|----------------------------------------------|----------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------|
| TC13: Legal castling selection and execution | Select eligible king and click c- or g-file on home rank; parameterize both colors and sides | Destination present, not a capture; one move/turn notification after synchronization; no chooser call; snapshot moves both pieces; last move king endpoints and correct notation; selection cleared; capture maps unchanged | :white_check_mark:   |
| TC14: Illegal castling selection             | Select king with blocked or attacked castle path and click prohibited destination            | Destination absent; no successful move or turn notification; no chooser call; board, history, rights and active player unchanged                                                                                            | :white_check_mark:   |
