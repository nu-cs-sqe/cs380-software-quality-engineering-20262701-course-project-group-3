# BVA Analysis for Move

# Author: Sebastian Pacheco, Larry Ling

**Scope:** Move representation, move types, optional capture and promotion metadata, and validation of incompatible
states. See the Task 16 section below for promotion-rank validation and resulting-piece semantics. Actual board
execution is covered in Board.md; castling and en passant execution remain separate features.

### Method under test: `MoveType.values()`

| Test case                  | System under test         | Expected output                           | Implemented?       |
| -------------------------- | ------------------------- | ----------------------------------------- | ------------------ |
| TC01: Supported move types | Call: `MoveType.values()` | Contains `NORMAL`, `CASTLE`, `EN_PASSANT` | :white_check_mark: |

### Method under test: `Move(...)` and `getMoveType()`

| Test case             | System under test                                                 | Expected output               | Implemented?       |
| --------------------- | ----------------------------------------------------------------- | ----------------------------- | ------------------ |
| TC02: Normal move     | Construct a move with `MoveType.NORMAL`; call `getMoveType()`     | Returns `MoveType.NORMAL`     | :white_check_mark: |
| TC03: Castling move   | Construct a move with `MoveType.CASTLE`; call `getMoveType()`     | Returns `MoveType.CASTLE`     | :white_check_mark: |
| TC04: En passant move | Construct a move with `MoveType.EN_PASSANT`; call `getMoveType()` | Returns `MoveType.EN_PASSANT` | :white_check_mark: |

### Method under test: `getCapturedPiece()`

| Test case               | System under test                                                    | Expected output                                  | Implemented?       |
| ----------------------- | -------------------------------------------------------------------- | ------------------------------------------------ | ------------------ |
| TC05: No captured piece | Normal move without capture; call `getCapturedPiece()`               | Returns `Optional.empty()`                       | :white_check_mark: |
| TC06: Captured piece    | Normal move capturing an opponent's piece; call `getCapturedPiece()` | Returns `Optional` containing the captured piece | :white_check_mark: |

### Method under test: `getPromotion()`

| Test case             | System under test                                 | Expected output                                 | Implemented?       |
| --------------------- | ------------------------------------------------- | ----------------------------------------------- | ------------------ |
| TC07: No promotion    | Normal move without promotion; call `promotion()` | Returns `Optional.empty()`                      | :white_check_mark: |
| TC08: Valid promotion | Pawn move promoting to Queen; call `promotion()`  | Returns `Optional` containing `PieceType.QUEEN` | :white_check_mark: |

### Method under test: `Move(...)`

| Test case                            | System under test                                         | Expected output                   | Implemented?       |
| ------------------------------------ | --------------------------------------------------------- | --------------------------------- | ------------------ |
| TC09: Invalid piece promotion        | Construct a King move with promotion to Queen             | Throws `IllegalArgumentException` | :white_check_mark: |
| TC10: Invalid promotion target       | Construct a Pawn move promoting to King                   | Throws `IllegalArgumentException` | :white_check_mark: |
| TC11: Invalid castling promotion     | Construct a castling move with promotion                  | Throws `IllegalArgumentException` | :white_check_mark: |
| TC12: Invalid castling capture       | Construct a castling move with a captured piece           | Throws `IllegalArgumentException` | :white_check_mark: |
| TC13: Invalid en passant capture     | Construct an en passant move without a captured pawn      | Throws `IllegalArgumentException` | :white_check_mark: |
| TC14: En passant captures non-pawn   | Construct an en passant move capturing a Knight           | Throws `IllegalArgumentException` | :white_check_mark: |
| TC15: En passant with non-pawn mover | Construct an en passant move with a King capturing a Pawn | Throws `IllegalArgumentException` | :white_check_mark: |
| TC16: Castling with non-King mover   | Construct a castling move using a Rook                    | Throws `IllegalArgumentException` | :white_check_mark: |
| TC17: En passant with promotion      | Construct an en passant move with Pawn promotion to Queen | Throws `IllegalArgumentException` | :white_check_mark: |
| TC18: Null move type                 | Construct a move with `moveType = null`                   | Throws `IllegalArgumentException` | :white_check_mark: |
| TC19: Pawn promotes to Pawn          | Construct a Pawn move promoting to another Pawn           | Throws `IllegalArgumentException` | :white_check_mark: |
| TC22: Null From Location             | Construct a move with null reference                      | Throws `IllegalArgumentException` | :white_check_mark: |
| TC24: Null To Location               | Construct a move with null reference                      | Throws `IllegalArgumentException` | :white_check_mark: |
| TC57: Null moved piece               | Construct a piece with null reference                     | Throws `IllegalArgumentException` | :white_check_mark: |

### Method under test: `getRookMovement()`

| Test case                    | System under test                                   | Expected output                      | Implemented?       |
| ---------------------------- | --------------------------------------------------- | ------------------------------------ | ------------------ |
| TC20: Castling Rook movement | Construct a castling move; call `getRookMovement()` | Returns the Rook's from/to locations | :white_check_mark: |

### Method under test: `getCapturedLocation()`

| Test case                          | System under test                                          | Expected output                             | Implemented?       |
| ---------------------------------- | ---------------------------------------------------------- | ------------------------------------------- | ------------------ |
| TC21: En passant captured location | Construct an en passant move; call `getCapturedLocation()` | Returns the captured Pawn's actual location | :white_check_mark: |

### Method under test: `getFrom()`

| Test case                 | System under test                                           | Expected output             | Implemented?       |
| ------------------------- | ----------------------------------------------------------- | --------------------------- | ------------------ |
| TC58: Valid From Location | Construct a move with valid from location; call `getFrom()` | Return Move's from location | :white_check_mark: |

### Method under test: `getTo()`

| Test case               | System under test                                       | Expected output           | Implemented?       |
| ----------------------- | ------------------------------------------------------- | ------------------------- | ------------------ |
| TC23: Valid To Location | Construct a move with valid to location; call `getTo()` | Return Move's to location | :white_check_mark: |

### Method under test: `getMovedPiece()`

| Test case          | System under test                                            | Expected output       | Implemented?       |
| ------------------ | ------------------------------------------------------------ | --------------------- | ------------------ |
| TC25: Moved Pawn   | Construct a move with `Piece.PAWN;` call `getMovedPiece()`   | Return `Piece.PAWN`   | :white_check_mark: |
| TC26: Moved Rook   | Construct a move with `Piece.ROOK;` call `getMovedPiece()`   | Return `Piece.ROOK`   | :white_check_mark: |
| TC27: Moved Knight | Construct a move with `Piece.KNIGHT;` call `getMovedPiece()` | Return `Piece.KNIGHT` | :white_check_mark: |
| TC28: Moved Bishop | Construct a move with `Piece.BISHOP;` call `getMovedPiece()` | Return `Piece.BISHOP` | :white_check_mark: |
| TC29: Moved Queen  | Construct a move with `Piece.QUEEN;` call `getMovedPiece()`  | Return `Piece.QUEEN`  | :white_check_mark: |
| TC30: Moved King   | Construct a move with `Piece.KING;` call `getMovedPiece()`   | Return `Piece.KING`   | :white_check_mark: |

### Method under test: `equals()`

| Test case                        | System under test                                       | Expected output             | Implemented?       |
| -------------------------------- | ------------------------------------------------------- | --------------------------- | ------------------ |
| TC31: Two Normal Moves           | Construct two normal moves with identical fields        | Moves asserted as equal     | :white_check_mark: |
| TC32: Two Promotion Moves        | Construct two promotion moves with identical fields     | Moves asserted as equal     | :white_check_mark: |
| TC33: Two Castling Moves         | Construct two castling moves with identical fields      | Moves asserted as equal     | :white_check_mark: |
| TC34: Two En Passant Moves       | Construct two En Passant moves with identical fields    | Moves asserted as equal     | :white_check_mark: |
| TC35: Two different Normal Moves | Construct two moves, differing in From and To locations | Moves asserted as not equal | :white_check_mark: |

### Method under test: `toString()`

| Test case         | System under test     | Expected output                   | Implemented?       |
| ----------------- | --------------------- | --------------------------------- | ------------------ |
| TC36: Null Fields | Construct normal move | Prints correctly formatted string | :white_check_mark: |

### Method under test: `hashCode()`

| Test case              | System under test                                       | Expected output                  | Implemented?       |
| ---------------------- | ------------------------------------------------------- | -------------------------------- | ------------------ |
| TC37: Identical fields | Construct two normal moves with identical fields        | Hash Codes asserted as equal     | :white_check_mark: |
| TC38: Different fields | Construct two moves, differing in From and To locations | Hash Codes asserted as not equal | :white_check_mark: |

# Sebastian Pacheco

**Task:** Task 16: Pawn Promotion (#82)

**Scope:** Promotion metadata, rank boundaries, resulting piece, and notation. Existing TC09, TC10, TC11, TC17 and TC19
cover disallowed mover/target/special-move combinations.

**Equivalence partitions:** White/Black; final rank (0/7), adjacent nonfinal rank (1/6), opposite back rank (7/0);
choice in {QUEEN, ROOK, BISHOP, KNIGHT}, null, PAWN, KING; pawn/non-pawn; quiet/capture. The Move constructor checks
promotion invariants, not general movement geometry.

### Method under test: `Move(...)`

| Test case                                      | System under test                        | Expected output                     | Implemented?       |
| ---------------------------------------------- | ---------------------------------------- | ----------------------------------- | ------------------ |
| TC39: White adjacent nonfinal rank with choice | White pawn e6-e7=Q (row 1)               | IllegalArgumentException            | :white_check_mark: |
| TC40: Black adjacent nonfinal rank with choice | Black pawn e3-e2=Q (row 6)               | IllegalArgumentException            | :white_check_mark: |
| TC41: White opposite back rank                 | White pawn e2-e1=Q (row 7)               | IllegalArgumentException            | :white_check_mark: |
| TC42: Black opposite back rank                 | Black pawn e7-e8=Q (row 0)               | IllegalArgumentException            | :white_check_mark: |
| TC43: White final rank without choice          | White pawn e7-e8, promotion null         | IllegalArgumentException            | :white_check_mark: |
| TC44: Black final rank without choice          | Black pawn e2-e1, promotion null         | IllegalArgumentException            | :white_check_mark: |
| TC45: Adjacent ranks without choice            | White e6-e7; Black e3-e2; null promotion | Both ordinary Move objects accepted | :white_check_mark: |
| TC46: Non-pawn on final rank                   | White rook e7-e8, promotion null         | Accepted; promotion remains empty   | :white_check_mark: |

### Method under test: `getResultingPiece()` (proposed)

| Test case                          | System under test                                      | Expected output                                                               | Implemented?       |
| ---------------------------------- | ------------------------------------------------------ | ----------------------------------------------------------------------------- | ------------------ |
| TC47: Normal move                  | Move without promotion                                 | Original moved piece returned                                                 | :white_check_mark: |
| TC48: Promotion piece construction | Valid promotion for each of four types and both colors | Correct concrete class and original color; getMovedPiece() still returns pawn | :white_check_mark: |

### Method under test: `toAlgebraicNotation()`

| Test case                              | System under test                  | Expected output     | Implemented?       |
| -------------------------------------- | ---------------------------------- | ------------------- | ------------------ |
| TC49: Quiet promotion                  | White e7-e8=Q; selected QUEEN      | e7-e8=Q             | :white_check_mark: |
| TC50: Capture promotion                | White e7xf8=N; captured Black rook | e7xf8=N             | :white_check_mark: |
| TC51: Other choices and Black notation | Black e2-e1=R and e2xf1=B          | e2-e1=R and e2xf1=B | :white_check_mark: |

## Task 18: Castling (#84)

**BVA / equivalence partitions:** Kingside versus queenside notation for both colors; equal and unequal rook metadata.
Existing constructor validation for king, capture and promotion remains unchanged; Board validates required rook
metadata and geometry on application.

### Methods under test: `toAlgebraicNotation()`, `equals()`, `hashCode()`

| Test case                                  | System under test                                                                                                                                         | Expected output                                                                                      | Implemented?       |
| ------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- | ------------------ |
| TC52: Castling notation                    | Construct valid CASTLE metadata for all four color/side combinations                                                                                      | Kingside O-O; queenside O-O-O; notation independent of color                                         | :white_check_mark: |
| TC53: Castling move equality with metadata | Compare otherwise identical CASTLE moves with equivalent independently constructed RookMovement, different rook source or destination, or absent metadata | Equivalent moves equal with equal hash codes; differing or missing rook metadata makes moves unequal | :white_check_mark: |

## Final maintenance — value semantics

### Method under test: `equals(Object)`, `toAlgebraicNotation()`, `Move(...)`

| Test case                                  | System under test                                                                                                                                                            | Expected output                                              | Implemented?       |
| ------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------ | ------------------ |
| TC54: Equality field partitions            | Same instance, distinct equal move, null, unrelated type and one changed field at a time: from, to, mover, capture, promotion, move type, rook metadata and capture location | Only identical fields compare equal; symmetric results       | :white_check_mark: |
| TC55: King notation                        | White king e1-f1 in normal move                                                                                                                                              | `Ke1-f1`                                                     | :white_check_mark: |
| TC56: En passant with final-rank promotion | White pawn moves to row 0 with valid choice and captured pawn, move type EN_PASSANT                                                                                          | Reject combination specifically as en passant with promotion | :white_check_mark: |

### Method under test: `toAlgebraicNotation()`

Regression suite: `MoveNotationBoundaryTest`. This tests the value object only; the game never permits this castle.

| Test case                                                  | System under test                                                  | Expected output                                                           | Implemented?       |
| ---------------------------------------------------------- | ------------------------------------------------------------------ | ------------------------------------------------------------------------- | ------------------ |
| TC01-castleNotationBoundary: Equal source/destination file | Synthetic CASTLE metadata with equal files; not a legal board move | Existing notation fallback is O-O-O; Board still rejects illegal geometry | :white_check_mark: |

### Method under test: `requiresPromotion(Piece, Location)` (via constructor validation)

| Test case                                     | System under test                                           | Expected output                       | Implemented?                                                                                              |
| --------------------------------------------- | ----------------------------------------------------------- | ------------------------------------- | --------------------------------------------------------------------------------------------------------- |
| TC-promotion-required-white: White final rank | White pawn reaches row 0 without promotion                  | Constructor rejects missing promotion | :white_check_mark: — `MoveTest.constructor_WhiteFinalRankWithoutPromotion_ThrowsIllegalArgumentException` |
| TC-promotion-required-black: Black final rank | Black pawn reaches row 7 without promotion                  | Constructor rejects missing promotion | :white_check_mark: — `MoveTest.constructor_BlackFinalRankWithoutPromotion_ThrowsIllegalArgumentException` |
| TC-promotion-not-required: Adjacent rank      | Pawn moves to adjacent non-promotion rank without promotion | Construction succeeds                 | :white_check_mark: — `MoveTest.constructor_AdjacentRanksWithoutPromotion_AcceptsMove`                     |
| TC-promotion-non-pawn: Non-pawn final rank    | Non-pawn reaches final rank without promotion               | Construction succeeds                 | :white_check_mark: — `MoveTest.constructor_NonPawnReachesFinalRank_AcceptsMove`                           |
