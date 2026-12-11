# BVA Analysis for Board

**Author**: Raymond Gu, Larry Ling

**Scope:** The `Board` class stores chess pieces in an 8×8 grid. It is responsible for initializing the standard
starting position and providing access to pieces on specific squares. It should also support constructing empty boards
so that individual piece movement can be tested under different board configurations.

### Constructor: `Board(boolean initialize)`

| Test case                                 | System under test        | Expected output                                                              | Implemented?       |
| ----------------------------------------- | ------------------------ | ---------------------------------------------------------------------------- | ------------------ |
| TC01-Board: Standard board initialization | Call: `new Board(true)`  | Creates an 8×8 board with all 32 pieces in their standard starting positions | :white_check_mark: |
| TC02-Board: Empty board initialization    | Call: `new Board(false)` | Creates an 8×8 board with all 64 squares empty                               | :white_check_mark: |

### Method under test: `setPiece(Location location, Piece piece)`

| Test case                                     | System under test                                         | Expected output                                    | Implemented?       |
| --------------------------------------------- | --------------------------------------------------------- | -------------------------------------------------- | ------------------ |
| TC01-setPiece: Place piece in center          | Call: `setPiece(new Location(4, 4), new Pawn(WHITE))`     | Pawn is placed at the specified location           | :white_check_mark: |
| TC02-setPiece: Place piece at corner          | Call: `setPiece(new Location(0, 0), new Rook(WHITE))`     | Rook is placed at the corner square                | :white_check_mark: |
| TC03-setPiece: Place piece at opposite corner | Call: `setPiece(new Location(7, 7), new Knight(BLACK))`   | Knight is placed at the opposite corner            | :white_check_mark: |
| TC04-setPiece: Replace existing piece         | Call: Place a second piece at a location already occupied | The new piece replaces the previously placed piece | :white_check_mark: |

### Method under test: `getPiece(Location location)`

| Test case                                       | System under test                                                 | Expected output                                                    | Implemented?       |
| ----------------------------------------------- | ----------------------------------------------------------------- | ------------------------------------------------------------------ | ------------------ |
| TC01-getPiece: Retrieve existing piece          | Call: `getPiece(location)` after placing a piece at that location | Returns an `Optional` containing the piece occupying that location | :white_check_mark: |
| TC02-getPiece: Retrieve empty square            | Call: `getPiece(location)` on an unoccupied square                | Returns `Optional.empty()`                                         | :white_check_mark: |
| TC03-getPiece: Retrieve corner piece            | Call: `getPiece(location)` for a piece at `(0, 0)`                | Returns the piece occupying the corner                             | :white_check_mark: |
| TC04-getPiece: Retrieve opposite corner piece   | Call: `getPiece(location)` for a piece at `(7, 7)`                | Returns the piece occupying the opposite corner                    | :white_check_mark: |
| TC05-getPiece: Retrieve piece after replacement | Call: `getPiece(location)` after replacing an existing piece      | Returns the newly placed piece                                     | :white_check_mark: |

### Method under test: `getSnapshot()`

| Test case                                     | System under test                                                          | Expected output                                                                               | Implemented?       |
| --------------------------------------------- | -------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------- | ------------------ |
| TC01-getSnapshot: Snapshot of standard board  | Call: `getSnapshot()` on a standard board                                  | Returns a copy containing the same piece positions as the original board                      | :white_check_mark: |
| TC02-getSnapshot: Snapshot of empty board     | Call: `getSnapshot()` on an empty board                                    | Returns an 8×8 array containing only `null` values                                            | :white_check_mark: |
| TC03-getSnapshot: Snapshot independence       | Call: `getSnapshot()` and modify the returned array                        | Original board remains unchanged                                                              | :white_check_mark: |
| TC04-getSnapshot: Snapshot piece independence | Call: `getSnapshot()` and compare pieces in corresponding occupied squares | Snapshot contains copies of the original pieces rather than references to the original pieces | :white_check_mark: |

### Method under test: `attackedByPawn(Location square, Color attackerColor)`

| Test case                                               | System under test                                           | Expected output                                                 | Implemented?       |
| ------------------------------------------------------- | ----------------------------------------------------------- | --------------------------------------------------------------- | ------------------ |
| TC01-attackedByPawn: White pawn attacks diagonally      | Place a White pawn diagonally in front of the target square | Returns `true` because the White pawn attacks the target square | :white_check_mark: |
| TC02-attackedByPawn: White pawn does not attack forward | Place a White pawn directly in front of the target square   | Returns `false` because pawns only attack diagonally            | :white_check_mark: |
| TC03-attackedByPawn: Black pawn attacks diagonally      | Place a Black pawn diagonally in front of the target square | Returns `true` because the Black pawn attacks the target square | :white_check_mark: |
| TC04-attackedByPawn: Black pawn does not attack forward | Place a Black pawn directly in front of the target square   | Returns `false` because pawns only attack diagonally            | :white_check_mark: |

### Method under test: `attackedByKnight(Location square, Color attackerColor)`

| Test case                                                         | System under test                                                                               | Expected output                                                   | Implemented?       |
| ----------------------------------------------------------------- | ----------------------------------------------------------------------------------------------- | ----------------------------------------------------------------- | ------------------ |
| TC01-attackedByKnight: White knight attacks target square         | Place a White knight at one of the eight valid L-shaped positions relative to the target square | Returns `true` because the White knight attacks the target square | :white_check_mark: |
| TC02-attackedByKnight: White knight does not attack target square | Place a White knight at a position that is not an L-shaped move away from the target square     | Returns `false`                                                   | :white_check_mark: |
| TC03-attackedByKnight: Black knight attacks target square         | Place a Black knight at one of the eight valid L-shaped positions relative to the target square | Returns `true` because the Black knight attacks the target square | :white_check_mark: |
| TC04-attackedByKnight: Black knight does not attack target square | Place a Black knight at a position that is not an L-shaped move away from the target square     | Returns `false`                                                   | :white_check_mark: |

### Method under test: `attackedByKing(Location square, Color attackerColor)`

| Test case                                                      | System under test                                                                  | Expected output                                            | Implemented?       |
| -------------------------------------------------------------- | ---------------------------------------------------------------------------------- | ---------------------------------------------------------- | ------------------ |
| TC01-attackedByKing: White king attacks adjacent square        | Place a White king on an adjacent square (horizontally, vertically, or diagonally) | Returns `true` because kings attack all adjacent squares   | :white_check_mark: |
| TC02-attackedByKing: White king does not attack distant square | Place a White king more than one square away from the target                       | Returns `false` because kings only attack adjacent squares | :white_check_mark: |
| TC03-attackedByKing: Black king attacks adjacent square        | Place a Black king on an adjacent square (horizontally, vertically, or diagonally) | Returns `true` because kings attack all adjacent squares   | :white_check_mark: |
| TC04-attackedByKing: Black king does not attack distant square | Place a Black king more than one square away from the target                       | Returns `false` because kings only attack adjacent squares | :white_check_mark: |

### Method under test: `attackedByQueen(Location square, Color attackerColor)`

| Test case                                                       | System under test                                                                                             | Expected output                                                        | Implemented?       |
| --------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------- | ------------------ |
| TC01-attackedByQueen: White queen attacks target square         | Place a White queen along a clear horizontal, vertical, or diagonal path to the target                        | Returns `true` because queens attack along ranks, files, and diagonals | :white_check_mark: |
| TC02-attackedByQueen: White queen does not attack target square | Place a White queen in a position that is not horizontally, vertically, or diagonally aligned with the target | Returns `false`                                                        | :white_check_mark: |
| TC03-attackedByQueen: Black queen attacks target square         | Place a Black queen along a clear horizontal, vertical, or diagonal path to the target                        | Returns `true` because queens attack along ranks, files, and diagonals | :white_check_mark: |
| TC04-attackedByQueen: Black queen does not attack target square | Place a Black queen in a position that is not horizontally, vertically, or diagonally aligned with the target | Returns `false`                                                        | :white_check_mark: |

### Method under test: `attackedByBishop(Location square, Color attackerColor)`

| Test case                                                         | System under test                                                               | Expected output                                  | Implemented?       |
| ----------------------------------------------------------------- | ------------------------------------------------------------------------------- | ------------------------------------------------ | ------------------ |
| TC01-attackedByBishop: White bishop attacks diagonally            | Place a White bishop along a clear diagonal path to the target                  | Returns `true` because bishops attack diagonally | :white_check_mark: |
| TC02-attackedByBishop: White bishop does not attack target square | Place a White bishop on a square that is not diagonally aligned with the target | Returns `false`                                  | :white_check_mark: |
| TC03-attackedByBishop: Black bishop attacks diagonally            | Place a Black bishop along a clear diagonal path to the target                  | Returns `true` because bishops attack diagonally | :white_check_mark: |
| TC04-attackedByBishop: Black bishop does not attack target square | Place a Black bishop on a square that is not diagonally aligned with the target | Returns `false`                                  | :white_check_mark: |

### Method under test: `attackedByRook(Location square, Color attackerColor)`

| Test case                                                     | System under test                                                                             | Expected output                                           | Implemented?       |
| ------------------------------------------------------------- | --------------------------------------------------------------------------------------------- | --------------------------------------------------------- | ------------------ |
| TC01-attackedByRook: White rook attacks target square         | Place a White rook along a clear horizontal or vertical path to the target                    | Returns `true` because rooks attack along ranks and files | :white_check_mark: |
| TC02-attackedByRook: White rook does not attack target square | Place a White rook on a square that is not horizontally or vertically aligned with the target | Returns `false`                                           | :white_check_mark: |
| TC03-attackedByRook: Black rook attacks target square         | Place a Black rook along a clear horizontal or vertical path to the target                    | Returns `true` because rooks attack along ranks and files | :white_check_mark: |
| TC04-attackedByRook: Black rook does not attack target square | Place a Black rook on a square that is not horizontally or vertically aligned with the target | Returns `false`                                           | :white_check_mark: |

### Method under test: `isSquareAttacked(Location square, Color attackerColor)`

| Test case                                        | System under test                                                                                     | Expected output | Implemented?       |
| ------------------------------------------------ | ----------------------------------------------------------------------------------------------------- | --------------- | ------------------ |
| TC01-isSquareAttacked: Single attacking piece    | Place one attacking pawn or knight in a position where it attacks the target square                   | Returns `true`  | :white_check_mark: |
| TC02-isSquareAttacked: Multiple attacking pieces | Place multiple attacking pieces of the specified color, with at least one attacking the target square | Returns `true`  | :white_check_mark: |
| TC03-isSquareAttacked: No attacking pieces       | Place pieces of the specified color on the board, none of which attack the target square              | Returns `false` | :white_check_mark: |

### Method under test: `findKing(Color color)`

| Test case                                 | System under test                                                   | Expected output                                      | Implemented?       |
| ----------------------------------------- | ------------------------------------------------------------------- | ---------------------------------------------------- | ------------------ |
| TC01-findKing: White king exists on board | Place a king of White color on the board and call `findKing(color)` | Returns an `Optional` containing the king's location | :white_check_mark: |
| TC02-findKing: Black king exists on board | Place a king of Black color on the board and call `findKing(color)` | Returns an `Optional` containing the king's location | :white_check_mark: |
| TC03-findKing: White King does not exist  | Call `findKing(color)` on a board without a king of the White color | Returns `Optional.empty()`                           | :white_check_mark: |
| TC03-findKing-2: BlackKing does not exist | Call `findKing(color)` on a board without a king of the Black color | Returns `Optional.empty()`                           | :white_check_mark: |

### Method under test: `isKingAttacked(Color color)`

| Test case                                       | System under test                                                       | Expected output                               | Implemented?       |
| ----------------------------------------------- | ----------------------------------------------------------------------- | --------------------------------------------- | ------------------ |
| TC01-isKingAttacked: White king is attacked     | Place White king on a square attacked by an opposing pawn or knight     | Returns `true`                                | :white_check_mark: |
| TC02-isKingAttacked: White King is not attacked | Place White king on a square that is not attacked by any opposing piece | Returns `false`                               | :white_check_mark: |
| TC03-isKingAttacked: Black king is attacked     | Place Black king on a square attacked by an opposing pawn or knight     | Returns `true`                                | :white_check_mark: |
| TC04-isKingAttacked: Black King is not attacked | Place Black king on a square that is not attacked by any opposing piece | Returns `false`                               | :white_check_mark: |
| TC05-isKingAttacked: White king does not exist  | Call `isKingAttacked(color)` on a board without a Bhite king            | Returns `false` without throwing an exception | :white_check_mark: |
| TC06-isKingAttacked: Black king does not exist  | Call `isKingAttacked(color)` on a board without a Black king            | Returns `false` without throwing an exception | :white_check_mark: |

### Method under test: `copy()`

| Test case                          | System under test                                                   | Expected output                                                                           | Implemented?       |
| ---------------------------------- | ------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- | ------------------ |
| TC01-copy: Copy of standard board  | Call: `copy()` on a standard board                                  | Returns a copy containing the same piece positions as the original board                  | :white_check_mark: |
| TC02-copy: Copy of empty board     | Call: `copy()` on an empty board                                    | Returns an 8×8 array containing only `null` values                                        | :white_check_mark: |
| TC03-copy: Copy independence       | Call: `copy()` and modify the returned array by applying a move     | Original board remains unchanged                                                          | :white_check_mark: |
| TC04-copy: Copy piece independence | Call: `copy()` and compare pieces in corresponding occupied squares | Copy contains copies of the original pieces rather than references to the original pieces | :white_check_mark: |

### Method under test: `applyMove()`

| Test case                                                   | System under test                                                                                                                                                                | Expected output                                                                  | Implemented?       |
| ----------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------- | ------------------ |
| TC01-applyMove: Apply move on existing piece, normal move   | Call: `applyMove()` on an existing piece on the board                                                                                                                            | Nothing is returned, but the board is updated to reflect the applied move        | :white_check_mark: |
| TC02-applyMove: Apply move on existing piece, invalid move  | Call: `applyMove()` with a move is not legal but in bounds                                                                                                                       | Nothing is returned, but the board is updated to reflect the applied move        | :white_check_mark: |
| TC03-applyMove: Apply move on existing piece, capture piece | Call: `applyMove()` with a move that captures opponent's piece                                                                                                                   | Nothing is returned, but the board is updated to reflect the applied move        | :white_check_mark: |
| TC04-applyMove: Apply move with mismatched moved piece      | Call: `applyMove()` on an existing piece on the board, but the Move's `movedPiece` parameter does not match                                                                      | `IllegalArgumentException` is raised                                             | :white_check_mark: |
| TC05-applyMove: Apply move with mismatched captured piece   | Call: `applyMove()` with a move that captures opponent's piece, but the Move's `capturedPiece` parameter does not match                                                          | `IllegalArgumentException` is raised                                             | :white_check_mark: |
| TC06-applyMove: Apply move on empty square                  | Call: `applyMove()` on an empty square on the board                                                                                                                              | `IllegalStateException` is raised                                                | :white_check_mark: |
| TC07: White kingside castle                                 | White king e1, rook h1; CASTLE e1-g1, h1-f1                                                                                                                                      | Original king at g1 and rook at f1; e1 and h1 empty; unrelated squares unchanged | :white_check_mark: |
| TC08: White en passant                                      | White pawn e5, Black pawn d5; EN_PASSANT e5xd6 with captured location d5                                                                                                         | e5 and d5 empty; original White pawn at d6; unrelated squares unchanged          | :white_check_mark: |
| TC09: White queen                                           | White pawn e7-e8, QUEEN                                                                                                                                                          | e7 empty; White Queen at e8                                                      | :white_check_mark: |
| TC10: White rook                                            | White pawn e7-e8, ROOK                                                                                                                                                           | e7 empty; White Rook at e8                                                       | :white_check_mark: |
| TC11: White bishop                                          | White pawn e7-e8, BISHOP                                                                                                                                                         | e7 empty; White Bishop at e8                                                     | :white_check_mark: |
| TC12: White knight                                          | White pawn e7-e8, KNIGHT                                                                                                                                                         | e7 empty; White Knight at e8                                                     | :white_check_mark: |
| TC13: Black queen                                           | Black pawn e2-e1, QUEEN                                                                                                                                                          | e2 empty; Black Queen at e1                                                      | :white_check_mark: |
| TC14: Black rook                                            | Black pawn e2-e1, ROOK                                                                                                                                                           | e2 empty; Black Rook at e1                                                       | :white_check_mark: |
| TC15: Black bishop                                          | Black pawn e2-e1, BISHOP                                                                                                                                                         | e2 empty; Black Bishop at e1                                                     | :white_check_mark: |
| TC16: Black knight                                          | Black pawn e2-e1, KNIGHT                                                                                                                                                         | e2 empty; Black Knight at e1                                                     | :white_check_mark: |
| TC17: White promotion capture at edge                       | White pawn b7, Black rook a8; b7xa8=N                                                                                                                                            | b7 empty; White Knight at a8; rook removed; unrelated squares unchanged          | :white_check_mark: |
| TC18: Black promotion capture at edge                       | Black pawn g2, White bishop h1; g2xh1=R                                                                                                                                          | g2 empty; Black Rook at h1; bishop removed; unrelated squares unchanged          | :white_check_mark: |
| TC19: Mismatched captured piece                             | White pawn e7, Black rook f8; Move claims captured bishop, promotion KNIGHT                                                                                                      | IllegalArgumentException; all squares unchanged                                  | :white_check_mark: |
| TC20: Mismatched moved piece                                | Board has Black pawn e7; Move claims White pawn e7-e8=Q                                                                                                                          | IllegalArgumentException; all squares unchanged                                  | :white_check_mark: |
| TC21: Missing source                                        | Empty e7; Move claims White pawn e7-e8=Q                                                                                                                                         | IllegalStateException; all squares unchanged                                     | :white_check_mark: |
| TC22: Black en passant                                      | Black pawn d4, White pawn e4; EN_PASSANT d4xe3 with captured location e4                                                                                                         | d4 and e4 empty; original Black pawn at e3; unrelated squares unchanged          | :white_check_mark: |
| TC23: Missing captured location                             | EN_PASSANT with captured pawn but no captured location                                                                                                                           | IllegalArgumentException; all squares unchanged                                  | :white_check_mark: |
| TC24: Occupied destination                                  | EN_PASSANT e5xd6; d6 occupied by a friendly or enemy piece                                                                                                                       | IllegalArgumentException; all squares unchanged                                  | :white_check_mark: |
| TC25: Mismatched captured pawn                              | EN_PASSANT e5xd6; d5 empty or contains a piece different from the declared captured pawn; or declared captured location c5 contains a matching Black pawn instead of adjacent d5 | IllegalArgumentException; all squares unchanged                                  | :white_check_mark: |
| TC26: Friendly captured pawn                                | EN_PASSANT e5xd6; declared and actual pawn at d5 both White                                                                                                                      | IllegalArgumentException; all squares unchanged                                  | :white_check_mark: |

## Task 18: Castling (#84)

**BVA / equivalence partitions:** Four color/side combinations; valid/absent/inconsistent rook metadata; missing,
wrong-type or opposing rook; occupied king or rook destination. Board execution validates move geometry and affected
squares before writing either piece. Historical rights, path occupancy (including b-file), and attacks are GameState
responsibilities. Existing applyMove TC04-TC06 cover the common source validation. TC07 above replaces the obsolete
unsupported-operation expectation.

### Method under test: `applyMove(Move)`

| Test case                         | System under test                                                                                                                                                      | Expected output                                                                                         | Implemented?       |
| --------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------- | ------------------ |
| TC27: White queenside castle      | White king e1, rook a1; CASTLE e1-c1, a1-d1                                                                                                                            | Original king at c1 and rook at d1; e1 and a1 empty; unrelated squares unchanged                        | :white_check_mark: |
| TC28: Black kingside castle       | Black king e8, rook h8; CASTLE e8-g8, h8-f8                                                                                                                            | Original king at g8 and rook at f8; e8 and h8 empty; unrelated squares unchanged                        | :white_check_mark: |
| TC29: Black queenside castle      | Black king e8, rook a8; CASTLE e8-c8, a8-d8                                                                                                                            | Original king at c8 and rook at d8; e8 and a8 empty; unrelated squares unchanged                        | :white_check_mark: |
| TC30: Missing rook metadata       | Valid king endpoints and rook on home square; CASTLE without RookMovement                                                                                              | IllegalArgumentException; complete board unchanged                                                      | :white_check_mark: |
| TC31: Missing rook                | Canonical CASTLE metadata; required rook source empty                                                                                                                  | IllegalArgumentException; complete board unchanged                                                      | :white_check_mark: |
| TC32: Wrong rook type             | Canonical CASTLE metadata; friendly bishop instead of rook at required source                                                                                          | IllegalArgumentException; complete board unchanged                                                      | :white_check_mark: |
| TC33: Wrong rook color            | Canonical CASTLE metadata; opposing rook at required source                                                                                                            | IllegalArgumentException; complete board unchanged                                                      | :white_check_mark: |
| TC34: Occupied king destination   | Otherwise valid CASTLE; friendly or enemy piece on king destination; rook destination empty                                                                            | IllegalArgumentException; complete board unchanged                                                      | :white_check_mark: |
| TC35: Occupied rook destination   | Otherwise valid CASTLE; friendly or enemy piece on rook destination; king destination empty                                                                            | IllegalArgumentException; complete board unchanged                                                      | :white_check_mark: |
| TC36: Malformed castling geometry | Isolate wrong king origin (rank or file), wrong king destination (rank or file), wrong rook source, or wrong rook destination; populate declared sources when possible | IllegalArgumentException; complete board unchanged; overlapping endpoints cannot cause partial mutation | :white_check_mark: |

## Task 19 (#85) — `hasInsufficientMatingMaterial(PieceColor color)`

**Proposed scope, pending approval:** conservative material-only impossibility test for legal orthodox positions, not
full position reachability. True proves no mate under the supported material rules; false means not proven impossible.
Inspect actual pieces and bishop square parity, including promoted pieces. Opposing material can enable cooperative
mate. Do not terminate an in-progress game automatically (Task 20).

| Test case                        | System under test                                                                                                         | Expected output                                             | Implemented?       |
| -------------------------------- | ------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------- | ------------------ |
| TC37: Bare king                  | Candidate side only king; opponent bare king or any nonking material; both colors                                         | true; board unchanged                                       | :white_check_mark: |
| TC38: Single knight without help | Candidate K+N; opponent K or K+Q only (including multiple queens)                                                         | true                                                        | :white_check_mark: |
| TC39: Single knight with help    | Candidate K+N; opponent has pawn, knight, bishop or rook; parameterize each                                               | false                                                       | :white_check_mark: |
| TC40: Two knights                | Candidate K+NN versus K                                                                                                   | false; inability to force mate does not imply impossibility | :white_check_mark: |
| TC41: Single bishop without help | Candidate K+B; opponent K, rook or queen only                                                                             | true                                                        | :white_check_mark: |
| TC42: Bishops on one complex     | One or more candidate bishops; opposing same-complex bishops, optionally R/Q; no pawns or knights                         | true; includes promoted bishops                             | :white_check_mark: |
| TC43: Opposite bishop complexes  | Candidate bishop pair on different complexes, or opposing bishop on other complex                                         | false                                                       | :white_check_mark: |
| TC44: Bishop with pawn or knight | Candidate bishop; any pawn or knight on either side, excluding candidate major/pawn shortcut when isolating bishop branch | false                                                       | :white_check_mark: |
| TC45: Major or pawn              | Candidate owns rook, queen or pawn; parameterize each and both colors                                                     | false                                                       | :white_check_mark: |
| TC46: Mixed minor pieces         | Candidate bishop and knight versus K                                                                                      | false                                                       | :white_check_mark: |

### Method under test: `isSquareAttacked(Location, PieceColor)`

Boundary regression suite: `BoardAttackBoundaryTest`. Each case has exactly one attacking piece.

| Test case                        | System under test                                                | Expected output                                      | Implemented?       |
| -------------------------------- | ---------------------------------------------------------------- | ---------------------------------------------------- | ------------------ |
| TC01-attackBoundary: Row zero    | Bishop, king, knight, queen, or Black pawn attacks from row 0    | Attack detected; removing attacker clears the attack | :white_check_mark: |
| TC02-attackBoundary: Column zero | Bishop, king, knight, queen, or White pawn attacks from column 0 | Attack detected; removing attacker clears the attack | :white_check_mark: |
