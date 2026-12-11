# BVA Analysis for Piece

### Method under test: `Piece(PieceType, PieceColor)`, `getType()`, `getColor()`, `equals(Object)`, `hashCode()`, `toString()`

| Test case                   | System under test                                                                           | Expected output                                                                               | Implemented?       |
| --------------------------- | ------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------- | ------------------ |
| TC01: Equality partitions   | Same pawn, equal pawn, different color, different concrete class, null and unrelated object | Equality depends on class, type and color; equal hashes; getters and string retain type/color | :white_check_mark: |
| TC02: Extensible piece type | Two instances of a single test subclass with distinct types and same color                  | Unequal even though concrete class and color match                                            | :white_check_mark: |

Concrete movement and copying are covered in the Pawn, Knight, Bishop, Rook, Queen and King BVA documents.

### Abstract methods

`makeCopy()` and `getPseudoLegalDestinations(Board, Location)` have no base-class implementation. The concrete-piece BVA documents specify the movement partitions and copy behavior; the standard-board copy test exercises all six concrete types in both colors.
