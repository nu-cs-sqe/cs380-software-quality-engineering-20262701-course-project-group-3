# BVA Analysis for Bishop
**Author**: Raymond Gu

**Scope:** The `Bishop` class is responsible for generating pseudo-legal destinations for a Bishop on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

|                                            | System under test                                                                               | Expected output                              | Implemented? |
|--------------------------------------------|-------------------------------------------------------------------------------------------------|----------------------------------------------|--------------|
| TC01: White king at starting position (e1) | Call the method at `new Location(7, 4)` on a standard board                                     | Returns a non-null, empty list               |              |
| TC02: Black king at starting position (e8) | Call the method at `new Location(0, 4)` on a standard board                                     | Returns a non-null, empty list               |              |
| TC03: Board remains unchanged              | Capture a board snapshot, call the method for both White and Black kings, and compare afterward | The board's piece positions remain unchanged |              |
