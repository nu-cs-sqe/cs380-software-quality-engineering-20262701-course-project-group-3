# BVA Analysis for King

**Author**: Raymond Gu

**Scope:** The `King` class is responsible for generating pseudo-legal destinations for a King on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

|                                                        | System under test                                                                               | Expected output                                                                                   | Implemented? |
|--------------------------------------------------------|-------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------|--------------|
| TC01: White king at starting position (e1)             | Call the method at `new Location(7, 4)` on a standard board                                     | Returns a non-null, empty list                                                                    | ✅            |
| TC02: Black king at starting position (e8)             | Call the method at `new Location(0, 4)` on a standard board                                     | Returns a non-null, empty list                                                                    | ✅            |
| TC03: Board remains unchanged                          | Capture a board snapshot, call the method for both White and Black kings, and compare afterward | The board's piece positions remain unchanged                                                      | ✅            |
| TC04: King in center of empty board                    | Place a King at `new Location(3, 3)` on an empty board and call the method                      | Returns exactly eight adjacent destinations, covering horizontal, vertical, and diagonal movement | ✅            |
| TC05: King in corner                                   | Place a King at `new Location(0, 0)` and call the method                                        | Returns exactly three valid destinations                                                          | ✅            |
| TC06: King on edge                                     | Place a King at `new Location(0, 4)` and call the method                                        | Returns exactly five valid destinations                                                           | ✅            |
| TC07: Friendly piece occupies destination              | Place a friendly piece on one of the King's adjacent squares                                    | The friendly-occupied square is excluded from the returned list                                   | ✅            |
| TC08: Enemy piece occupies destination                 | Place an enemy piece on one of the King's adjacent squares                                      | The enemy-occupied square is included in the returned list as a possible capture                  | ✅            |
| TC09: Multiple friendly pieces occupy destinations     | Place friendly pieces on three adjacent squares                                                 | All three occupied squares are excluded, and the remaining five destinations are returned         | ✅            |
| TC10: Multiple enemy pieces occupy destinations        | Place enemy pieces on three adjacent squares                                                    | All three occupied squares are included, and all eight destinations are returned                  | ✅            |
| TC11: Multiple friendly pieces occupy all destinations | Surround the King with eight friendly pieces                                                    | Returns an empty list                                                                             | ✅            |
| TC12: Multiple enemy pieces occupy all destinations    | Surround the King with eight enemy pieces                                                       | Returns all eight adjacent destinations as possible captures                                      | ✅            |
| TC13: Board remains unchanged                          | Capture a board snapshot, call the method, and compare afterward                                | The board's piece positions remain unchanged                                                      | ✅            |