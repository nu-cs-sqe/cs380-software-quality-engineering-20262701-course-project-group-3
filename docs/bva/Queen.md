# BVA Analysis for Queen
**Author**: Raymond Gu

**Scope:** The `Queen` class is responsible for generating pseudo-legal destinations for a Queen on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

|                                             | System under test                                                                                | Expected output                              | Implemented? |
|---------------------------------------------|--------------------------------------------------------------------------------------------------|----------------------------------------------|--------------|
| TC01: White queen at starting position (d1) | Call the method at `new Location(7, 3)` on a standard board                                      | Returns a non-null, empty list               |              |
| TC02: Black queen at starting position (d8) | Call the method at `new Location(0, 3)` on a standard board                                      | Returns a non-null, empty list               |              |
| TC03: Board remains unchanged               | Capture a board snapshot, call the method for both White and Black queens, and compare afterward | The board's piece positions remain unchanged |              |
