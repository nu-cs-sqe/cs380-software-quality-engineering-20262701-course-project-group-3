# BVA Analysis for Pawn

# Author: Sebastian Pacheco

**Scope:** Pawn pseudo-legal destination generation
for [Issue #38](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/38),
part
of [User Story #36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/36).
The method returns all destinations allowed by pawn movement and occupancy rules without changing the board. King-safety
checks, en passant, promotion execution, applying moves, turn changes, and GUI updates are outside this issue.

**Board conventions:** The source pawn is placed at `from` on `Board.emptyBoard()` unless a standard board is specified.
Every unmentioned square is empty. `Location(x, y)` means `(row, column)`; `getX()` returns the row and `getY()` returns
the column. For example, `e2 = new Location(6, 4)` and `e7 = new Location(1, 4)`. `W`/`B` identify the subject pawn's
color; `F` is a friendly piece and `E` is an enemy piece. Expected destinations in `{}` are **exact unordered coordinate
sets**, not Java `Set<Location>` equality assertions, since `Location` does not implement value-based `equals()`/
`hashCode()`.

**Pawn movement rules:**

| Pawn color | Forward row change | Starting row | First advance                  | Starting-row second advance                        |
|------------|--------------------|--------------|--------------------------------|----------------------------------------------------|
| White      | -1                 | 6 (rank 2)   | One empty square toward rank 8 | Two squares only if both forward squares are empty |
| Black      | +1                 | 1 (rank 7)   | One empty square toward rank 1 | Two squares only if both forward squares are empty |

A diagonal is included only when it is on the board and contains an enemy piece. The result must be non-null, have no
duplicate coordinates, and leave the board unchanged. Invalid/null inputs and a source square that does not contain the
receiver pawn are **not specified** by Issue #38; exception behavior must be agreed upon before adding tests for them.
Each generated list must be asserted as an exact coordinate set (including its size), independent of order. `:x:` marks
an unwritten test; replace it with `:white_check_mark:` only when that test passes.

### Method under test: `getPseudoLegalDestinations(Board board, Location from)`

| Test case                                       | System under test                                                                                                             | Expected output                                                                                                                                          | Implemented?       |
|-------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------|
| TC01: White one-square advance                  | Empty board; W pawn at e4; call from e4                                                                                       | Exactly `{e5}`; no backward or double advance                                                                                                            | :white_check_mark: |
| TC02: Black one-square advance                  | Empty board; B pawn at e5; call from e5                                                                                       | Exactly `{e4}`; no backward or double advance                                                                                                            | :white_check_mark: |
| TC03: White starting double advance             | Empty board; W pawn at e2; e3 and e4 empty                                                                                    | Exactly `{e3, e4}`                                                                                                                                       | :white_check_mark: |
| TC04: Black starting double advance             | Empty board; B pawn at e7; e6 and e5 empty                                                                                    | Exactly `{e6, e5}`                                                                                                                                       | :white_check_mark: |
| TC05: White past starting row                   | Empty board; W pawn at e3                                                                                                     | Exactly `{e4}`; e5 excluded                                                                                                                              | :white_check_mark: |
| TC06: Black past starting row                   | Empty board; B pawn at e6                                                                                                     | Exactly `{e5}`; e4 excluded                                                                                                                              | :white_check_mark: |
| TC07: White first square blocked by friendly    | W pawn at e2; F knight at e3; e4 empty                                                                                        | Empty set `{}`; cannot enter e3 or jump to e4                                                                                                            | :white_check_mark: |
| TC08: White second square blocked by enemy      | W pawn at e2; E rook at e4; e3 empty                                                                                          | Exactly `{e3}`; cannot enter e4                                                                                                                          | :white_check_mark: |
| TC09: Black first square blocked by enemy       | B pawn at e7; E knight at e6; e5 empty                                                                                        | Empty set `{}`; cannot enter e6 or jump to e5                                                                                                            | :white_check_mark: |
| TC10: Black second square blocked by friendly   | B pawn at e7; F rook at e5; e6 empty                                                                                          | Exactly `{e6}`; cannot enter e5                                                                                                                          | :white_check_mark: |
| TC11: White captures left, not friendly right   | W pawn at e4; E knight at d5; F bishop at f5; e5 empty                                                                        | Exactly `{d5, e5}`                                                                                                                                       | :white_check_mark: |
| TC12: White captures right, not friendly left   | W pawn at e4; F knight at d5; E bishop at f5; e5 empty                                                                        | Exactly `{e5, f5}`                                                                                                                                       | :white_check_mark: |
| TC13: White captures on both diagonals          | W pawn at e4; E knight at d5; E bishop at f5; e5 empty                                                                        | Exactly `{d5, e5, f5}`                                                                                                                                   | :white_check_mark: |
| TC14: Black captures left, not friendly right   | B pawn at e5; E knight at d4; F bishop at f4; e4 empty                                                                        | Exactly `{d4, e4}`                                                                                                                                       | :white_check_mark: |
| TC15: Black captures right, not friendly left   | B pawn at e5; F knight at d4; E bishop at f4; e4 empty                                                                        | Exactly `{e4, f4}`                                                                                                                                       | :white_check_mark: |
| TC16: Forward blocked but both captures allowed | B pawn at e5; E rook at e4; E knight at d4; E bishop at f4                                                                    | Exactly `{d4, f4}`; no forward advance                                                                                                                   | :white_check_mark: |
| TC17: White maximum destinations                | W pawn at e2; E knight at d3; E bishop at f3; e3/e4 empty                                                                     | Exactly `{d3, e3, e4, f3}` (4 destinations)                                                                                                              | :white_check_mark: |
| TC18: Black maximum destinations                | B pawn at e7; E knight at d6; E bishop at f6; e6/e5 empty                                                                     | Exactly `{d6, e6, e5, f6}` (4 destinations)                                                                                                              | :white_check_mark: |
| TC19: White left file edge                      | W pawn at a4; E knight at b5; a5 empty                                                                                        | Exactly `{a5, b5}`; no off-board diagonal                                                                                                                | :white_check_mark: |
| TC20: White right file edge                     | W pawn at h4; E knight at g5; h5 empty                                                                                        | Exactly `{g5, h5}`; no off-board diagonal                                                                                                                | :white_check_mark: |
| TC21: Black left file edge                      | B pawn at a5; E knight at b4; a4 empty                                                                                        | Exactly `{a4, b4}`; no off-board diagonal                                                                                                                | :white_check_mark: |
| TC22: Black right file edge                     | B pawn at h5; E knight at g4; h4 empty                                                                                        | Exactly `{g4, h4}`; no off-board diagonal                                                                                                                | :white_check_mark: |
| TC23: White reaches promotion rank              | Empty board; W pawn at a7                                                                                                     | Exactly `{a8}`; no promotion executed                                                                                                                    | :white_check_mark: |
| TC24: Black reaches promotion rank              | Empty board; B pawn at h2                                                                                                     | Exactly `{h1}`; no promotion executed                                                                                                                    | :white_check_mark: |
| TC25: White pawn already on final row           | Empty board; W pawn at a8 (synthetic board state)                                                                             | Empty set `{}`; no row -1 access                                                                                                                         | :white_check_mark: |
| TC26: Black pawn already on final row           | Empty board; B pawn at h1 (synthetic board state)                                                                             | Empty set `{}`; no row 8 access                                                                                                                          | :white_check_mark: |
| TC27: White cannot move backward or sideways    | W pawn at e4; E pieces at d3, e3, f3, d4, f4; e5 empty                                                                        | Exactly `{e5}`                                                                                                                                           | :white_check_mark: |
| TC28: Black cannot move backward or sideways    | B pawn at e5; E pieces at d6, e6, f6, d5, f5; e4 empty                                                                        | Exactly `{e4}`                                                                                                                                           | :white_check_mark: |
| TC29: Standard starting board                   | `new Board()`; generate destinations separately for all 8 W pawns (row 6) and all 8 B pawns (row 1)                           | Each W pawn at `(6,c)` returns `{(5,c),(4,c)}`; each B pawn at `(1,c)` returns `{(2,c),(3,c)}` for `c=0..7`; 32 total pawn destinations; board unchanged | :white_check_mark: |
| TC30: Generation does not modify board          | W pawn at e4; E knight d5; F bishop f5; E rook e5; F rook a1; record all 64 original piece references; invoke generator twice | Both calls return exactly `{d5}`; all original board references remain identical; pawn color/type unchanged                                              | :white_check_mark: |

### Method under test: `Pawn(PieceColor color)`, `getColor()`, and `getType()`

| Test case                       | System under test                                                      | Expected output                          | Implemented?       |
|---------------------------------|------------------------------------------------------------------------|------------------------------------------|--------------------|
| TC31: White pawn initialization | Call: `new Pawn(PieceColor.WHITE)`; query `getColor()` and `getType()` | Returns `WHITE` and `PAWN`, respectively | :white_check_mark: |
| TC32: Black pawn initialization | Call: `new Pawn(PieceColor.BLACK)`; query `getColor()` and `getType()` | Returns `BLACK` and `PAWN`, respectively | :white_check_mark: |

### Method under test: `makeCopy()`

| Test case             | System under test                       | Expected output                                                              | Implemented?       |
|-----------------------|-----------------------------------------|------------------------------------------------------------------------------|--------------------|
| TC33: Copy White pawn | Create `Pawn(WHITE)`; call `makeCopy()` | Distinct `Pawn` instance with type `PAWN`, color `WHITE`; original unchanged | :white_check_mark: |
| TC34: Copy Black pawn | Create `Pawn(BLACK)`; call `makeCopy()` | Distinct `Pawn` instance with type `PAWN`, color `BLACK`; original unchanged | :white_check_mark: |
