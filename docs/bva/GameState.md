# BVA Analysis for GameState
# Author: Sebastian Pacheco, Raymond Gu

**Scope:** GameState initialization, player naming, and initial game state. Turn switching, move recording, captures, and game completion will be implemented in later features.

### Method under test: `GameState(String whitePlayerName, String blackPlayerName)` and `getActivePlayerName()`

|                                | System under test                                             | Expected output                           | Implemented?       |
|--------------------------------|---------------------------------------------------------------|-------------------------------------------|--------------------|
| TC01: Minimum nonempty names   | `new GameState("A", "B")`; call `getActivePlayerName()`       | Returns `"A"` (White moves first)         | :white_check_mark: |
| TC02: Typical player names     | `new GameState("Alice", "Bob")`; call `getActivePlayerName()` | Returns `"Alice"`                         | :white_check_mark: |
| TC03: Reversed player names    | `new GameState("Bob", "Alice")`; call `getActivePlayerName()` | Returns `"Bob"` (first argument is White) | :white_check_mark: |

### Initial state verification

These cases concern initialization mentioned by the instructor. They should be tested through observable behavior when the corresponding public functionality becomes available.

|                               | System under test       | Expected output                                          | Implemented?       |
|-------------------------------|-------------------------|----------------------------------------------------------|--------------------|
| TC04: Initial status          | Create a new GameState  | Status is `PLAYING`                                      | :white_check_mark: |
| TC05: Initial move history    | Create a new GameState  | Move history is empty                                    | :white_check_mark: |
| TC06: Initial captured pieces | Create a new GameState  | White and Black have zero captures for every `PieceType` | :white_check_mark: |

### Method under test: `attackedByPawn(Location square, Color attackerColor)`

| Test case                                | System under test                                           | Expected output                                                 | Implemented? |
|------------------------------------------|-------------------------------------------------------------|-----------------------------------------------------------------|--------------|
| TC01: White pawn attacks diagonally      | Place a White pawn diagonally in front of the target square | Returns `true` because the White pawn attacks the target square |              |
| TC02: White pawn does not attack forward | Place a White pawn directly in front of the target square   | Returns `false` because pawns only attack diagonally            |              |
| TC03: Black pawn attacks diagonally      | Place a Black pawn diagonally in front of the target square | Returns `true` because the Black pawn attacks the target square |              |
| TC04: Black pawn does not attack forward | Place a Black pawn directly in front of the target square   | Returns `false` because pawns only attack diagonally            |              |

### Method under test: `attackedByKnight(Location square, Color attackerColor)`

| Test case                                        | System under test                                                                               | Expected output                                                   | Implemented? |
|--------------------------------------------------|-------------------------------------------------------------------------------------------------|-------------------------------------------------------------------|--------------|
| TC01: White knight attacks target square         | Place a White knight at one of the eight valid L-shaped positions relative to the target square | Returns `true` because the White knight attacks the target square |              |
| TC02: White knight does not attack target square | Place a White knight at a position that is not an L-shaped move away from the target square     | Returns `false`                                                   |              |
| TC03: Black knight attacks target square         | Place a Black knight at one of the eight valid L-shaped positions relative to the target square | Returns `true` because the Black knight attacks the target square |              |
| TC04: Black knight does not attack target square | Place a Black knight at a position that is not an L-shaped move away from the target square     | Returns `false`                                                   |              |

### Method under test: `attackedByKing(Location square, Color attackerColor)`

| Test case                                       | System under test                                                                  | Expected output                                            | Implemented? |
|-------------------------------------------------|------------------------------------------------------------------------------------|------------------------------------------------------------|--------------|
| TC01: White king attacks adjacent square        | Place a White king on an adjacent square (horizontally, vertically, or diagonally) | Returns `true` because kings attack all adjacent squares   |              |
| TC02: White king does not attack distant square | Place a White king more than one square away from the target                       | Returns `false` because kings only attack adjacent squares |              |
| TC03: Black king attacks adjacent square        | Place a Black king on an adjacent square (horizontally, vertically, or diagonally) | Returns `true` because kings attack all adjacent squares   |              |
| TC04: Black king does not attack distant square | Place a Black king more than one square away from the target                       | Returns `false` because kings only attack adjacent squares |              |

### Method under test: `attackedByQueen(Location square, Color attackerColor)`

| Test case                                       | System under test                                                                                             | Expected output                                                        | Implemented? |
|-------------------------------------------------|---------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------|--------------|
| TC01: White queen attacks target square         | Place a White queen along a clear horizontal, vertical, or diagonal path to the target                        | Returns `true` because queens attack along ranks, files, and diagonals |              |
| TC02: White queen does not attack target square | Place a White queen in a position that is not horizontally, vertically, or diagonally aligned with the target | Returns `false`                                                        |              |
| TC03: Black queen attacks target square         | Place a Black queen along a clear horizontal, vertical, or diagonal path to the target                        | Returns `true` because queens attack along ranks, files, and diagonals |              |
| TC04: Black queen does not attack target square | Place a Black queen in a position that is not horizontally, vertically, or diagonally aligned with the target | Returns `false`                                                        |              |

### Method under test: `attackedByBishop(Location square, Color attackerColor)`

| Test case                                        | System under test                                                               | Expected output                                  | Implemented? |
|--------------------------------------------------|---------------------------------------------------------------------------------|--------------------------------------------------|--------------|
| TC01: White bishop attacks diagonally            | Place a White bishop along a clear diagonal path to the target                  | Returns `true` because bishops attack diagonally |              |
| TC02: White bishop does not attack target square | Place a White bishop on a square that is not diagonally aligned with the target | Returns `false`                                  |              |
| TC03: Black bishop attacks diagonally            | Place a Black bishop along a clear diagonal path to the target                  | Returns `true` because bishops attack diagonally |              |
| TC04: Black bishop does not attack target square | Place a Black bishop on a square that is not diagonally aligned with the target | Returns `false`                                  |              |

### Method under test: `attackedByRook(Location square, Color attackerColor)`

| Test case                                      | System under test                                                                             | Expected output                                           | Implemented? |
|------------------------------------------------|-----------------------------------------------------------------------------------------------|-----------------------------------------------------------|--------------|
| TC01: White rook attacks target square         | Place a White rook along a clear horizontal or vertical path to the target                    | Returns `true` because rooks attack along ranks and files |              |
| TC02: White rook does not attack target square | Place a White rook on a square that is not horizontally or vertically aligned with the target | Returns `false`                                           |              |
| TC03: Black rook attacks target square         | Place a Black rook along a clear horizontal or vertical path to the target                    | Returns `true` because rooks attack along ranks and files |              |
| TC04: Black rook does not attack target square | Place a Black rook on a square that is not horizontally or vertically aligned with the target | Returns `false`                                           |              |

### Method under test: `isSquareAttacked(Location square, Color attackerColor)`

| Test case                       | System under test                                                                                     | Expected output | Implemented? |
|---------------------------------|-------------------------------------------------------------------------------------------------------|-----------------|--------------|
| TC01: Single attacking piece    | Place one attacking pawn or knight in a position where it attacks the target square                   | Returns `true`  |              |
| TC02: Multiple attacking pieces | Place multiple attacking pieces of the specified color, with at least one attacking the target square | Returns `true`  |              |
| TC03: No attacking pieces       | Place pieces of the specified color on the board, none of which attack the target square              | Returns `false` |              |

### Method under test: `findKing(Color color)`

| Test case                          | System under test                                                           | Expected output                                      | Implemented? |
|------------------------------------|-----------------------------------------------------------------------------|------------------------------------------------------|--------------|
| TC01: King exists on board         | Place a king of the specified color on the board and call `findKing(color)` | Returns an `Optional` containing the king's location |              |
| TC02: King does not exist on board | Call `findKing(color)` on a board without a king of the specified color     | Returns `Optional.empty()`                           |              |

### Method under test: `isKingAttacked(Color color)`

| Test case                  | System under test                                                                       | Expected output                               | Implemented? |
|----------------------------|-----------------------------------------------------------------------------------------|-----------------------------------------------|--------------|
| TC01: King is attacked     | Place the specified color's king on a square attacked by an opposing pawn or knight     | Returns `true`                                |              |
| TC02: King is not attacked | Place the specified color's king on a square that is not attacked by any opposing piece | Returns `false`                               |              |
| TC03: King does not exist  | Call `isKingAttacked(color)` on a board without a king of the specified color           | Returns `false` without throwing an exception |              |

### Method under test: `leavesKingAttacked(Board board, Color mover, Move move)`

| Test case                               | System under test                                                                                      | Expected output                                                            | Implemented? |
|-----------------------------------------|--------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------|--------------|
| TC01: Move leaves king attacked         | Simulate a move that exposes the mover's king to an opposing pawn or knight                            | Returns `true` because the mover's king is attacked after the move         |              |
| TC02: Move does not leave king attacked | Simulate a move that does not leave the mover's king attacked                                          | Returns `false`                                                            |              |
| TC03: Original board remains unchanged  | Capture a snapshot of the board, call `leavesKingAttacked()`, and compare the original board afterward | The original board remains unchanged because the move is applied to a copy |              |

### Method under test: `filterLegal(Board board, Color mover, List<Move> candidates)`

| Test case                                    | System under test                                                                                   | Expected output                                                                         | Implemented? |
|----------------------------------------------|-----------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------|--------------|
| TC01: Filter a single illegal move           | Provide a candidate list containing one move that leaves the mover's king attacked                  | Returns an empty list because the move is illegal                                       |              |
| TC02: Filter multiple candidate moves        | Provide a candidate list containing both legal and illegal moves                                    | Returns a new list containing only the legal moves                                      |              |
| TC03: No candidate moves leave king attacked | Provide a candidate list containing only legal moves                                                | Returns all candidate moves                                                             |              |
| TC04: Starting position legal moves          | Call `filterLegal()` with all pseudo-legal moves for White from the standard starting position      | Returns all 20 legal moves                                                              |              |
| TC05: Original board remains unchanged       | Capture a snapshot of the board, call `filterLegal()`, and compare the board afterward              | The original board's piece positions remain unchanged                                   |              |
| TC06: Candidate list remains unchanged       | Capture a copy of the candidate list, call `filterLegal()`, and compare the original list afterward | The original candidate list remains unchanged, and the returned list is a separate list |              |