# BVA Analysis for Queen

**Author**: Raymond Gu

**Scope:** The `Queen` class is responsible for generating pseudo-legal destinations for a Queen on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

| Test case                                       | System under test                                                                                | Expected output                                                                                    | Implemented?       |
| ----------------------------------------------- | ------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------- | ------------------ |
| TC01: White queen at starting position (d1)     | Call the method at `new Location(7, 3)` on a standard board                                      | Returns a non-null, empty list                                                                     | :white_check_mark: |
| TC02: Black queen at starting position (d8)     | Call the method at `new Location(0, 3)` on a standard board                                      | Returns a non-null, empty list                                                                     | :white_check_mark: |
| TC03: Board remains unchanged                   | Capture a board snapshot, call the method for both White and Black queens, and compare afterward | The board's piece positions remain unchanged                                                       | :white_check_mark: |
| TC04: Queen in center of empty board            | Call the method at `new Location(3, 3)` on an empty board                                        | Returns all 27 valid destinations across horizontal, vertical, and diagonal directions             | :white_check_mark: |
| TC05: Queen in corner of empty board            | Call the method at `new Location(0, 0)` on an empty board                                        | Returns all 21 valid destinations along available horizontal, vertical, and diagonal directions    | :white_check_mark: |
| TC06: Queen on edge of empty board              | Call the method at `new Location(3, 0)` on an empty board                                        | Returns all 21 valid destinations along available horizontal, vertical, and diagonal directions    | :white_check_mark: |
| TC07: Friendly piece blocks horizontal movement | Place a friendly piece immediately to the queen's right                                          | The friendly piece's square and all squares beyond it in that direction are excluded               | :white_check_mark: |
| TC08: Enemy piece blocks horizontal movement    | Place an enemy piece immediately to the queen's right                                            | The enemy piece's square is included as a possible capture, but squares beyond it are excluded     | :white_check_mark: |
| TC09: Friendly piece blocks vertical movement   | Place a friendly piece immediately above the queen                                               | The friendly piece's square and all squares beyond it in that direction are excluded               | :white_check_mark: |
| TC10: Enemy piece blocks vertical movement      | Place an enemy piece immediately above the queen                                                 | The enemy piece's square is included as a possible capture, but squares beyond it are excluded     | :white_check_mark: |
| TC11: Friendly piece blocks diagonal movement   | Place a friendly piece on one of the queen's diagonal paths                                      | The friendly piece's square and all squares beyond it in that direction are excluded               | :white_check_mark: |
| TC12: Enemy piece blocks diagonal movement      | Place an enemy piece on one of the queen's diagonal paths                                        | The enemy piece's square is included as a possible capture, but squares beyond it are excluded     | :white_check_mark: |
| TC13: Multiple friendly pieces block movement   | Place friendly pieces along multiple horizontal, vertical, and diagonal paths                    | All friendly-occupied squares and squares beyond them in their respective directions are excluded  | :white_check_mark: |
| TC14: Multiple enemy pieces block movement      | Place enemy pieces along multiple horizontal, vertical, and diagonal paths                       | All enemy-occupied squares are included as possible captures, but squares beyond them are excluded | :white_check_mark: |
| TC15: Queen has no available destinations       | Place friendly pieces on all eight adjacent squares surrounding the queen                        | Returns an empty list because every movement direction is blocked immediately                      | :white_check_mark: |
| TC16: Queen can capture in all eight directions | Place an enemy piece on each of the eight adjacent squares surrounding the queen                 | Returns exactly eight destinations, one capture in each direction                                  | :white_check_mark: |

### Method under test: `makeCopy()` (via board copying)

| Test case                     | System under test                                     | Expected output                                         | Implemented?                                        |
| ----------------------------- | ----------------------------------------------------- | ------------------------------------------------------- | --------------------------------------------------- |
| TC-copy: Starting-board piece | Copy a standard board containing both colors of Queen | Corresponding copied board squares contain equal pieces | :white_check_mark: — `BoardTest.copy_StandardBoard` |
