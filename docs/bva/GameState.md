# BVA Analysis for GameState

# Author: Sebastian Pacheco, Raymond Gu, Larry Ling

**Scope:** GameState initialization, player naming, and initial game state. Turn switching, move recording, captures,
and game completion will be implemented in later features.

### Method under test: `GameState(String whitePlayerName, String blackPlayerName)` and `getActivePlayerName()`

| Test case                              | System under test                                             | Expected output                           | Implemented?       |
| -------------------------------------- | ------------------------------------------------------------- | ----------------------------------------- | ------------------ |
| TC01-GameState: Minimum nonempty names | `new GameState("A", "B")`; call `getActivePlayerName()`       | Returns `"A"` (White moves first)         | :white_check_mark: |
| TC02-GameState: Typical player names   | `new GameState("Alice", "Bob")`; call `getActivePlayerName()` | Returns `"Alice"`                         | :white_check_mark: |
| TC03-GameState: Reversed player names  | `new GameState("Bob", "Alice")`; call `getActivePlayerName()` | Returns `"Bob"` (first argument is White) | :white_check_mark: |

### Initial state verification

These cases concern initialization mentioned by the instructor. They should be tested through observable behavior when
the corresponding public functionality becomes available.

| Test case                                                | System under test      | Expected output                                          | Implemented?       |
| -------------------------------------------------------- | ---------------------- | -------------------------------------------------------- | ------------------ |
| TC04-Initial-state-verification: Initial status          | Create a new GameState | Status is `IN_PROGRESS`                                  | :white_check_mark: |
| TC05-Initial-state-verification: Initial move history    | Create a new GameState | Move history is empty                                    | :white_check_mark: |
| TC06-Initial-state-verification: Initial captured pieces | Create a new GameState | White and Black have zero captures for every `PieceType` | :white_check_mark: |

### Method under test: `leavesKingAttacked(Board board, Color mover, Move move)`

| Test case                                                  | System under test                                                                                      | Expected output                                                            | Implemented?       |
| ---------------------------------------------------------- | ------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------- | ------------------ |
| TC01-leavesKingAttacked: Move leaves king attacked         | Simulate a move that exposes the mover's king to an opposing pawn or knight                            | Returns `true` because the mover's king is attacked after the move         | :white_check_mark: |
| TC02-leavesKingAttacked: Move does not leave king attacked | Simulate a move that does not leave the mover's king attacked                                          | Returns `false`                                                            | :white_check_mark: |
| TC03-leavesKingAttacked: Original board remains unchanged  | Capture a snapshot of the board, call `leavesKingAttacked()`, and compare the original board afterward | The original board remains unchanged because the move is applied to a copy | :white_check_mark: |

### Method under test: `filterLegal(Board board, Color mover, List<Move> candidates)`

| Test case                                                | System under test                                                                                   | Expected output                                                                         | Implemented?       |
| -------------------------------------------------------- | --------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------- | ------------------ |
| TC01-filterLegal: Filter a single illegal move           | Provide a candidate list containing one move that leaves the mover's king attacked                  | Returns an empty list because the move is illegal                                       | :white_check_mark: |
| TC02-filterLegal: Filter multiple candidate moves        | Provide a candidate list containing both legal and illegal moves                                    | Returns a new list containing only the legal moves                                      | :white_check_mark: |
| TC03-filterLegal: No candidate moves leave king attacked | Provide a candidate list containing only legal moves                                                | Returns all candidate moves                                                             | :white_check_mark: |
| TC04-filterLegal: Starting position legal moves          | Call `filterLegal()` with all pseudo-legal moves for White from the standard starting position      | Returns all 20 legal moves                                                              | :white_check_mark: |
| TC05-filterLegal: Original board remains unchanged       | Capture a snapshot of the board, call `filterLegal()`, and compare the board afterward              | The original board's piece positions remain unchanged                                   | :white_check_mark: |
| TC06-filterLegal: Candidate list remains unchanged       | Capture a copy of the candidate list, call `filterLegal()`, and compare the original list afterward | The original candidate list remains unchanged, and the returned list is a separate list | :white_check_mark: |

### Method under test: `createMove()`

| Test case                                     | System under test                                           | Expected output                                                                                     | Implemented?       |
| --------------------------------------------- | ----------------------------------------------------------- | --------------------------------------------------------------------------------------------------- | ------------------ |
| TC01-createMove: Valid `from` and `to` inputs | Call: `createMove()` with valid locations                   | new Normal `Move` object is returned, `Move.getFrom()` and `Move.getTo()` return the same locations | :white_check_mark: |
| TC02-createMove: Capture piece                | Call: `createMove()` where `to` points to opponent piece    | new Normal `Move` object is returned, `Move.capturedPiece()` returns opponent piece                 | :white_check_mark: |
| TC03-createMove: Null `from` input            | Call: `createMove()` with null `from` location              | `IllegalArgumentException` is raised                                                                | :white_check_mark: |
| TC04-createMove: Null `to` input              | Call: `createMove()` with null `to` location                | `IllegalArgumentException` is raised                                                                | :white_check_mark: |
| TC05-createMove: Empty square                 | Call: `createMove()` where `from` points to an empty square | `IllegalArgumentException` is raised                                                                | :white_check_mark: |
| TC06-createMove: Equal moves                  | Two calls to `createMove()` with same inputs,               | returned `Move`'s should be equal                                                                   | :white_check_mark: |

### Method under test: `hasLegalMove(Board board, Color color)`

| Test case                                                     | System under test                                                                                                    | Expected output                                                           | Implemented?       |
| ------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------- | ------------------ |
| TC01-hasLegalMove: White has legal moves at starting position | Call `hasLegalMove(WHITE)` on a standard starting board                                                              | Returns `true` because White has legal moves                              | :white_check_mark: |
| TC02-hasLegalMove: Black has legal moves at starting position | Call `hasLegalMove(BLACK)` on a standard starting board                                                              | Returns `true` because Black has legal moves                              | :white_check_mark: |
| TC03-hasLegalMove: Checkmate position has no legal moves      | Set up a hand-built checkmate position and call `hasLegalMove()` for the checkmated color                            | Returns `false` because the king is in check and no legal moves exist     | :white_check_mark: |
| TC04-hasLegalMove: Stalemate position has no legal moves      | Set up a hand-built stalemate position and call `hasLegalMove()` for the side to move                                | Returns `false` because no legal moves exist and the king is not in check | :white_check_mark: |
| TC05-hasLegalMove: King is in check but has a legal move      | Set up a position where the king is in check but can legally escape or resolve the check, then call `hasLegalMove()` | Returns `true` because at least one legal move exists                     | :white_check_mark: |

### Method under test: `evaluatePosition(Board board)`

| Test case                                                           | System under test                                                                                                        | Expected output                                                                                         | Implemented?       |
| ------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------- | ------------------ |
| TC01-evaluatePosition: Starting position is in progress             | Call `evaluatePosition()` on a standard starting position                                                                | Status is set to `IN_PROGRESS` because the side to move is not in check and has legal moves             | :white_check_mark: |
| TC02-evaluatePosition: Position results in checkmate                | Set up a checkmate position and call `evaluatePosition()`                                                                | Status is set to `CHECKMATE` because the side to move is in check and has no legal moves                | :white_check_mark: |
| TC03-evaluatePosition: Position results in stalemate                | Set up a stalemate position and call `evaluatePosition()`                                                                | Status is set to `STALEMATE` because the side to move is not in check and has no legal moves            | :white_check_mark: |
| TC04-evaluatePosition: King is in check but has legal moves         | Set up a position where the side to move is in check but has at least one legal move, then call `evaluatePosition()`     | Status is set to `IN_PROGRESS` because at least one legal response exists                               | :white_check_mark: |
| TC05-evaluatePosition: Position is not in check and has legal moves | Set up a position where the side to move is not in check and has at least one legal move, then call `evaluatePosition()` | Status is set to `IN_PROGRESS`                                                                          | :white_check_mark: |
| TC06-evaluatePosition: Check status is derived from the board       | Use a position with sufficient material; evaluate before and after placing the checking queen                            | The method detects check using `isKingAttacked()` rather than relying on a separately stored check flag | :white_check_mark: |

### Method under test: `makeMove()`

| Test case                                                     | System under test                                                                   | Expected output                                                                              | Implemented?       |
| ------------------------------------------------------------- | ----------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- | ------------------ |
| TC01-makeMove: No piece at `from` Location                    | Call: `makeMove()` where `from` points to an empty square                           | New `NO_PIECE` `MoveResult` object is returned, move not applied, game state unchanged       | :white_check_mark: |
| TC02-makeMove: `from` Location points to opponent piece       | Call: `makeMove()` where `from` points to a square occupied by an opponent          | New `NOT_YOUR_PIECE` `MoveResult` object is returned, move not applied, game state unchanged | :white_check_mark: |
| TC03-makeMove: `to` Location points to an invalid destination | Call: `makeMove()` where `to` points to a square impossible to reach                | New `ILLEGAL_MOVE` `MoveResult` object is returned, move not applied, game state unchanged   | :white_check_mark: |
| TC04-makeMove: `to` Location leaves ally King attacked        | Call: `makeMove()` where move to `to` leaves the King attacked                      | New `ILLEGAL_MOVE` `MoveResult` object is returned, move not applied, game state unchanged   | :white_check_mark: |
| TC05-makeMove: Game already finished                          | Call: `makeMove()` when the game is already completed                               | New `GAME_OVER` `MoveResult` object is returned, move not applied, game state unchanged      | :white_check_mark: |
| TC05-makeMove-2: Valid move made                              | Call: `makeMove()` with valid inputs and game state                                 | New `SUCCESS` `MoveResult` object is returned, move applied, game state changes accordingly  | :white_check_mark: |
| TC05-makeMove-3: Valid move made, piece captured              | Call: `makeMove()` with valid inputs and game state, opponent piece located at `to` | New `SUCCESS` `MoveResult` object is returned, move applied, game state changes accordingly  | :white_check_mark: |

# Sebastian Pacheco

**Scope:** Initialize, expose, and update the en passant target, halfmove clock, and fullmove number after a successful
move. The bookkeeping update must run after `Board.applyMove()` and before switching the active player. A rejected move
must preserve all three values. Castling rights must not be modified. Actual en passant and castling execution,
draw-rule enforcement, position evaluation, and player countdown clocks are outside this scope.

**Board conventions:** `new Board(true)` creates a standard starting board; `new Board(false)` creates an empty board.
Custom boards contain only the pieces explicitly listed, including both kings. `Location(row, col)` uses zero-based
coordinates, with row 0 at rank 8 and column 0 at file a. For example, e2 = `(6, 4)`, e3 = `(5, 4)`, e7 = `(1, 4)`, and
e6 = `(2, 4)`. W/B denote White/Black. Each test starts with a fresh `GameState("White", "Black")` and an independent
board unless no board is needed. Moves listed as setup are successful calls to `makeMove()` in chronological order;
assert `SUCCESS` for every setup move before checking the target behavior.

**Bookkeeping rules and equivalence partitions:**

| State             | Input or boundary                                                                                          | Expected output                                                        |
| ----------------- | ---------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------- |
| En passant target | Pawn moves exactly two ranks (row change -2 for White or +2 for Black)                                     | `Optional.of()` the skipped square; no adjacent enemy pawn is required |
| En passant target | Any other successful move (including one-rank pawn moves, captures, and non-pawn moves spanning two ranks) | `Optional.empty()`                                                     |
| En passant target | Rejected move (including zero-rank self-move or illegal three-rank pawn advance)                           | Previous target unchanged                                              |
| Halfmove clock    | Initial value                                                                                              | 0                                                                      |
| Halfmove clock    | Pawn move or capture                                                                                       | 0, including when the previous count was positive                      |
| Halfmove clock    | Non-pawn, non-capturing move                                                                               | Previous count + 1 (including castling)                                |
| Fullmove number   | Initial value                                                                                              | 1                                                                      |
| Fullmove number   | Successful White move                                                                                      | Previous number unchanged                                              |
| Fullmove number   | Successful Black move                                                                                      | Previous number + 1                                                    |
| All three values  | Rejected move                                                                                              | Previous values unchanged                                              |

**Expected state notation:** `(H, F, EP)` means `(halfmoveClock, fullmoveNumber, enPassantTarget)`. A square in the EP
position means `Optional.of(new Location(row, col))`; `empty` means `Optional.empty()`. Check the exact expected values
using `getHalfmoveClock()`, `getFullmoveNumber()`, and `getEnPassantTarget()`. `:x:` marks an unwritten test; replace
with `:white_check_mark:` only when the test passes. Historical numeric TC identifiers are retained; where numbers repeat, the complete ID also includes a method or section suffix.

### Methods under test: `GameState(String whitePlayerName, String blackPlayerName)`

| Test case                                   | System under test                                   | Expected output            | Implemented?       |
| ------------------------------------------- | --------------------------------------------------- | -------------------------- | ------------------ |
| TC01-GameState-2: Initial halfmove clock    | Create a new GameState; call `getHalfmoveClock()`   | Returns 0                  | :white_check_mark: |
| TC02-GameState-2: Initial fullmove number   | Create a new GameState; call `getFullmoveNumber()`  | Returns 1                  | :white_check_mark: |
| TC03-GameState-2: Initial en passant target | Create a new GameState; call `getEnPassantTarget()` | Returns `Optional.empty()` | :white_check_mark: |

### Method under test: `makeMove(Board board, Location from, Location to)`

| Test case                                                         | System under test                                                                                              | Expected output                                                                          | Implemented?       |
| ----------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------- | ------------------ |
| TC04-makeMove-2: White double pawn advance                        | Standard board; W e2-e4 (no adjacent Black pawn can capture)                                                   | `SUCCESS`; `(0, 1, e3)`; Black to move                                                   | :white_check_mark: |
| TC05-makeMove-4: Black double pawn advance replaces target        | Standard board; W e2-e4, then B e7-e5 (no adjacent White pawn can capture)                                     | `SUCCESS`; `(0, 2, e6)`; White to move; previous e3 target replaced                      | :white_check_mark: |
| TC06-makeMove: Double pawn advances at file boundaries            | Standard board; W a2-a4, then B h7-h5                                                                          | After W: `(0, 1, a3)`; after B: `(0, 2, h6)`; both moves return `SUCCESS`                | :white_check_mark: |
| TC07-makeMove: White first non-pawn move spans two ranks          | Standard board; W Ng1-f3                                                                                       | `SUCCESS`; `(1, 1, empty)`; a two-rank knight move does not create an en passant target  | :white_check_mark: |
| TC08-makeMove: Consecutive quiet moves by both players            | Standard board; W Ng1-f3, B Ng8-f6, W Nb1-c3                                                                   | After each move: `(1, 1, empty)`, `(2, 2, empty)`, `(3, 2, empty)`; all return `SUCCESS` | :white_check_mark: |
| TC09: White single pawn advance resets positive halfmove clock    | Standard board; W Ng1-f3, B Ng8-f6; W e2-e3                                                                    | Before final move: `(2, 2, empty)`; after: `SUCCESS`, `(0, 2, empty)`                    | :white_check_mark: |
| TC10: Black single pawn advance clears existing target            | Standard board; W e2-e4, then B e7-e6                                                                          | Before final move: `(0, 1, e3)`; after: `SUCCESS`, `(0, 2, empty)`                       | :white_check_mark: |
| TC11: Non-pawn move clears existing target                        | Standard board; W e2-e4, then B Ng8-f6                                                                         | Before final move: `(0, 1, e3)`; after: `SUCCESS`, `(1, 2, empty)`                       | :white_check_mark: |
| TC12: Double pawn advance resets positive halfmove clock          | Standard board; W Ng1-f3, B Ng8-f6; W e2-e4                                                                    | Before final move: `(2, 2, empty)`; after: `SUCCESS`, `(0, 2, e3)`                       | :white_check_mark: |
| TC13: Pawn capture resets positive halfmove clock                 | Standard board; W e2-e4, B d7-d5, W Ng1-f3, B Nb8-c6; W e4xd5                                                  | Before capture: `(2, 3, empty)`; after: `SUCCESS`, `(0, 3, empty)`                       | :white_check_mark: |
| TC14: White non-pawn capture resets positive halfmove clock       | Empty board; W king e1, W knight g1, B king e8, B knight b8, B pawn e5; W Ng1-f3, B Nb8-c6; W Nf3xe5           | Before capture: `(2, 2, empty)`; after: `SUCCESS`, `(0, 2, empty)`                       | :white_check_mark: |
| TC15: Black non-pawn capture resets clock and increments fullmove | Empty board; W king e1, W knight g1, W pawn d4, B king e8, B knight b8; W Ng1-f3, B Nb8-c6, W Nf3-g5; B Nc6xd4 | Before capture: `(3, 2, empty)`; after: `SUCCESS`, `(0, 3, empty)`                       | :white_check_mark: |
| TC16: Black single pawn advance resets positive halfmove clock    | Standard board; W Ng1-f3, B Ng8-f6, W Nb1-c3; B e7-e6                                                          | Before final move: `(3, 2, empty)`; after: `SUCCESS`, `(0, 3, empty)`                    | :white_check_mark: |

### Method under test: `makeMove(Board board, Location from, Location to)`

| Test case                                                           | System under test                                                                                                        | Expected output                                              | Implemented?       |
| ------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------ | ------------------ |
| TC17: Empty source preserves existing target                        | Standard board; W e2-e4, B e7-e5; attempt e3-e4 (e3 empty)                                                               | `NO_PIECE`; `(0, 2, e6)` unchanged                           | :white_check_mark: |
| TC18: Wrong-color move preserves existing target                    | Standard board; W e2-e4, B e7-e5; White to move; attempt B Ng8-f6                                                        | `NOT_YOUR_PIECE`; `(0, 2, e6)` unchanged                     | :white_check_mark: |
| TC19: Illegal three-rank pawn advance preserves target              | Standard board; W e2-e4, B e7-e5; attempt W d2-d5                                                                        | `ILLEGAL_MOVE`; `(0, 2, e6)` unchanged                       | :white_check_mark: |
| TC20: Move exposing own king preserves target                       | Empty board; W king h1, W rook e1, W pawn a2, B king e8, B rook e7; W a2-a4; attempt B Re7-f7, exposing B king to W rook | `ILLEGAL_MOVE`; `(0, 1, a3)` unchanged; Black remains active | :white_check_mark: |
| TC21: Completed game preserves bookkeeping                          | Standard board; W e2-e4, B e7-e5; set status to `COMPLETE`; attempt W Ng1-f3                                             | `GAME_OVER`; `(0, 2, e6)` unchanged                          | :white_check_mark: |
| TC22: Rejected zero-distance move preserves positive halfmove clock | Standard board; W Ng1-f3, B Ng8-f6; attempt W d2-d2                                                                      | `ILLEGAL_MOVE`; `(2, 2, empty)` unchanged                    | :white_check_mark: |

### Method under test: `updateCountersAndEnPassant(Move move)`

| Test case                                                                                   | System under test                                                                                                                                                           | Expected output                                                                     | Implemented?       |
| ------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------- | ------------------ |
| TC23-updateCountersAndEnPassant: En passant capture clears target and resets halfmove clock | Empty board; W king e1, W pawn e5, W knight g1, B king e8, B pawn d7; W Ng1-f3, B d7-d5; call helper with W e5xd6 `EN_PASSANT`, captured B pawn at d5, captured location d5 | Before helper: `(0, 2, d6)`; after: `(0, 2, empty)`; active player remains White    | :white_check_mark: |
| TC24-updateCountersAndEnPassant: Castling increments halfmove clock                         | Standard board; W Ng1-f3, B Ng8-f6, W e2-e3, B e7-e6, W Bf1-e2, B Bf8-e7; call helper with W king e1-g1 `CASTLE`, rook movement h1-f1, no capture                           | Before helper: `(2, 4, empty)`; after: `(3, 4, empty)`; active player remains White | :white_check_mark: |

# Raymond Gu

**Scope:** Integrate position evaluation into `makeMove()` after every successful move. Once the move is applied,
bookkeeping is updated, and the active player is switched, `evaluatePosition()` determines whether the player to move is
in checkmate, stalemate, or still has legal moves. The resulting status is stored in `GameState`. Rejected moves must
leave the existing status unchanged, and moves must be rejected when the game has already ended due to checkmate or
stalemate. This scope covers status updates following successful moves, preservation of status following rejected moves,
and prevention of moves after terminal game states. The underlying move generation, move legality filtering, and
position evaluation logic are outside this scope.

### Method under test: `makeMove(Board board, Location from, Location to)`

| Test case                                       | System under test                                                                                  | Expected output                                                                                   | Implemented?       |
| ----------------------------------------------- | -------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------ |
| TC23-makeMove: Successful move updates status   | Standard board; W e2-e4                                                                            | `SUCCESS`; status is `IN_PROGRESS` because Black is not in check and has legal moves              | :white_check_mark: |
| TC24-makeMove: Successful move results in check | Empty board; W king e1, W rook a1, B king e8, B rook h8; make a move that places Black in check    | `SUCCESS`; status reflects the evaluated position, and the active player is Black                 | :white_check_mark: |
| TC25: Successful move results in checkmate      | Standard board; W f2-f3, B e7-e5, W g2-g4, B Qd8-h4                                                | Final move returns `SUCCESS`; status is `CHECKMATE` because White is in check with no legal moves | :white_check_mark: |
| TC26: Successful move results in stalemate      | Set up a position where a successful move leaves the opponent with no legal moves but not in check | `SUCCESS`; status is `STALEMATE`                                                                  | :white_check_mark: |
| TC27: Rejected move preserves status            | Standard board; attempt an illegal move while status is `IN_PROGRESS`                              | `ILLEGAL_MOVE`; status remains `IN_PROGRESS`                                                      | :white_check_mark: |
| TC28: Checkmated player cannot make a move      | Set up a checkmate position; attempt a move for the checkmated player                              | `GAME_OVER`; status remains `CHECKMATE`; board and game state remain unchanged                    | :white_check_mark: |
| TC29: Stalemated player cannot make a move      | Set up a stalemate position; attempt a move for the stalemated player                              | `GAME_OVER`; status remains `STALEMATE`; board and game state remain unchanged                    | :white_check_mark: |

# Legal destinations

### Method under test: `getLegalDestinations`

| Test case                                             | System under test                                                                       | Expected output                      | Implemented?       |
| ----------------------------------------------------- | --------------------------------------------------------------------------------------- | ------------------------------------ | ------------------ |
| TC01-getLegalDestinations: White pawn at game start   | Call `getLegalDestinations` with initialized board on A2 white pawn                     | Two destinations returned: A3 and A4 | :white_check_mark: |
| TC02-getLegalDestinations: White rook at game start   | Call `getLegalDestinations` with initialized board on A1 white rook                     | No destinations returned             | :white_check_mark: |
| TC03-getLegalDestinations: White bishop at game start | Call `getLegalDestinations` with initialized board on C1 white bishop                   | No destinations returned             | :white_check_mark: |
| TC04-getLegalDestinations: White queen at game start  | Call `getLegalDestinations` with initialized board on D1 white bishop                   | No destinations returned             | :white_check_mark: |
| TC05-getLegalDestinations: White king at game start   | Call `getLegalDestinations` with initialized board on E1 white bishop                   | No destinations returned             | :white_check_mark: |
| TC06-getLegalDestinations: Black piece at game start  | Call `getLegalDestinations` with initialized board on A7 black pawn                     | No destinations returned             | :white_check_mark: |
| TC07-getLegalDestinations: Empty square               | Call `getLegalDestinations` with initialized board on A3 empty square                   | No destinations returned             | :white_check_mark: |
| TC08-getLegalDestinations: White bishop pinned        | Call `getLegalDestinations` with initialized board on E4 white bishop pinned to E1 King | No destinations returned             | :white_check_mark: |

# Sebastian Pacheco

**Scope:** Verify a single logical clock switch for each accepted move. Task 19 supersedes timestamp-count expectations:
entry and final precommit deadline samples precede mutation; rejection does not switch ownership. Terminal results
freeze the clock.

### Method under test: `GameState(String whitePlayerName, String blackPlayerName, GameClock clock)`,

`GameState(String whitePlayerName, String blackPlayerName)` and `makeMove(Board board, Location from, Location to)`

| Test case                                       | System under test                                                                                                           | Expected output                                                                                                                                      | Implemented?       |
| ----------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC30: Injected clock is shared                  | Create Blitz clock and GameState using three-argument constructor; start clock; W 2 s; play e2-e4; advance 3 s              | `SUCCESS`; history contains move; Bob active; `(178, 177)` on original injected clock.                                                               | :white_check_mark: |
| TC31: Black legal move switches back to White   | Standard board; start; W 2 s, e2-e4; B 3 s, e7-e5; advance 1 s                                                              | Both `SUCCESS`; Alice active; history size 2; `(177, 177)`.                                                                                          | :white_check_mark: |
| TC32: Legal capture switches clock              | Standard board; start; W 2 s, e2-e4; B 3 s, d7-d5; W 4 s, e4xd5; advance 1 s                                                | Capture `SUCCESS`; Bob active; history size 3; `(174, 176)`; capture recorded.                                                                       | :white_check_mark: |
| TC33: Legal move while paused                   | Start; W 2 s; pause; play e2-e4; advance 5 s; start; advance 3 s                                                            | `SUCCESS`; Bob active; paused pair `(178, 180)`; after resume `(178, 177)`.                                                                          | :white_check_mark: |
| TC34: Untimed moves                             | Inject `GameClock(0, timeSource)`; start; advance 2 s; W e2-e4; advance 3 s; B e7-e5                                        | Both `SUCCESS`; history size 2; Alice active; `(-1, -1)` throughout.                                                                                 | :white_check_mark: |
| TC35: Legacy constructor remains usable         | Create `new GameState("Alice", "Bob")` and standard board; play e2-e4                                                       | `SUCCESS`; history size 1; Bob active; existing two-argument construction remains compatible.                                                        | :white_check_mark: |
| TC36: Null injected clock                       | Call `new GameState("Alice", "Bob", null)`                                                                                  | Throws `NullPointerException` (proposed constructor contract).                                                                                       | :white_check_mark: |
| TC37: Empty source does not switch              | Start; W 2 s; attempt e3-e4; advance 3 s                                                                                    | `NO_PIECE`; Alice active; history empty; immediate `(178, 180)` then `(175, 180)`.                                                                   | :white_check_mark: |
| TC38: Wrong-color move does not switch          | Start; W 2 s; attempt B e7-e5; advance 3 s                                                                                  | `NOT_YOUR_PIECE`; Alice active; history empty; immediate `(178, 180)` then `(175, 180)`.                                                             | :white_check_mark: |
| TC39: Illegal destination does not switch       | Start; W 2 s; attempt e2-e5; advance 3 s                                                                                    | `ILLEGAL_MOVE`; Alice active; history empty; immediate `(178, 180)` then `(175, 180)`.                                                               | :white_check_mark: |
| TC40: Move exposing own king does not switch    | Empty board: W king h1, W rook e1, W pawn a2, B king e8, B rook e7; start; W 2 s, a2-a4; B 3 s; attempt Re7-f7; advance 1 s | `ILLEGAL_MOVE`; Bob active; history size 1; immediate `(178, 177)` then `(178, 176)`.                                                                | :white_check_mark: |
| TC41: Completed game freezes clock              | Start Blitz; W 2 s; set COMPLETE; attempt e2-e4; advance time                                                               | GAME_OVER; no supplier reads on rejection; frozen (178, 180); history empty; Alice active                                                            | :white_check_mark: |
| TC42: Checkmated game freezes clock             | As TC41, but set CHECKMATE                                                                                                  | GAME_OVER; no supplier reads on rejection; frozen (178, 180); result retained                                                                        | :white_check_mark: |
| TC43: Stalemated game freezes clock             | As TC41, but set STALEMATE                                                                                                  | GAME_OVER; no supplier reads on rejection; frozen (178, 180); result retained                                                                        | :white_check_mark: |
| TC44: Deadline sampled before board application | Observe both clock reads using EasyMock answers during legal e2-e4                                                          | Entry and final precommit samples see original board/history/turn; no third read; SUCCESS; history recorded once; opponent runs from final timestamp | :white_check_mark: |

# Sebastian Pacheco

**Task:** Task 16: Pawn Promotion (#82)

**Scope:** Selected promotion type, generated candidates, legality, position evaluation and atomic bookkeeping.
Promotion is NORMAL with a non-null choice. GameState returns ILLEGAL_MOVE for invalid/missing choices rather than
propagating constructor exceptions. No default queen for user moves. Internal candidate generation may construct all
four choices; locations returned to the GUI must be unique.

**Expected state notation:** `(H, F, EP)` means `(halfmoveClock, fullmoveNumber, enPassantTarget)`. Ordinary non-timeout
rejections preserve board snapshot, history, captured maps, H, F, EP, active player, game status and clock ownership;
elapsed time may continue naturally. Timeout rejection may change status, result and clock running state only. Use legal
custom positions with both kings. Mock LongSupplier via EasyMock for clock tests.

**BVA / equivalence partitions:** white destination rows 0 (mandatory), 1 (forbidden), 7 (wrong end); black rows 7 (
mandatory), 6 (forbidden), 0 (wrong end); file 0/7 (edges), 1/6 (adjacent), middle; empty/enemy/friendly target; choice
absent/valid/invalid; own king safe/attacked; active/wrong player; game in progress/terminal.

### Method under test: `createMove(Board, Location, Location, PieceType)` (proposed)

| Test case                      | System under test                           | Expected output                                             | Implemented?       |
| ------------------------------ | ------------------------------------------- | ----------------------------------------------------------- | ------------------ |
| TC45: Selected choice retained | White pawn e7, empty e8; choice KNIGHT      | NORMAL Move; original pawn; promotion KNIGHT; empty capture | :white_check_mark: |
| TC46: Capture retained         | White pawn e7; Black rook f8; choice BISHOP | NORMAL Move; captured rook and BISHOP metadata              | :white_check_mark: |

### Method under test: `createCandidates(Board, Location, Location)`, `getLegalDestinations(Board, Location)`,

`hasLegalMove(Board, PieceColor)`, `leavesKingAttacked(...)`

| Test case                                | System under test                                                           | Expected output                                                                                | Implemented?       |
| ---------------------------------------- | --------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- | ------------------ |
| TC47: White forward/capture destinations | White pawn e7, enemy rook f8, d8 empty, e8 empty, kings safe                | Four promotion candidates per legal destination; exactly e8 and f8, each once; board unchanged | :white_check_mark: |
| TC48: Black forward/capture destinations | Black to move, pawn e2, enemy rook d1, e1 empty, f1 empty                   | Four promotion candidates per legal destination; exactly e1 and d1, each once; board unchanged | :white_check_mark: |
| TC49: Blocked/friendly destination       | White pawn e7, e8 occupied, friendly d8/f8                                  | No promotion destinations                                                                      | :white_check_mark: |
| TC50: Edge destination                   | White a7 or Black h2, forward square empty, enemy on only adjacent diagonal | Only in-bounds forward and capture destinations, once each                                     | :white_check_mark: |
| TC51: Pinned promotion capture           | White king e1, pawn e7; Black king a8, rook e8, knight f8; e7xf8=N          | leavesKingAttacked true; f8 excluded; board unchanged                                          | :white_check_mark: |
| TC52: Promotion blocks check             | White king h8, pawn e7; Black king a1, rook a8; e7-e8=Q                     | leavesKingAttacked false; e8 included; board unchanged                                         | :white_check_mark: |
| TC53: Only legal move is promotion       | White king a1, pawn h7; Black king c2, bishop b3                            | hasLegalMove(board, WHITE) true; evaluatePosition remains IN_PROGRESS                          | :white_check_mark: |
| TC54: Wrong player or empty source       | Query opposing pawn or empty square                                         | No destinations; no mutation                                                                   | :white_check_mark: |

### Method under test: `makeMove(Board board, Location from, Location to)` and

`makeMove(Board board, Location from, Location to, PieceType promotion)`

| Test case                                | System under test                                                                                         | Expected output                                                                                           | Implemented?       |
| ---------------------------------------- | --------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------- | ------------------ |
| TC55: White selected promotion           | White pawn e7-e8=Q; safe kings                                                                            | SUCCESS, one history entry; original pawn in Move; White queen on e8; Black active                        | :white_check_mark: |
| TC56: Other choices                      | White e7-e8=R/B/N on separate fresh boards                                                                | SUCCESS; exact chosen piece and same color                                                                | :white_check_mark: |
| TC57: Black selected promotion           | Black to move; e2-e1=R/B/N/Q on separate fresh boards                                                     | SUCCESS; correct Black piece; White active; F increments once                                             | :white_check_mark: |
| TC58: White capture promotion            | White e7xf8=N capturing Black rook                                                                        | SUCCESS; White captured rook count +1 only; one history entry; H=0                                        | :white_check_mark: |
| TC59: Black capture promotion            | Black e2xd1=B capturing White knight                                                                      | SUCCESS; Black captured knight count +1 only; F increments once                                           | :white_check_mark: |
| TC60: Missing choice                     | Three-argument makeMove for White e7-e8 or Black e2-e1; also explicit null                                | ILLEGAL_MOVE; all state unchanged                                                                         | :white_check_mark: |
| TC61: Invalid target type                | Valid final destination; choice KING or PAWN                                                              | ILLEGAL_MOVE; all state unchanged                                                                         | :white_check_mark: |
| TC62: Premature choice                   | White e6-e7 or Black e3-e2 with QUEEN                                                                     | ILLEGAL_MOVE; all state unchanged                                                                         | :white_check_mark: |
| TC63: Non-pawn with choice               | White rook e7-e8=Q                                                                                        | ILLEGAL_MOVE; all state unchanged                                                                         | :white_check_mark: |
| TC64: Illegal geometry or occupancy      | Promotion attempt to empty diagonal, occupied forward, friendly diagonal, wrong end, or skipped rank      | ILLEGAL_MOVE; all state unchanged                                                                         | :white_check_mark: |
| TC65: Self-check                         | Pinned e7xf8=N fixture from TC51                                                                          | ILLEGAL_MOVE; all state unchanged                                                                         | :white_check_mark: |
| TC66: Wrong player / no piece / terminal | Promotion attempt with inactive pawn, empty source, or terminal status                                    | NOT_YOUR_PIECE / NO_PIECE / GAME_OVER; all state unchanged                                                | :white_check_mark: |
| TC67: White promotion bookkeeping        | Before promotion H>0; White e7-e8 with EP empty; or before with EP set from prior Black double step (H=0) | After H=0, F unchanged, EP empty; one history entry                                                       | :white_check_mark: |
| TC68: Black promotion bookkeeping        | Before promotion H>0 or EP set from prior White double step; Black e2-e1                                  | After H=0, F+1, EP empty; one history entry                                                               | :white_check_mark: |
| TC69: Promotion clock commitment         | Timed running clock; valid promotion                                                                      | Two deadline samples before mutation; one logical switch; exact debit; opponent runs from final timestamp | :white_check_mark: |
| TC70: Rejected promotion clock           | Timed running clock; missing or invalid promotion choice                                                  | One entry read per attempt; original active clock keeps running; no switch                                | :white_check_mark: |
| TC71: Ordinary move regression           | Three-argument or explicit-null ordinary pawn/non-pawn move                                               | SUCCESS; normal behavior unchanged                                                                        | :white_check_mark: |

### Method under test: `evaluatePosition(Board)` (via `makeMove`)

| Test case                      | System under test                                         | Expected output                                                   | Implemented?       |
| ------------------------------ | --------------------------------------------------------- | ----------------------------------------------------------------- | ------------------ |
| TC72: Promotion checkmate      | White king b6, pawn c7, knight d7; Black king a8; c7-c8=Q | SUCCESS; CHECKMATE; selected queen attacks Black king             | :white_check_mark: |
| TC73: Underpromotion stalemate | Same initial position as TC72; c7-c8=B                    | SUCCESS; STALEMATE; Black king not attacked; no Black legal moves | :white_check_mark: |

## Task 17: En Passant Capture (#83)

**Scope:** En passant eligibility, move construction, legal destinations, king safety, position evaluation and atomic
bookkeeping. En passant uses the existing target and `MoveType.EN_PASSANT`, with a captured pawn and a separate captured
location. No promotion choice is needed. Ordinary moves and captures retain their existing behavior.

**Expected state notation:** `(H, F, EP)` means `(halfmoveClock, fullmoveNumber, enPassantTarget)`. Ordinary non-timeout
rejections preserve the board snapshot, history, captured maps, H, F, EP, active player, game status and clock
ownership; elapsed time may continue naturally. Timeout rejection may change status, result and clock running state
only. Use real Board, GameState, Move and pieces. Use EasyMock for LongSupplier when checking clock switching. Establish
EP through a successful opposing double pawn advance wherever possible; TC83–TC87 intentionally mutate the board
afterward to exercise defensive validation. Use positions with both kings.

**BVA / equivalence partitions:** White source row 3 (rank 5), Black source row 4 (rank 4); row displacement -1 for
White or +1 for Black versus zero, reverse or larger displacement; absolute column displacement 1 versus 0 or 2+; file
0/7 (edges), 1/6 (adjacent), middle; target present/absent/expired, matching/nonmatching; moving pawn/non-pawn;
empty/friendly/enemy destination; adjacent enemy pawn/absent/friendly pawn/enemy non-pawn; king safe/attacked; position
with/without other legal moves. Reuse existing Location bounds, wrong-player, terminal-state and counter tests. A
separate redundant source-rank guard is not required if target invariants and displacement already enforce it.

**Successful capture assertions:** Legal destination appears once without state mutation during queries; SUCCESS;
EN_PASSANT with correct moved pawn, captured pawn, source, destination and captured location; source and captured square
empty; original pawn at destination; history +1 with capture notation (e.g., `e5xd6`); mover's captured pawn count +1
only; H=0; F unchanged for White or +1 for Black; EP empty; opponent becomes active. TC74 also checks exactly one clock
switch. TC88 verifies no switch on rejection. The previous double step already resets H in a reachable position.

### Method under test: `createMove(Board, Location, Location, PieceType)`,

`createCandidates(Board, Location, Location)`, `getLegalDestinations(Board, Location)`,
`makeMove(Board, Location, Location, PieceType)`

| Test case                                   | System under test                                                                                                                                        | Expected output                                                                                                       | Implemented?       |
| ------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC74: White capture left                    | White pawn e5; Black d7-d5; e5xd6                                                                                                                        | Successful capture; d6 listed once; metadata, board, history, counters; two deadline reads, one switch                | :white_check_mark: |
| TC75: White capture right at edge           | White pawn a5; Black b7-b5; a5xb6                                                                                                                        | Successful capture; b6 listed once; all destinations in bounds; White bookkeeping correct                             | :white_check_mark: |
| TC76: Black capture left at edge            | Black pawn h4; White g2-g4; h4xg3                                                                                                                        | Successful capture; g3 listed once; all destinations in bounds; Black bookkeeping and F+1                             | :white_check_mark: |
| TC77: Black capture right                   | Black pawn d4; White e2-e4; d4xe3                                                                                                                        | Successful capture; e3 listed once; correct captured location e4 and Black bookkeeping                                | :white_check_mark: |
| TC78: Single-square advance                 | White pawn e5; Black d6-d5; attempt e5xd6                                                                                                                | EP empty; d6 not legal; ILLEGAL_MOVE; all state unchanged                                                             | :white_check_mark: |
| TC79: Expired opportunity                   | Black d7-d5 next to White e5; White and Black make intervening legal non-double-step moves; attempt e5xd6                                                | Previous target expired; d6 not legal; ILLEGAL_MOVE; all state unchanged                                              | :white_check_mark: |
| TC80: Incorrect target or file displacement | EP=d6; White e5 attempts e5xf6 (empty) or White f5 attempts f5xd6; place an opposing pawn on the attempted captured square to isolate target/file checks | Attempted illegal destination excluded; ILLEGAL_MOVE; all state unchanged; ordinary legal forward moves remain NORMAL | :white_check_mark: |
| TC81: Incorrect rank or direction           | EP=d6; White e4 attempts e4xd6 or White e7 attempts e7xd6 (empty); place an opposing pawn on the attempted captured square to isolate row displacement   | Illegal destination excluded; ILLEGAL_MOVE; all state unchanged                                                       | :white_check_mark: |
| TC82: Non-pawn moving to target             | EP=d6; White knight f5-d6 or White bishop c5-d6; Black pawn d5                                                                                           | SUCCESS; NORMAL; no capture; d5 pawn remains                                                                          | :white_check_mark: |
| TC83: Missing adjacent pawn                 | EP=d6; White pawn e5; remove Black pawn d5; attempt e5xd6                                                                                                | d6 excluded; ILLEGAL_MOVE; all state unchanged                                                                        | :white_check_mark: |
| TC84: Friendly adjacent pawn                | EP=d6; White pawn e5; replace Black pawn d5 with White pawn; attempt e5xd6                                                                               | d6 excluded; ILLEGAL_MOVE; all state unchanged                                                                        | :white_check_mark: |
| TC85: Non-pawn adjacent piece               | EP=d6; White pawn e5; replace Black pawn d5 with Black knight; attempt e5xd6                                                                             | d6 excluded; ILLEGAL_MOVE; all state unchanged                                                                        | :white_check_mark: |
| TC86: Enemy occupies target                 | EP=d6; White pawn e5; Black pawn d5; place Black piece at d6; e5xd6                                                                                      | SUCCESS; NORMAL capture of piece at d6; d5 pawn remains; correct capture count                                        | :white_check_mark: |
| TC87: Friendly occupies target              | EP=d6; White pawn e5; Black pawn d5; place White piece at d6; attempt e5xd6                                                                              | d6 excluded; ILLEGAL_MOVE; all state unchanged                                                                        | :white_check_mark: |

### Method under test: `leavesKingAttacked(Board, PieceColor, Move)`, `filterLegal(Board, PieceColor, List<Move>)`,

`hasLegalMove(Board, PieceColor)`, `evaluatePosition(Board)` (via `makeMove`)

| Test case                                         | System under test                                                         | Expected output                                                                                                 | Implemented?       |
| ------------------------------------------------- | ------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC88: Discovered horizontal check                 | White king h5, pawn g5; Black king a8, rook a5, pawn f7-f5; attempt g5xf6 | Simulation detects rook check; f6 excluded; ILLEGAL_MOVE; one entry read if running; no switch; state unchanged | :white_check_mark: |
| TC89: En passant is only check evasion            | White king e4, pawn e5; Black king c4, rook f8, bishop h6, pawn d7-d5     | White in check but d6 is sole legal response; hasLegalMove true; IN_PROGRESS; e5xd6 succeeds and resolves check | :white_check_mark: |
| TC90: En passant prevents stalemate               | White king a1, pawn e5; Black king c2, bishop b3, pawn e6, pawn d7-d5     | White not in check; d6 is sole legal move; hasLegalMove true; IN_PROGRESS; e5xd6 succeeds                       | :white_check_mark: |
| TC91: Missing captured location during simulation | EN_PASSANT move without captured location passed to leavesKingAttacked()  | IllegalArgumentException; original board unchanged                                                              | :white_check_mark: |

## Task 18: Castling (#84)

**BVA / equivalence partitions:** Initial and permanently revoked rights for two colors and two sides; successful,
rejected and simulated moves; home/non-home king; required rook missing, friendly wrong type, opposing rook or correct
rook; each intervening file empty or occupied; king starting, transit and final squares safe or attacked. An attacked
b-file or corner rook is not an independent restriction. Query and rejected-move assertions include all four rights,
full board snapshot, move history, capture maps, halfmove/fullmove counters, en passant target, status and active
player; timed tests also check clock ownership. Use real pieces and GameState. Fixtures that intentionally contradict
history (for example manually removing an eligible rook) isolate defensive checks rather than representing reachable
games.

### Methods under test: `GameState(...)`, `hasCastlingRight(PieceColor, boolean)` (proposed), `makeMove(...)`

| Test case                                   | System under test                                                                                                                      | Expected output                                                                                                                            | Implemented?       |
| ------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ | ------------------ |
| TC92: Initial and fresh-game rights         | Create GameState using both constructors                                                                                               | All four rights initially true                                                                                                             | :white_check_mark: |
| TC93: King moves and returns                | For each color, move king off its home square and return via successful moves                                                          | Both rights for mover permanently false; opposite color retains both; a newly constructed GameState restores all four rights independently | :white_check_mark: |
| TC94: Eligible rook moves and returns       | Each of four original corner rooks moves and later returns without king moving                                                         | Only that rook side for its color permanently false; other three unchanged                                                                 | :white_check_mark: |
| TC95: Non-original rook move                | Move same-color rook from a non-home square, including same home rank off the corner or corner file on wrong rank; keep original rooks | All four rights remain available                                                                                                           | :white_check_mark: |
| TC96: Unrelated ordinary move               | Move a non-king, non-rook without capturing an eligible rook; include a non-rook leaving a home corner in a defensive fixture          | Rights unchanged                                                                                                                           | :white_check_mark: |
| TC97: Eligible rook captured                | Capture each of four eligible corner rooks with a non-king, non-rook; use legal move sequence                                          | Only captured side right lost; returning another or promoted rook to that corner does not restore it                                       | :white_check_mark: |
| TC98: Ineligible capture                    | Capture non-rook on corner or rook away from its own home corner (wrong rank or file); isolate captured color                          | No unrelated right revoked                                                                                                                 | :white_check_mark: |
| TC99: Both players lose a right in one move | Original corner rook captures opponent original corner rook on same file; kings safe                                                   | Exactly the two corresponding rights revoked; opposite sides retained                                                                      | :white_check_mark: |

### Methods under test: `createMove(...)`, `createCandidates(...)`, `getLegalDestinations(...)`, `makeMove(...)`,

`hasLegalMove(...)`, `evaluatePosition(...)`

| Test case                               | System under test                                                                                                                                                          | Expected output                                                                                                                                                                 | Implemented?       |
| --------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC100: White kingside castling          | Eligible e1-g1 with h1-f1; both kings present, empty corridor                                                                                                              | Legal destination and single CASTLE candidate; one successful move, both original pieces relocated, correct rook metadata and no capture or promotion; both White rights lost   | :white_check_mark: |
| TC101: White queenside castling         | Eligible e1-c1 with a1-d1; both kings present, empty corridor                                                                                                              | Same as TC100 with queenside coordinates                                                                                                                                        | :white_check_mark: |
| TC102: Black kingside castling          | Eligible e8-g8 with h8-f8 on Black turn                                                                                                                                    | Same as TC100 for Black; fullmove increments                                                                                                                                    | :white_check_mark: |
| TC103: Black queenside castling         | Eligible e8-c8 with a8-d8 on Black turn                                                                                                                                    | Same as TC102 with queenside coordinates                                                                                                                                        | :white_check_mark: |
| TC104: Move bookkeeping                 | For each color, castle with a pending en passant target from opponent double step; also test a castle with nonzero halfmove clock                                          | History grows by one, capture maps unchanged, halfmove increments, fullmove increments only for Black, en passant cleared, opponent to move; status reflects resulting position | :white_check_mark: |
| TC105: Ordinary move classification     | Call createMove on non-king two-file move, king one-file move, king off home origin, or wrong-rank/wrong-file destination (direct construction only for nonlegal geometry) | No CASTLE metadata for non-castling geometry; ordinary legal moves remain NORMAL                                                                                                | :white_check_mark: |
| TC106: Unavailable historical rights    | King or eligible rook moved and returned; or original rook captured and replaced by another rook; otherwise empty safe corridor                                            | Affected castling destination absent; ILLEGAL_MOVE; available opposite side remains legal when only one right lost; state unchanged                                             | :white_check_mark: |
| TC107: King away from home              | King on wrong rank or wrong file with rights still true in a defensive fixture; attempt two-file move                                                                      | No castling destination; ILLEGAL_MOVE; state unchanged                                                                                                                          | :white_check_mark: |
| TC108: Missing required rook            | Rights available; remove only required rook from otherwise eligible position                                                                                               | Destination absent; ILLEGAL_MOVE; state unchanged                                                                                                                               | :white_check_mark: |
| TC109: Wrong piece on rook square       | Rights available; replace required rook with same-color non-rook                                                                                                           | Destination absent; ILLEGAL_MOVE; state unchanged                                                                                                                               | :white_check_mark: |
| TC110: Opposing rook on required square | Rights available; enemy rook on home corner; empty corridor; opposing rook necessarily also attacks along it, so query structural candidates before attack filtering       | No structural or legal castle candidate; ILLEGAL_MOVE; state unchanged                                                                                                          | :white_check_mark: |
| TC111: Kingside occupancy               | For each color block f-file or g-file independently; include friendly and enemy occupancy, ensuring no unrelated attack when possible                                      | No castle; ILLEGAL_MOVE; state unchanged                                                                                                                                        | :white_check_mark: |
| TC112: Queenside occupancy              | For each color block b-, c- or d-file independently; include friendly and enemy occupancy, ensuring no unrelated attack when possible                                      | No castle; ILLEGAL_MOVE; state unchanged                                                                                                                                        | :white_check_mark: |

### Methods under test: `leavesKingAttacked(...)`, `filterLegal(...)`, `hasLegalMove(...)`, `evaluatePosition(...)`,

`getLegalDestinations(...)`, `makeMove(...)`

| Test case                                | System under test                                                                                                                                                                | Expected output                                                                                                                                           | Implemented?       |
| ---------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC113: King starts in check              | Otherwise eligible castle; enemy attacks e-file home square only among king path squares                                                                                         | Castling rejected by legal filter, destination excluded; ILLEGAL_MOVE; state unchanged; evaluatePosition remains IN_PROGRESS if another legal move exists | :white_check_mark: |
| TC114: Transit square attacked           | Otherwise eligible castle; attack f-file kingside or d-file queenside only among king path squares; mirror colors and sides                                                      | Castling rejected even if final king position safe; destination excluded; ILLEGAL_MOVE; state unchanged                                                   | :white_check_mark: |
| TC115: Destination attacked              | Otherwise eligible castle; attack g-file or c-file only among king path squares; mirror colors and sides                                                                         | Final simulation reports attacked king; filter excludes; destination absent; ILLEGAL_MOVE; state unchanged                                                | :white_check_mark: |
| TC116: Rook or b-file attacked           | Otherwise eligible position; attack only rook home square or queenside b-file among relevant home-rank squares                                                                   | Castle remains legal; attacks outside king path do not independently prevent castling                                                                     | :white_check_mark: |
| TC117: Simulation moves the rook         | Direct canonical CASTLE candidate where relocating rook blocks horizontal attack on final king square (initial king in check; deliberate filter-vs-final-simulation distinction) | leavesKingAttacked returns false for final position; original board and state unchanged (initial-check rejection covered by TC113)                        | :white_check_mark: |
| TC118: Simulation and query independence | Call leavesKingAttacked, filterLegal, getLegalDestinations, hasLegalMove for both colors including inactive color, and evaluatePosition on eligible position already IN_PROGRESS | Legal queries do not consume rights or change board/history/counters/active player/captures/clock; evaluation reports IN_PROGRESS                         | :white_check_mark: |
| TC119: Resulting position evaluated      | Castle relocates rook to give check or mate to opponent; use a legal checking castle with opponent replies, and a mating castle if a reachable fixture is available              | Board shows opponent checked; status IN_PROGRESS if replies exist; CHECKMATE if no replies; never incorrectly stalemate                                   | :white_check_mark: |
| TC120: Successful timed castling         | Both colors/sides; EasyMock source; castle while time remains                                                                                                                    | Two samples before mutation; both pieces and bookkeeping committed once; mover charged through final sample; only opponent runs                           | :white_check_mark: |
| TC121: Rejected timed castling           | Both colors/sides; blocked or attacked castle at positive time                                                                                                                   | One entry read; board, rights and state unchanged; mover continues running; no switch                                                                     | :white_check_mark: |

### Methods under test: `createMove(...)`, `createCandidates(...)`

| Test case                           | System under test                                                                            | Expected output                                                                                         | Implemented?       |
| ----------------------------------- | -------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------- | ------------------ |
| TC122: Castle metadata construction | Directly construct each of the four canonical castling candidates with king and rook present | Exactly one CASTLE candidate with correct king endpoints and RookMovement; capture and promotion absent | :white_check_mark: |

## Task 19 (#85) — Timeout and terminal results

**BVA / equivalence partitions:** no flag/flag; White/Black flag; draw/win; valid/invalid entry; expiration during
validation; terminal/ongoing accepted move; no resampling after accepted timestamp. Use real Board and EasyMock source.
For rejection compare board, history, captured maps, H/F/EP, all four castling rights and active player; only
status/result/clock may change. Automatic material draws are adjudicated after moves or direct evaluation (Task 20).
getWinner returns
Optional<PieceColor>; TIMEOUT with empty winner is a draw; COMPLETE retains unspecified result.

| Test case                                   | System under test                                                                                                | Expected output                                                                                 | Implemented?       |
| ------------------------------------------- | ---------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------- | ------------------ |
| TC123: Positive and untimed polling         | Timed positive (including 1 ns); untimed; call checkTimeout                                                      | No transition; IN_PROGRESS; no winner; untimed no read                                          | :white_check_mark: |
| TC124: White flags                          | Standard board, White reaches zero; poll                                                                         | TIMEOUT; BLACK winner; White zero; Black frozen; no history/turn change                         | :white_check_mark: |
| TC125: Black flags                          | White completes move after 2 s; Black reaches zero; poll                                                         | TIMEOUT; WHITE winner; White frozen at 58 s for one-minute control                              | :white_check_mark: |
| TC126: Timeout draw                         | Live position: nonflagging bare king or minor(s) unable to mate; flagging side sufficient; both colors           | TIMEOUT; no winner; frozen clocks                                                               | :white_check_mark: |
| TC127: Supported material win               | Nonflagging side two knights or single minor with supporting opposing material                                   | TIMEOUT; nonflagging side winner; position remains live with sufficient material                | :white_check_mark: |
| TC128: Repeated timeout / existing terminal | Repeat polling after TIMEOUT, CHECKMATE, STALEMATE, COMPLETE; advance source                                     | No transition, read or result change                                                            | :white_check_mark: |
| TC129: Expired entry precedence             | At exact deadline or overdue attempt legal move, empty source, wrong color, illegal destination or bad promotion | GAME_OVER with no move; timeout recorded before validation; state atomic                        | :white_check_mark: |
| TC130: Final deadline rejection             | Entry 1 ns positive; final precommit exactly zero or 1 ns overdue                                                | GAME_OVER; no board/history/counter/rights changes; no switch                                   | :white_check_mark: |
| TC131: Accepted final positive              | Entry positive, final 1 ns positive; next source value beyond former deadline                                    | SUCCESS; exactly two reads before commit; one move; opponent active and charged only afterward  | :white_check_mark: |
| TC132: Normal capture rejected at commit    | Legal capture with nonzero prior history/counters; entry positive, final zero                                    | GAME_OVER; captured piece and capture maps intact; prior history/turn retained                  | :white_check_mark: |
| TC133: Promotion rejected at commit         | Legal quiet or capture promotion; entry positive, final zero                                                     | GAME_OVER; original pawn and destination unchanged; no promotion or capture                     | :white_check_mark: |
| TC134: En passant rejected at commit        | Create target through opposing double step; entry positive, final zero                                           | GAME_OVER; both pawns and EP target retained; history/counters unchanged                        | :white_check_mark: |
| TC135: Castling rejected at commit          | Eligible castle; entry positive, final zero; both colors/sides as fixtures permit                                | GAME_OVER; king and rook unchanged; all rights intact                                           | :white_check_mark: |
| TC136: Ordinary invalid move before flag    | At entry positive but illegal move; next poll overdue                                                            | Ordinary rejection; mover keeps running; next check adjudicates timeout                         | :white_check_mark: |
| TC137: Timed checkmate                      | Accepted mating move at positive final sample; next source overdue                                               | SUCCESS; CHECKMATE; mover wins; both times frozen at final sample; no later timeout override    | :white_check_mark: |
| TC138: Timed stalemate                      | Accepted stalemating move at positive final sample                                                               | SUCCESS; STALEMATE; no winner; both frozen at final sample                                      | :white_check_mark: |
| TC139: Direct position evaluation           | Evaluate live checkmate/stalemate with running clock                                                             | Terminal result and correct winner/draw; pause once at evaluation; subsequent polls do not read | :white_check_mark: |
| TC140: Terminal immutability                | After each terminal status, evaluate different live board and attempt a move                                     | Result unchanged; GAME_OVER; public legal destinations empty; pure analysis still usable        | :white_check_mark: |

## Task 20: Insufficient Material Detection

**Scope:** Automatic material draws when neither player has sufficient mating material, preserving existing terminal
results, final move bookkeeping and clock behavior. Reuse the directional mating-material analysis; exhaustive
dead-position detection is outside this scope.

**BVA / equivalence partitions:** Both players insufficient, only one insufficient, or neither insufficient;
existing terminal results; final captures and promotion choices; timed/untimed games and the final positive
nanosecond before the deadline.

### Method under test: `evaluatePosition(Board board)`

| Test case                                      | System under test                                                                         | Expected output                                                       | Implemented?       |
| ---------------------------------------------- | ----------------------------------------------------------------------------------------- | --------------------------------------------------------------------- | ------------------ |
| TC141: Basic insufficient material             | Bare kings; K+B/K; K+N/K, either color                                                    | INSUFFICIENT_MATERIAL; no winner                                      | :white_check_mark: |
| TC142: Same-complex bishops                    | Only same-complex bishops on both sides, including extra bishops                          | Draw; actual square parity used                                       | :white_check_mark: |
| TC143: Only one player lacks mating material   | Only White insufficient; only Black insufficient (rook or pawn on other side)             | IN_PROGRESS for both directions                                       | :white_check_mark: |
| TC144: Sufficient mating material              | Both sufficient; K+NN/K; opposite-complex bishops; mixed minors                           | IN_PROGRESS if legal replies exist                                    | :white_check_mark: |
| TC145: Live positions with sufficient material | Standard start and checked king with replies and sufficient material                      | IN_PROGRESS; no board or history change                               | :white_check_mark: |
| TC146: Existing checkmate or stalemate         | Checkmate or stalemate fixture, then evaluate another position                            | Original result and winner preserved                                  | :white_check_mark: |
| TC147: Existing timeout                        | Previously timed-out state; material-dead board                                           | TIMEOUT unchanged; no reads                                           | :white_check_mark: |
| TC148: Existing insufficient material draw     | Previously material-drawn state; evaluate live board; attempt move and query destinations | Draw immutable; GAME_OVER; no destinations; pure analysis still works | :white_check_mark: |

### Methods under test: `makeMove(Board board, Location from, Location to)`,

`makeMove(Board board, Location from, Location to, PieceType promotion)` and `evaluatePosition(Board board)`

| Test case                                    | System under test                                                                            | Expected output                                                                         | Implemented?       |
| -------------------------------------------- | -------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------- | ------------------ |
| TC149: Capture of last sufficient piece      | White or Black king captures last opposing rook or pawn leaving bare kings or a single minor | SUCCESS; final board, capture ownership, history, rights, H/F/EP and turn correct; draw | :white_check_mark: |
| TC150: Promotion and mating material         | Actual quiet promotion to bishop or knight versus bare king; compare queen or rook           | Minor draws if legal replies; major remains live                                        | :white_check_mark: |
| TC151: Terminal move at final 1 ns           | Timed capture at final 1 ns positive; next hypothetical read overdue; both colors            | Exactly two accepted move reads; both clocks frozen; no extra sample; winner empty      | :white_check_mark: |
| TC152: Timed and untimed terminal evaluation | Untimed terminal capture or direct material evaluation; timed direct evaluation              | Untimed no reads; direct running evaluation pauses once; subsequent calls no reads      | :white_check_mark: |

## Task 24 — Resignation

**Scope:** Either player may resign an ongoing game at any time, regardless of whose turn it is. Resignation ends the
game
with status `RESIGNATION`. The opponent wins unless they have insufficient mating material (same analysis as timeout),
in
which case the game is a draw. Timeout is enforced first, an established terminal result is never overwritten, and both
clocks stop. Resignation changes no board, history, capture, counter, castling, en passant, or active-player data. GUI
selection and confirmation are covered at the end.

### Method under test: `resign(Board board, PieceColor resigningColor)`

| Test case                                 | System under test                                                    | Expected output                                                          | Implemented?       |
| ----------------------------------------- | -------------------------------------------------------------------- | ------------------------------------------------------------------------ | ------------------ |
| TC169: White resigns                      | Standard board; `resign(WHITE)`                                      | `RESIGNED`; status `RESIGNATION`; winner BLACK; resigned color WHITE     | :white_check_mark: |
| TC170: Black resigns                      | Standard board; W e2-e4; `resign(BLACK)`                             | `RESIGNED`; status `RESIGNATION`; winner WHITE; resigned color BLACK     | :white_check_mark: |
| TC171: Non-active player resigns          | Standard board, White to move; `resign(BLACK)`                       | `RESIGNED`; winner WHITE; active player still White                      | :white_check_mark: |
| TC172: Opponent cannot mate               | White king only; Black king and queen; `resign(BLACK)`               | `RESIGNED`; status `RESIGNATION`; no winner (draw); resigned color BLACK | :white_check_mark: |
| TC173: Resigner's material is irrelevant  | White king only; Black king and queen; `resign(WHITE)`               | `RESIGNED`; winner BLACK                                                 | :white_check_mark: |
| TC174: Positive clock                     | One-minute clock, EasyMock source; 1 ns elapsed; `resign`            | `RESIGNED`; no timeout recorded                                          | :white_check_mark: |
| TC175: Overdue flag, other player resigns | White's clock overdue; `resign(BLACK)`                               | `TIMED_OUT`; status `TIMEOUT`; White flagged; resignation not recorded   | :white_check_mark: |
| TC176: Repeated resignation               | `resign(WHITE)` then `resign(WHITE)` again, and then `resign(BLACK)` | First `RESIGNED`; later calls `ALREADY_OVER`; result unchanged           | :white_check_mark: |

## Task 21: Fifty-Move and Seventy-Five-Move Rules

**Scope:** Completed-halfmove claims at 100 and automatic draws at 150; existing terminal results and exact deadline
precedence are preserved. No repetition or prospective-move claims.

**BVA / equivalence partitions:** Below/at/above 100; 149/150; quiet move versus pawn move or capture; timed/untimed;
positive, exact-zero and overdue deadlines; live versus terminal.

### Method under test: `canClaimFiftyMoveDraw()`

| Test case                               | System under test                              | Expected output                             | Implemented?       |
| --------------------------------------- | ---------------------------------------------- | ------------------------------------------- | ------------------ |
| TC153: Eligibility around 100 halfmoves | 98→99→100→101 quiet legal moves                | False at 98/99; true at 100/101; still live | :white_check_mark: |
| TC154: Eligibility at 149 halfmoves     | 148→149 quiet moves                            | Still live and eligible at 149              | :white_check_mark: |
| TC155: Pure eligibility query           | Pure eligibility query with strict time source | No time reads or state changes              | :white_check_mark: |

### Method under test: `makeMove(Board, Location, Location)`

| Test case                                | System under test                                                                                         | Expected output                                                                                                   | Implemented?       |
| ---------------------------------------- | --------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC156: Automatic draw at 150             | 149→150 quiet move, both colors using supported fixture                                                   | SUCCESS; SEVENTY_FIVE_MOVE_DRAW; no winner; claim unavailable; final turn/history/H/F/EP/rights/captures retained | :white_check_mark: |
| TC157: Existing terminal-rule precedence | At 149 quiet mating, stalemating or material-dead move; existing counter helper seeds a defensive fixture | Checkmate wins over automatic draw; stalemate/material priority preserved                                         | :white_check_mark: |
| TC158: Final deadline boundary           | At 149 final precommit 1 ns positive vs exact expiry or 1 ns overdue                                      | In-time terminal freezes at final sample; expired rejected as TIMEOUT; no move                                    | :white_check_mark: |

### Method under test: `makeMove(Board, Location, Location)` (counter resets and castling)

| Test case                           | System under test                                           | Expected output                                  | Implemented?       |
| ----------------------------------- | ----------------------------------------------------------- | ------------------------------------------------ | ------------------ |
| TC159: Pawn or capture resets count | Pawn move or capture at H=100/149; quiet promotion at H=149 | H=0; eligibility false; no move-count draw       | :white_check_mark: |
| TC160: Castling at threshold        | Quiet castle near threshold with rights intact              | H increments; at 150 auto draw if otherwise live | :white_check_mark: |

### Method under test: `claimFiftyMoveDraw(Board)`

| Test case                           | System under test                                                                   | Expected output                                                                                     | Implemented?       |
| ----------------------------------- | ----------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------- | ------------------ |
| TC161: Accepted claim at final 1 ns | Eligible active White/Black, 1 ns positive at claim, next hypothetical time overdue | Accepted; FIFTY_MOVE_DRAW; one sample; no turn switch; complete state unchanged except status/clock | :white_check_mark: |
| TC162: Expired claim precedence     | Eligible or ineligible claim at exact deadline or 1 ns overdue                      | TIMEOUT has precedence; claim not accepted; winner or draw follows directional material             | :white_check_mark: |
| TC163: Ineligible positive claim    | Ineligible live claim at H=99 before expiry                                         | False; still live and running; no mutation except checkpoint debit                                  | :white_check_mark: |
| TC164: Untimed claim                | Eligible untimed claim at H=100/101/149; prior capture retained                     | Accepted; no reads, no move/history/turn/counter changes                                            | :white_check_mark: |
| TC165: Terminal claim immutability  | Claim after any terminal status; repeat accepted claim                              | False; no read or result change; no further gameplay                                                | :white_check_mark: |

## Task 23: Check and Game Result Display

**Scope:** Nonterminal check indication and localized terminal results. Check does not change game status or clock
ownership.

### Method under test: `getCheckedKingLocation(Board board)`

| Test case                          | System under test                                                   | Expected output                                                                            | Implemented?       |
| ---------------------------------- | ------------------------------------------------------------------- | ------------------------------------------------------------------------------------------ | ------------------ |
| TC166: Safe or missing active king | Standard start or defensive board without active king               | Empty; no mutation or clock read                                                           | :white_check_mark: |
| TC167: Active king in check        | White and Black checked positions; rejected move and legal response | Correct location; rejection preserves check; legal response clears it; no query time reads | :white_check_mark: |
| TC168: Terminal position           | Checked board with each terminal status                             | Empty; existing status and winner retained; no time reads                                  | :white_check_mark: |

## Task 24: Resignation — clock checkpoint regression

**Scope:** Freeze accepted resignations at the existing timeout checkpoint without sampling time again or switching
clock ownership. Exact deadline and overdue attempts remain timeouts. The test-only restart verifies clock ownership;
it does not authorize restarting a terminal game through the GUI.

### Method under test: `resign(Board board, PieceColor resigningColor)`

| Test case                                    | System under test                                                                         | Expected output                                                                                                         | Implemented?       |
| -------------------------------------------- | ----------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC177: Accepted resignation at 1 ns          | Both active colors; either player resigns at 1 ns remaining; unequal prior clock balances | RESIGNED; one checkpoint; positive frozen balance; no move or turn change; subsequent terminal actions do not read time | :white_check_mark: |
| TC178: Clock ownership after resignation     | After accepted resignation, test-only restart at a later instant and debit 1 ns           | Original active clock reaches zero; other balance unchanged; no ownership switch                                        | :white_check_mark: |
| TC179: Exact or overdue resignation deadline | Both active colors; exact zero or 1 ns overdue; either player resigns                     | TIMED_OUT; correct timeout winner; no resignation recorded; frozen clocks and unchanged board/turn/history              | :white_check_mark: |
| TC180: Untimed and repeated resignation      | Untimed game; either resigner; repeat resignation and attempt gameplay                    | RESIGNED once; no time reads; subsequent resignation ALREADY_OVER; GAME_OVER for moves; unchanged result                | :white_check_mark: |

## Task 25: Draw by Agreement

**Scope:** Local two-player mutual consent; a distinct terminal result; exact acceptance checkpoint. No persistent offer
state.

### Method under test: `agreeDraw(Board board)`

| Test case                                  | System under test                                                                    | Expected output                                                                 | Implemented?       |
| ------------------------------------------ | ------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------- | ------------------ |
| TC181: Untimed or paused positive clock    | Both active colors; untimed or paused timed clock; prior legal moves and bookkeeping | True; DRAW_AGREEMENT, empty winner; no time sample or chess-state changes       | :white_check_mark: |
| TC182: Null board                          | Null board while live                                                                | Reject invalid input without clock sample or state changes                      | :white_check_mark: |
| TC183: Positive acceptance boundary        | Both active colors; 1 ns remaining; unequal balances                                 | True; exactly one checkpoint; both balances frozen; no move or ownership change | :white_check_mark: |
| TC184: Exact frozen ownership              | Test-only restart after positive acceptance; advance 1 ns                            | Original active clock reaches zero; other balance unchanged                     | :white_check_mark: |
| TC185: Expired acceptance boundary         | Both active colors; 0 or -1 ns; nonflagging side can or cannot mate                  | False; TIMEOUT; appropriate winner or draw; no agreement or extra read          | :white_check_mark: |
| TC186: Paused expired clock                | Live domain with already exhausted and stopped clock                                 | False; TIMEOUT; no extra time read                                              | :white_check_mark: |
| TC187: Previously terminal                 | Every terminal status including agreement; actual winner fixtures where applicable   | False; no read, no change to outcome, winner or chess state                     | :white_check_mark: |
| TC188: Accepted agreement remains terminal | Repeat agreement, move, claim, resign, evaluate and timeout after acceptance         | Original result retained; no reads or moves; legal destinations/check empty     | :white_check_mark: |

### Method under test: `getLegalDestinations(Board, Location)`

Regression suite: `GameStateQualityTest`. Preserves the existing defensive-list contract used by the controller.

| Test case                               | System under test                                                       | Expected output                                                          | Implemented?       |
| --------------------------------------- | ----------------------------------------------------------------------- | ------------------------------------------------------------------------ | ------------------ |
| TC01-queryIndependence: Rejected source | Empty square, inactive pawn, or terminal game; modify the returned list | Independent mutable result; next query still empty and history unchanged | :white_check_mark: |

### Method under test: `setStatus(Status)`

Regression suite: `GameStateQualityTest`. Uses a deterministic injected time source.

| Test case                         | System under test                             | Expected output                               | Implemented?       |
| --------------------------------- | --------------------------------------------- | --------------------------------------------- | ------------------ |
| TC01-statusInProgress: Live clock | Set IN_PROGRESS while a timed game is running | White clock continues to count down; no pause | :white_check_mark: |

### Method under test: `getMoveHistory()`, `getStatus()`, `getCapturedPieceCount(PieceColor, PieceType)`

| Test case                          | System under test                     | Expected output       | Implemented?                                                                                 |
| ---------------------------------- | ------------------------------------- | --------------------- | -------------------------------------------------------------------------------------------- |
| TC-query-history: Fresh game       | Construct new GameState               | History is empty      | :white_check_mark: — `GameStateTest.getMoveHistory_NewGame_ReturnsEmptyList`                 |
| TC-query-status: Fresh game        | Construct new GameState               | Status is IN_PROGRESS | :white_check_mark: — `GameStateTest.getStatus_NewGame_ReturnsIN_PROGRESS`                    |
| TC-query-capture-count: Fresh game | Query each piece type for both colors | All counts are zero   | :white_check_mark: — `GameStateTest.getCapturedPieceCount_NewGame_ReturnsZeroForBothPlayers` |

### Method under test: `isGameOver()`, `getResignedColor()`

| Test case                      | System under test       | Expected output                    | Implemented?                                                                               |
| ------------------------------ | ----------------------- | ---------------------------------- | ------------------------------------------------------------------------------------------ |
| TC-query-terminal: Agreed draw | Complete draw agreement | Game is over; resigned color empty | :white_check_mark: — `DrawAgreementTest.agreeDraw_LiveNonRunningClock_EndsWithoutSampling` |
