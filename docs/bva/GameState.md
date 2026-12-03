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

### Method under test: `leavesKingAttacked(Board board, Color mover, Move move)`

| Test case                               | System under test                                                                                      | Expected output                                                            | Implemented? |
|-----------------------------------------|--------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------|--------------|
| TC01: Move leaves king attacked         | Simulate a move that exposes the mover's king to an opposing pawn or knight                            | Returns `true` because the mover's king is attacked after the move         | ✅           |
| TC02: Move does not leave king attacked | Simulate a move that does not leave the mover's king attacked                                          | Returns `false`                                                            | ✅           |
| TC03: Original board remains unchanged  | Capture a snapshot of the board, call `leavesKingAttacked()`, and compare the original board afterward | The original board remains unchanged because the move is applied to a copy | ✅           |

### Method under test: `filterLegal(Board board, Color mover, List<Move> candidates)`

| Test case                                    | System under test                                                                                   | Expected output                                                                         | Implemented? |
|----------------------------------------------|-----------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------|--------------|
| TC01: Filter a single illegal move           | Provide a candidate list containing one move that leaves the mover's king attacked                  | Returns an empty list because the move is illegal                                       | ✅           |
| TC02: Filter multiple candidate moves        | Provide a candidate list containing both legal and illegal moves                                    | Returns a new list containing only the legal moves                                      | ✅           |
| TC03: No candidate moves leave king attacked | Provide a candidate list containing only legal moves                                                | Returns all candidate moves                                                             | ✅           |
| TC04: Starting position legal moves          | Call `filterLegal()` with all pseudo-legal moves for White from the standard starting position      | Returns all 20 legal moves                                                              | ✅           |
| TC05: Original board remains unchanged       | Capture a snapshot of the board, call `filterLegal()`, and compare the board afterward              | The original board's piece positions remain unchanged                                   | ✅           |
| TC06: Candidate list remains unchanged       | Capture a copy of the candidate list, call `filterLegal()`, and compare the original list afterward | The original candidate list remains unchanged, and the returned list is a separate list | ✅           |

### Method under test: `createMove()`

|                                    | System under test                                           | Expected output                                                                                     | Implemented?       |
|------------------------------------|-------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|--------------------|
| TC01: Valid `from` and `to` inputs | Call: `createMove()` with valid locations                   | new Normal `Move` object is returned, `Move.getFrom()` and `Move.getTo()` return the same locations | :white_check_mark: |
| TC02: Capture piece                | Call: `createMove()` where `to` points to opponent piece    | new Normal `Move` object is returned, `Move.capturedPiece()` returns opponent piece                 | :white_check_mark: |
| TC03: Null `from` input            | Call: `createMove()` with null `from` location              | `IllegalArgumentException` is raised                                                                | :white_check_mark: |
| TC04: Null `to` input              | Call: `createMove()` with null `to` location                | `IllegalArgumentException` is raised                                                                | :white_check_mark: |
| TC05: Empty square                 | Call: `createMove()` where `from` points to an empty square | `IllegalArgumentException` is raised                                                                | :white_check_mark: |
| TC06: Equal moves                  | Two calls to `createMove()` with same inputs,               | returned `Move`'s should be equal                                                                   | :white_check_mark: |

### Method under test: `hasLegalMove(Board board, Color color)`

| Test case                                        | System under test                                                                                                    | Expected output                                                           | Implemented? |
|--------------------------------------------------|----------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------|--------------|
| TC01: White has legal moves at starting position | Call `hasLegalMove(WHITE)` on a standard starting board                                                              | Returns `true` because White has legal moves                              | ✅           |
| TC02: Black has legal moves at starting position | Call `hasLegalMove(BLACK)` on a standard starting board                                                              | Returns `true` because Black has legal moves                              | ✅           |
| TC03: Checkmate position has no legal moves      | Set up a hand-built checkmate position and call `hasLegalMove()` for the checkmated color                            | Returns `false` because the king is in check and no legal moves exist     | ✅           |
| TC04: Stalemate position has no legal moves      | Set up a hand-built stalemate position and call `hasLegalMove()` for the side to move                                | Returns `false` because no legal moves exist and the king is not in check | ✅           |
| TC05: King is in check but has a legal move      | Set up a position where the king is in check but can legally escape or resolve the check, then call `hasLegalMove()` | Returns `true` because at least one legal move exists                     | ✅           |

### Method under test: `evaluatePosition(Board board)`

| Test case                                          | System under test                                                                                                        | Expected output                                                                                         | Implemented? |
|----------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------|--------------|
| TC01: Starting position is in progress             | Call `evaluatePosition()` on a standard starting position                                                                | Status is set to `IN_PROGRESS` because the side to move is not in check and has legal moves             | ✅           |
| TC02: Position results in checkmate                | Set up a checkmate position and call `evaluatePosition()`                                                                | Status is set to `CHECKMATE` because the side to move is in check and has no legal moves                | ✅           |
| TC03: Position results in stalemate                | Set up a stalemate position and call `evaluatePosition()`                                                                | Status is set to `STALEMATE` because the side to move is not in check and has no legal moves            | ✅           |
| TC04: King is in check but has legal moves         | Set up a position where the side to move is in check but has at least one legal move, then call `evaluatePosition()`     | Status is set to `IN_PROGRESS` because at least one legal response exists                               | ✅           |
| TC05: Position is not in check and has legal moves | Set up a position where the side to move is not in check and has at least one legal move, then call `evaluatePosition()` | Status is set to `IN_PROGRESS`                                                                          | ✅           |
| TC06: Check status is derived from the board       | Set up a position where the side to move's king is attacked, then call `evaluatePosition()`                              | The method detects check using `isKingAttacked()` rather than relying on a separately stored check flag | ✅           |

### Method under test: `makeMove()`

|                                                      | System under test                                                                   | Expected output                                                                              | Implemented?       |
|------------------------------------------------------|-------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|--------------------|
| TC01: No piece at `from` Location                    | Call: `makeMove()` where `from` points to an empty square                           | New `NO_PIECE` `MoveResult` object is returned, move not applied, game state unchanged       | :white_check_mark: |
| TC02: `from` Location points to opponent piece       | Call: `makeMove()` where `from` points to a square occupied by an opponent          | New `NOT_YOUR_PIECE` `MoveResult` object is returned, move not applied, game state unchanged | :white_check_mark: |
| TC03: `to` Location points to an invalid destination | Call: `makeMove()` where `to` points to a square impossible to reach                | New `ILLEGAL_MOVE` `MoveResult` object is returned, move not applied, game state unchanged   | :white_check_mark: |
| TC04: `to` Location leaves ally King attacked        | Call: `makeMove()` where move to `to` leaves the King attacked                      | New `ILLEGAL_MOVE` `MoveResult` object is returned, move not applied, game state unchanged   | :white_check_mark: |
| TC05: Game already finished                          | Call: `makeMove()` when the game is already completed                               | New `GAME_OVER` `MoveResult` object is returned, move not applied, game state unchanged      | :white_check_mark: |
| TC05: Valid move made                                | Call: `makeMove()` with valid inputs and game state                                 | New `SUCCESS` `MoveResult` object is returned, move applied, game state changes accordingly  | :white_check_mark: |
| TC05: Valid move made, piece captured                | Call: `makeMove()` with valid inputs and game state, opponent piece located at `to` | New `SUCCESS` `MoveResult` object is returned, move applied, game state changes accordingly  | :white_check_mark: |
