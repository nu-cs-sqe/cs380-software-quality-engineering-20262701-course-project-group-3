# BVA Analysis for Rook
**Author**: Raymond Gu

**Scope:** The `Rook` class is responsible for generating pseudo-legal destinations for a Rook on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

|                                            | System under test                                                                               | Expected output                              | Implemented? |
|--------------------------------------------|-------------------------------------------------------------------------------------------------|----------------------------------------------|--------------|
| TC01: White rook at starting position (a1) | Call the method at `new Location(7, 0)` on a standard board                                     | Returns a non-null, empty list               |              |
| TC02: White rook at starting position (h1) | Call the method at `new Location(7, 7)` on a standard board                                     | Returns a non-null, empty list               |              |
| TC03: Black rook at starting position (a8) | Call the method at `new Location(0, 0)` on a standard board                                     | Returns a non-null, empty list               |              |
| TC04: Black rook at starting position (h8) | Call the method at `new Location(0, 7)` on a standard board                                     | Returns a non-null, empty list               |              |
| TC05: Board remains unchanged              | Capture a board snapshot, call the method for both White and Black rooks, and compare afterward | The board's piece positions remain unchanged |              |