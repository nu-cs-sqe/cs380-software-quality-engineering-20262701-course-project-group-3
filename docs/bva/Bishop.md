# BVA Analysis for Bishop
**Author**: Raymond Gu

**Scope:** The `Bishop` class is responsible for generating pseudo-legal destinations for a Bishop on an 8×8 chessboard.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

|                                              | System under test                                                                                 | Expected output                              | Implemented? |
|----------------------------------------------|---------------------------------------------------------------------------------------------------|----------------------------------------------|--------------|
| TC01: White bishop at starting position (c1) | Call the method at `new Location(7, 2)` on a standard board                                       | Returns a non-null, empty list               |              |
| TC02: White bishop at starting position (f1) | Call the method at `new Location(7, 5)` on a standard board                                       | Returns a non-null, empty list               |              |
| TC03: Black bishop at starting position (c8) | Call the method at `new Location(0, 2)` on a standard board                                       | Returns a non-null, empty list               |              |
| TC04: Black bishop at starting position (f8) | Call the method at `new Location(0, 5)` on a standard board                                       | Returns a non-null, empty list               |              |
| TC05: Board remains unchanged                | Capture a board snapshot, call the method for both White and Black bishops, and compare afterward | The board's piece positions remain unchanged |              |
