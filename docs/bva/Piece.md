# BVA Analysis for Piece

## Method: `equals()`

| Test case                      | System under test                                                 | Expected output | Implemented?       |
|--------------------------------|-------------------------------------------------------------------|-----------------|--------------------|
| TC1: Type inequality           | Call `equals()` on pieces of different types                      | Returns false   | :white_check_mark: |
| TC2: Color inequality          | Call `equals()` on pieces of different color                      | Returns false   | :white_check_mark: |
| TC3: Type and color equality   | Call `equals()` on pieces with matching color and type            | Returns true    | :white_check_mark: |
| TC4: Same class, type mismatch | Set one Pawn's type to ROOK by reflection, then call `equals()`   | Returns false   | :white_check_mark: |