# BVA Analysis for Rook

**Author**: Raymond Gu

**Scope:** The `Rook` class is responsible for generating pseudo-legal destinations for a Rook on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

| Test case                                       | System under test                                                                               | Expected output                                                                                            | Implemented?       |
| ----------------------------------------------- | ----------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- | ------------------ |
| TC01: White rook at starting position (a1)      | Call the method at `new Location(7, 0)` on a standard board                                     | Returns a non-null, empty list                                                                             | :white_check_mark: |
| TC02: White rook at starting position (h1)      | Call the method at `new Location(7, 7)` on a standard board                                     | Returns a non-null, empty list                                                                             | :white_check_mark: |
| TC03: Black rook at starting position (a8)      | Call the method at `new Location(0, 0)` on a standard board                                     | Returns a non-null, empty list                                                                             | :white_check_mark: |
| TC04: Black rook at starting position (h8)      | Call the method at `new Location(0, 7)` on a standard board                                     | Returns a non-null, empty list                                                                             | :white_check_mark: |
| TC05: Board remains unchanged                   | Capture a board snapshot, call the method for both White and Black rooks, and compare afterward | The board's piece positions remain unchanged                                                               | :white_check_mark: |
| TC06: Rook in center of empty board             | Call the method at `new Location(3, 3)` on an empty board                                       | Returns exactly 14 destinations: 7 horizontal and 7 vertical                                               | :white_check_mark: |
| TC07: Rook in corner of empty board             | Call the method at `new Location(0, 0)` on an empty board                                       | Returns exactly 14 destinations: 7 horizontal and 7 vertical                                               | :white_check_mark: |
| TC08: Rook on edge of empty board               | Call the method at `new Location(3, 0)` on an empty board                                       | Returns exactly 14 destinations: 7 horizontal and 7 vertical                                               | :white_check_mark: |
| TC09: Friendly piece blocks horizontal movement | Place a friendly piece immediately to the rook's right                                          | The friendly piece's square and all squares beyond it in that direction are excluded                       | :white_check_mark: |
| TC10: Enemy piece blocks horizontal movement    | Place an enemy piece immediately to the rook's right                                            | The enemy piece's square is included as a possible capture, but squares beyond it are excluded             | :white_check_mark: |
| TC11: Friendly piece blocks vertical movement   | Place a friendly piece immediately above the rook                                               | The friendly piece's square and all squares beyond it in that direction are excluded                       | :white_check_mark: |
| TC12: Enemy piece blocks vertical movement      | Place an enemy piece immediately above the rook                                                 | The enemy piece's square is included as a possible capture, but squares beyond it are excluded             | :white_check_mark: |
| TC13: Multiple friendly pieces block movement   | Place friendly pieces along multiple horizontal and vertical paths                              | All friendly-occupied squares and squares beyond those pieces in their respective directions are excluded  | :white_check_mark: |
| TC14: Multiple enemy pieces block movement      | Place enemy pieces along multiple horizontal and vertical paths                                 | All enemy-occupied squares are included as possible captures, but squares beyond those pieces are excluded | :white_check_mark: |
| TC15: Rook has no available destinations        | Place friendly pieces on all four adjacent squares surrounding the rook                         | Returns an empty list because all four movement directions are blocked immediately                         | :white_check_mark: |
| TC16: Rook can capture in all four directions   | Place an enemy piece on each of the four adjacent squares surrounding the rook                  | Returns exactly four destinations, one capture in each direction                                           | :white_check_mark: |

### Method under test: `makeCopy()` (via board copying)

| Test case                     | System under test                                    | Expected output                                         | Implemented?                                        |
| ----------------------------- | ---------------------------------------------------- | ------------------------------------------------------- | --------------------------------------------------- |
| TC-copy: Starting-board piece | Copy a standard board containing both colors of Rook | Corresponding copied board squares contain equal pieces | :white_check_mark: — `BoardTest.copy_StandardBoard` |
