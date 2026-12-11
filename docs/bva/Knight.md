# BVA Analysis for Knight

**Author**: Raymond Gu

**Scope:** The `Knight` class is responsible for generating pseudo-legal destinations for a knight on an 8×8 chessboard.
It should generate all valid L-shaped moves, exclude destinations that are off the board or occupied by friendly pieces,
and include destinations occupied by enemy pieces as possible captures. Knight movement is not blocked by adjacent
pieces, and the method should not mutate the board.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

| Test case                                          | System under test                                                                 | Expected output                                                                                | Implemented?       |
| -------------------------------------------------- | --------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- | ------------------ |
| TC01: Knight at starting position (b1)             | Call: `getPseudoLegalDestinations(board, new Location(7, 1))` on a standard board | Returns exactly two destinations: a3 and c3                                                    | :white_check_mark: |
| TC02: Knight at starting position (g1)             | Call: `getPseudoLegalDestinations(board, new Location(7, 6))` on a standard board | Returns exactly two destinations: f3 and h3                                                    | :white_check_mark: |
| TC03: Black knight at starting position (b8)       | Call: `getPseudoLegalDestinations(board, new Location(0, 1))` on a standard board | Returns exactly two destinations: a6 and c6                                                    | :white_check_mark: |
| TC04: Black knight at starting position (g8)       | Call: `getPseudoLegalDestinations(board, new Location(0, 6))` on a standard board | Returns exactly two destinations: f6 and h6                                                    | :white_check_mark: |
| TC05: Knight in center of empty board              | Call: `getPseudoLegalDestinations(board, new Location(3, 3))` on an empty board   | Returns all eight valid destinations: b3, b5, c2, c6, e2, e6, f3, and f5                       | :white_check_mark: |
| TC06: Knight in corner                             | Call: `getPseudoLegalDestinations(board, new Location(0, 0))` on an empty board   | Returns exactly two destinations: b3 and c2                                                    | :white_check_mark: |
| TC07: Knight on edge                               | Call: `getPseudoLegalDestinations(board, new Location(3, 0))` on an empty board   | Returns exactly four valid destinations                                                        | :white_check_mark: |
| TC08: Friendly piece occupies destination          | Place a friendly piece on one of the knight's valid destinations                  | The occupied destination is excluded from the returned list                                    | :white_check_mark: |
| TC09: Enemy piece occupies destination             | Place an enemy piece on one of the knight's valid destinations                    | The occupied destination is included in the returned list as a possible capture                | :white_check_mark: |
| TC10: Adjacent pieces do not block movement        | Surround the knight with friendly and enemy pieces on adjacent squares            | The knight can still reach all otherwise valid destinations                                    | :white_check_mark: |
| TC11: Multiple friendly pieces occupy destinations | Place friendly pieces on multiple valid destinations                              | All friendly-occupied destinations are excluded, while unoccupied destinations remain included | :white_check_mark: |
| TC12: Multiple enemy pieces occupy destinations    | Place enemy pieces on multiple valid destinations                                 | All enemy-occupied destinations are included in the returned list                              | :white_check_mark: |
| TC13: All destinations occupied by friendly pieces | Place friendly pieces on all valid destinations                                   | Returns an empty list                                                                          | :white_check_mark: |
| TC14: All destinations occupied by enemy pieces    | Place enemy pieces on all valid destinations                                      | Returns all eight valid destinations when the knight is in the center                          | :white_check_mark: |
| TC15: Board remains unchanged                      | Capture a board snapshot, call the method, and compare the board afterward        | The board's piece positions remain unchanged                                                   | :white_check_mark: |

### Method under test: `getPseudoLegalDestinations(Board, Location)`

Regression suite: `MovementOrderTest`. This preserves deterministic destination ordering as well as membership.

| Test case                              | System under test                           | Expected output                                             | Implemented?       |
| -------------------------------------- | ------------------------------------------- | ----------------------------------------------------------- | ------------------ |
| TC01-destinationOrder: Interior square | Both colors on (3,3), otherwise empty board | All eight destinations returned in existing row-major order | :white_check_mark: |

### Method under test: `makeCopy()` (via board copying)

| Test case                     | System under test                                      | Expected output                                         | Implemented?                                        |
| ----------------------------- | ------------------------------------------------------ | ------------------------------------------------------- | --------------------------------------------------- |
| TC-copy: Starting-board piece | Copy a standard board containing both colors of Knight | Corresponding copied board squares contain equal pieces | :white_check_mark: — `BoardTest.copy_StandardBoard` |
