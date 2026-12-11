# BVA Analysis for Bishop

**Author**: Raymond Gu

**Scope:** The `Bishop` class is responsible for generating pseudo-legal destinations for a Bishop on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

| Test case                                       | System under test                                                                                 | Expected output                                                                                    | Implemented?       |
| ----------------------------------------------- | ------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------- | ------------------ |
| TC01: White bishop at starting position (c1)    | Call the method at `new Location(7, 2)` on a standard board                                       | Returns a non-null, empty list                                                                     | :white_check_mark: |
| TC02: White bishop at starting position (f1)    | Call the method at `new Location(7, 5)` on a standard board                                       | Returns a non-null, empty list                                                                     | :white_check_mark: |
| TC03: Black bishop at starting position (c8)    | Call the method at `new Location(0, 2)` on a standard board                                       | Returns a non-null, empty list                                                                     | :white_check_mark: |
| TC04: Black bishop at starting position (f8)    | Call the method at `new Location(0, 5)` on a standard board                                       | Returns a non-null, empty list                                                                     | :white_check_mark: |
| TC05: Board remains unchanged                   | Capture a board snapshot, call the method for both White and Black bishops, and compare afterward | The board's piece positions remain unchanged                                                       | :white_check_mark: |
| TC06: Bishop in center of empty board           | Call the method at `new Location(3, 3)` on an empty board                                         | Returns all 13 valid diagonal destinations                                                         | :white_check_mark: |
| TC07: Bishop in corner of empty board           | Call the method at `new Location(0, 0)` on an empty board                                         | Returns all 7 valid diagonal destinations                                                          | :white_check_mark: |
| TC08: Bishop on edge of empty board             | Call the method at `new Location(3, 0)` on an empty board                                         | Returns all 7 valid diagonal destinations                                                          | :white_check_mark: |
| TC09: Friendly piece blocks diagonal movement   | Place a friendly piece immediately along one of the bishop's diagonal paths                       | The friendly piece's square and all squares beyond it in that direction are excluded               | :white_check_mark: |
| TC10: Enemy piece blocks diagonal movement      | Place an enemy piece immediately along one of the bishop's diagonal paths                         | The enemy piece's square is included as a possible capture, but squares beyond it are excluded     | :white_check_mark: |
| TC11: Multiple friendly pieces block movement   | Place friendly pieces along multiple diagonal paths                                               | All friendly-occupied squares and squares beyond them in their respective directions are excluded  | :white_check_mark: |
| TC12: Multiple enemy pieces block movement      | Place enemy pieces along multiple diagonal paths                                                  | All enemy-occupied squares are included as possible captures, but squares beyond them are excluded | :white_check_mark: |
| TC13: Bishop has no available destinations      | Place friendly pieces on all four adjacent diagonal squares surrounding the bishop                | Returns an empty list because every movement direction is blocked immediately                      | :white_check_mark: |
| TC14: Bishop can capture in all four directions | Place an enemy piece on each of the four adjacent diagonal squares surrounding the bishop         | Returns exactly four destinations, one capture in each diagonal direction                          | :white_check_mark: |

### Method under test: `makeCopy()` (via board copying)

| Test case                     | System under test                                      | Expected output                                         | Implemented?                                        |
| ----------------------------- | ------------------------------------------------------ | ------------------------------------------------------- | --------------------------------------------------- |
| TC-copy: Starting-board piece | Copy a standard board containing both colors of Bishop | Corresponding copied board squares contain equal pieces | :white_check_mark: — `BoardTest.copy_StandardBoard` |
