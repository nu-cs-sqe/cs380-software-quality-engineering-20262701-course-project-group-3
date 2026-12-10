# BVA Analysis for BoardController
# Author: Sebastian Pacheco

**Scope:** Controller selection, promotion chooser dependency, success-only notifications, and last-move state. Proposed injectable chooser returns `Optional<PieceType>`; empty means canceled. Use headless controller tests; use EasyMock for time source.

### Method under test: `handleSquareClick(Location)` (including proposed chooser injection)

| Test case                  | System under test                                                        | Expected output                                                                       | Implemented? |
|----------------------------|--------------------------------------------------------------------------|---------------------------------------------------------------------------------------|--------------|
| TC01: Ordinary move        | Select ordinary pawn and legal destination                               | Chooser not invoked; one move and notification sequence                               | :white_check_mark:          |
| TC02: Promotion selection  | Select promotable pawn and legal final square; chooser returns KNIGHT    | Chooser once; one promotion move; turn and history listeners each notified once       | :white_check_mark:          |
| TC03: Cancel or close      | Chooser returns Optional.empty()                                         | No move, no notifications, unchanged domain state; source remains selected for retry  | :white_check_mark:          |
| TC04: Invalid selection    | Injected chooser returns KING or PAWN                                    | No move, no successful-move events; selection retained                                | :white_check_mark:          |
| TC05: Illegal destination  | Select pinned pawn then rejected final destination                       | No chooser, no move, no successful-move events                                        | :white_check_mark:          |
| TC06: Timed selection      | Advance mocked time while chooser runs; then select valid promotion      | Mover time decreases during selection; clock switches once after acceptance           | :white_check_mark:          |
| TC07: Timed cancellation   | Advance mocked time while chooser runs; then cancel                      | Mover remains active; elapsed time not refunded; no turn switch                       | :white_check_mark:          |
| TC08: Last successful move | Make a promotion, then select another square or cancel another promotion | Last move remains prior accepted move; source and destination available for rendering | :white_check_mark:          |
| TC09: Initial last move    | New controller before any move                                           | No last move available                                                                | :x:          |
| TC10: Failed move result   | Attempt a move that GameState rejects after selection                    | No success notifications; no last-move update                                         | :x:          |
