# Chess Game Rules and Requirements

This document describes the supported local two-player chess game. The primary user stories are [#3](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/3), [#36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/36), and [#86](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/86). See [acceptance audit](acceptance-audit.md) for remaining discrepancies and [BVA](../bva/README.md) for test cases.

The rules below define the supported target behavior. Outstanding discrepancies are explicitly identified in the acceptance audit; this document is not a claim that every criterion has passed verification.

## Game setup

- Two players share one local board. Choose English or French on startup, then enter the White and Black player names (first and second fields, respectively) and time control.
- Names are trimmed before validation, must contain 1–26 characters and at least one ASCII letter or digit, and may contain ASCII letters, digits, spaces, underscores, and periods. Names must differ case-insensitively. Invalid or empty names prevent starting the game and display an error.
- The game uses an 8×8 board; White starts on ranks 1–2 and Black on ranks 7–8. Each side has eight pawns, two rooks, two knights, two bishops, one queen and one king. From a-file to h-file the back rank is rook, knight, bishop, queen, king, bishop, knight, rook.
- White moves first. The board starts with empty move history and captured-piece counts, all four castling rights, no en passant target, halfmove clock 0, fullmove number 1, in-progress status and no winner.
- The available time controls are Untimed (default), Blitz (3 minutes per player), Rapid (10 minutes), and Classical (60 minutes). No time increment or delay is applied.

## Turns, movement and captures

- White and Black alternate successful moves. Only the active player's pieces may move. A move must stay on the board and cannot land on a friendly piece or capture the opposing king. An ordinary capture removes the opposing piece on the destination square.
- A rook moves any number of unobstructed squares horizontally or vertically; a bishop moves along unobstructed diagonals; a queen combines both. A knight moves two squares in one direction and one perpendicular, jumping intervening pieces. A king moves one square in any direction, subject to king safety.
- A pawn moves one square forward to an empty square, or two from its starting rank if both squares are empty. It captures one square diagonally forward. White moves toward rank 8 and Black toward rank 1. En passant and promotion are exceptions described below.
- A move may not leave the moving player's king under attack. When in check, only moves that resolve check are legal. Legal destinations are determined using the board and simulated moves, without modifying the real position.
- Select a movable piece of the active color to highlight it and its legal destinations. Clicking the selected source again clears selection. Clicking another movable friendly piece changes selection; clicking an invalid destination clears selection without a move. Clicking outside the board does nothing.
- A successful move updates the board, history, capture counts, castling rights and counters, switches the active player and evaluates the resulting position. The source and destination of the last successful move remain highlighted until another move succeeds or the session is replaced.
- An invalid move does not change the board, move history, captured pieces, counters, castling rights or active color. Time continues to elapse during timed gameplay and timeout may independently terminate the game.

## Special moves

### Pawn promotion (Task 16)

- A pawn reaching rank 8 (row 0) for White or rank 1 (row 7) for Black must be replaced by a queen, rook, bishop or knight of the same color, chosen by the player. A legal forward advance or diagonal capture may promote.
- Promotion is mandatory on the final rank and prohibited elsewhere. It must not leave the moving king in check.
- The localized selection dialog offers all four types. Canceling or closing it does not commit a move or change turns; if the game remains in progress, selection is preserved. The active clock continues to run and timeout takes precedence over a late choice.
- A promotion counts as one move, records the new type (e.g., `e7-e8=Q` or `e7xf8=N`), and updates capture counts and counters normally.

### En passant (Task 17)

- Immediately after an opposing pawn advances two squares from its starting rank and lands beside a friendly pawn, that friendly pawn may capture it by moving diagonally forward to the skipped square, if the move is otherwise legal.
- The skipped square must be the current en passant target and empty. The captured pawn is removed from its actual square, not the destination. The opportunity expires after the next successful move.
- En passant may not expose the moving king to check. It is recorded as one capture (e.g., `e5xd6`), resets the halfmove clock and switches the active player once.

### Castling (Task 18)

- Both players begin with kingside and queenside rights. Moving a king permanently revokes both rights for that side; moving or capturing an eligible home rook revokes the corresponding right. Returning a piece to its original square does not restore rights.
- Castling requires the king and corresponding friendly rook in their original positions, the appropriate right, and empty squares between them. The king cannot be in check or cross or land on an attacked square. An attacked rook or a square crossed only by the rook does not itself prohibit castling.
- The king moves two files toward the rook and the rook moves to the square crossed by the king. The operation is recorded as a single move (`O-O` or `O-O-O`), increments the halfmove clock and switches the turn once.

## Move history, clocks and counters

- The move history uses numbered White/Black turns with source and destination notation, capture markers, promotion suffixes, and castling notation. Captured pieces appear for the player who captured them, with the opponent's color and actual captured type, including promoted pieces.
- The en passant target is set after every two-square pawn move, even if no capture is available, and cleared after any other successful move. The halfmove clock resets on a pawn move or capture and otherwise increments once. The fullmove number increments only after Black moves.
- In a timed game only the active player's clock counts down. Both players start with the selected duration; a successful nonterminal move transfers clock ownership to the opponent. Untimed games show an untimed indicator. Timed displays use `MM:SS` or `HH:MM:SS` when hours are needed; time never becomes negative.
- Timeout is polled by the GUI and checked during move and terminal-action acceptance. No move may be committed at or after expiration. Confirmation and promotion dialogs do not refund elapsed time.

## Check, results and game termination

- A nonterminal check highlights the active king and displays check status. Check is derived from the board, not stored as a separate terminal status.
- Checkmate occurs when the active king is in check and no legal move exists; the opponent wins. Stalemate occurs when the active player has no legal move but is not in check; neither player wins.
- An expired active clock produces an opponent win unless the supported mating-material analysis identifies insufficient mating material for the opponent, in which case the result is a draw.
- Automatic insufficient-material draws include king versus king, king and a single bishop or knight versus king, and positions containing only kings and same-square-color bishops. King and two knights versus king is not automatically drawn on material alone. The analysis uses actual pieces, including promoted pieces.
- At 100 completed halfmoves without a pawn move or capture, the active player may claim a fifty-move draw. It is not automatic at 100. At 150 such halfmoves, the game automatically draws unless the final move delivers checkmate. Stalemate and insufficient material are also evaluated before the automatic move-count draw. A pawn move or capture removes claim eligibility by resetting the counter.
- The active player may resign immediately; White and Black may each resign during their respective turns. The opponent wins unless the supported material analysis identifies insufficient mating material, in which case the result is a draw. Timeout takes precedence if the active clock expires before resignation is processed. There is no resignation confirmation dialog.
- The active player may offer a draw. The local opponent explicitly accepts or declines in a dialog; an offer alone is not terminal. Acceptance produces a draw only if the game is still in progress and time has not expired. Decline or dismissal does not change turns or board state.
- All terminal results stop the clocks, preserve history, captures and the last move, clear ordinary selection and prevent further moves. Repeated terminal actions must not overwrite a result or publish duplicate completion notifications. The result is displayed in the chosen language.

## New game and rematch

- New Game is available following termination and returns to setup, allowing new names and a different time control. Neither replay action is available during ongoing play; players may end the current game by resignation or draw by agreement.
- Rematch is available after termination and preserves names, assigned colors, time control and locale. Both actions create a fresh board, state, clock, controller and views. All initial-state requirements apply, including cleared highlights, history, captures, en passant target and results, and restored castling rights.
- Retired session timers stop and listeners are released. Old or queued actions must not affect the replacement session.

## Scope and intentional limitations

- Local two-player play only; no network play, computer opponent, saved games, or tournament administration.
- No threefold/fivefold repetition, draw claims based on an intended but not yet played move, exhaustive dead-position or legal mate-reachability analysis, or persistent draw offers across turns. Material-based adjudication is the supported approximation for timeout, resignation and insufficient-material results.
- English and French are selected before setup; live language switching is not supported. Localization extensibility and complete translation coverage are verified separately in the maintenance audit.
- Move history uses the application's coordinate-based algebraic-style notation, not full standard algebraic notation or PGN export.
