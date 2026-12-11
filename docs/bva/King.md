# BVA Analysis for King

**Author**: Raymond Gu

**Scope:** The `King` class is responsible for generating pseudo-legal destinations for a King on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

| Test case                                              | System under test                                                                               | Expected output                                                                                   | Implemented?       |
| ------------------------------------------------------ | ----------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------ |
| TC01: White king at starting position (e1)             | Call the method at `new Location(7, 4)` on a standard board                                     | Returns a non-null, empty list                                                                    | :white_check_mark: |
| TC02: Black king at starting position (e8)             | Call the method at `new Location(0, 4)` on a standard board                                     | Returns a non-null, empty list                                                                    | :white_check_mark: |
| TC03: Board remains unchanged                          | Capture a board snapshot, call the method for both White and Black kings, and compare afterward | The board's piece positions remain unchanged                                                      | :white_check_mark: |
| TC04: King in center of empty board                    | Place a King at `new Location(3, 3)` on an empty board and call the method                      | Returns exactly eight adjacent destinations, covering horizontal, vertical, and diagonal movement | :white_check_mark: |
| TC05: King in corner                                   | Place a King at `new Location(0, 0)` and call the method                                        | Returns exactly three valid destinations                                                          | :white_check_mark: |
| TC06: King on edge                                     | Place a King at `new Location(0, 4)` and call the method                                        | Returns exactly five valid destinations                                                           | :white_check_mark: |
| TC07: Friendly piece occupies destination              | Place a friendly piece on one of the King's adjacent squares                                    | The friendly-occupied square is excluded from the returned list                                   | :white_check_mark: |
| TC08: Enemy piece occupies destination                 | Place an enemy piece on one of the King's adjacent squares                                      | The enemy-occupied square is included in the returned list as a possible capture                  | :white_check_mark: |
| TC09: Multiple friendly pieces occupy destinations     | Place friendly pieces on three adjacent squares                                                 | All three occupied squares are excluded, and the remaining five destinations are returned         | :white_check_mark: |
| TC10: Multiple enemy pieces occupy destinations        | Place enemy pieces on three adjacent squares                                                    | All three occupied squares are included, and all eight destinations are returned                  | :white_check_mark: |
| TC11: Multiple friendly pieces occupy all destinations | Surround the King with eight friendly pieces                                                    | Returns an empty list                                                                             | :white_check_mark: |
| TC12: Multiple enemy pieces occupy all destinations    | Surround the King with eight enemy pieces                                                       | Returns all eight adjacent destinations as possible captures                                      | :white_check_mark: |
| TC13: Board remains unchanged                          | Capture a board snapshot, call the method, and compare afterward                                | The board's piece positions remain unchanged                                                      | :white_check_mark: |

### Method under test: `getPseudoLegalDestinations(Board, Location)`

Regression suite: `MovementOrderTest`. This preserves deterministic destination ordering as well as membership.

| Test case                              | System under test                           | Expected output                                             | Implemented?       |
| -------------------------------------- | ------------------------------------------- | ----------------------------------------------------------- | ------------------ |
| TC01-destinationOrder: Interior square | Both colors on (3,3), otherwise empty board | All eight destinations returned in existing row-major order | :white_check_mark: |

### Method under test: `makeCopy()` (via board copying)

| Test case                     | System under test                                    | Expected output                                         | Implemented?                                        |
| ----------------------------- | ---------------------------------------------------- | ------------------------------------------------------- | --------------------------------------------------- |
| TC-copy: Starting-board piece | Copy a standard board containing both colors of King | Corresponding copied board squares contain equal pieces | :white_check_mark: — `BoardTest.copy_StandardBoard` |
