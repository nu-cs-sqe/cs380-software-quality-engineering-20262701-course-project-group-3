# BVA Analysis for BoardController

# Author: Sebastian Pacheco

**Scope:** Controller selection, promotion chooser dependency, success-only notifications, and last-move state. Proposed
injectable chooser returns `Optional<PieceType>`; empty means canceled. Use headless controller tests; use EasyMock for
time source.

### Method under test: `handleSquareClick(Location)` (including proposed chooser injection)

| Test case                  | System under test                                                        | Expected output                                                                                                   | Implemented?       |
| -------------------------- | ------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC01: Ordinary move        | Select ordinary pawn and legal destination                               | Chooser not invoked; one move and notification sequence                                                           | :white_check_mark: |
| TC02: Promotion selection  | Select promotable pawn and legal final square; chooser returns KNIGHT    | Chooser once; one promotion move; turn and history listeners each notified once                                   | :white_check_mark: |
| TC03: Cancel or close      | Chooser returns Optional.empty()                                         | No move, no notifications, unchanged domain state; source remains selected for retry                              | :white_check_mark: |
| TC04: Invalid selection    | Injected chooser returns KING or PAWN                                    | No move, no successful-move events; selection retained                                                            | :white_check_mark: |
| TC05: Illegal destination  | Select pinned pawn then rejected final destination                       | No chooser, no move, no successful-move events                                                                    | :white_check_mark: |
| TC06: Timed selection      | Advance mock time during chooser then return valid promotion             | Click and post-dialog checks plus domain entry/final checks; elapsed charged once; opponent runs after acceptance | :white_check_mark: |
| TC07: Timed cancellation   | Advance mock time during chooser and cancel before deadline              | Post-dialog check; no turn switch; elapsed not refunded; selection remains                                        | :white_check_mark: |
| TC08: Last successful move | Make a promotion, then select another square or cancel another promotion | Last move remains prior accepted move; source and destination available for rendering                             | :white_check_mark: |
| TC09: Initial last move    | New controller before any move                                           | No last move available                                                                                            | :white_check_mark: |
| TC10: Failed move result   | Attempt a move that GameState rejects after selection                    | No success notifications; no last-move update                                                                     | :white_check_mark: |

## Task 17: En Passant Capture (#83)

**Scope:** Headless controller integration, capture classification for an empty en passant destination, successful-move
notifications and last-move state. Use real board and game state; EasyMock for listeners and PromotionChooser when
verifying interactions. Account for the initial synchronization callbacks in `addListener()` separately from move
notifications. Pure visual behavior (capture ring, board redraw, last-move highlighting and captured-piece panel) is
verified manually.

**BVA / equivalence partitions:** Selected/unselected source; legal/illegal destination; legal capture onto occupied
square/empty en passant square; quiet move; no promotion prompt for en passant.

### Method under test: `handleSquareClick(Location)`, `isCaptureDestination(Location)` (proposed)

| Test case                                | System under test                                                                                                                            | Expected output                                                                                                                                                                                                                                  | Implemented?       |
| ---------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------ |
| TC11: En passant selection and execution | White e5; Black d7-d5; select e5, then d6                                                                                                    | d6 classified as capture despite empty square; one successful move; updated snapshot/history/captured maps; correct last move; selection cleared; chooser never called; turn and move listeners each notified once after initial synchronization | :white_check_mark: |
| TC12: Capture classification partitions  | Query ordinary legal capture, quiet legal move, illegal destination (including an occupied square), or destination without a selected source | True only for legal capture destinations; false otherwise; board and history unchanged                                                                                                                                                           | :white_check_mark: |

## Task 18: Castling (#84)

**BVA / equivalence partitions:** Legal castling as quiet selection, versus illegal castling not highlighted; both
colors and both sides. Real domain objects with EasyMock PromotionChooser and GameStateListener; distinguish initial
synchronization from notifications after a move.

### Methods under test: `handleSquareClick(Location)`, `isCaptureDestination(Location)`, `getLastMove()`,

`getBoardSnapshot()`

| Test case                                    | System under test                                                                            | Expected output                                                                                                                                                                                                             | Implemented?       |
| -------------------------------------------- | -------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC13: Legal castling selection and execution | Select eligible king and click c- or g-file on home rank; parameterize both colors and sides | Destination present, not a capture; one move/turn notification after synchronization; no chooser call; snapshot moves both pieces; last move king endpoints and correct notation; selection cleared; capture maps unchanged | :white_check_mark: |
| TC14: Illegal castling selection             | Select king with blocked or attacked castle path and click prohibited destination            | Destination absent; no successful move or turn notification; no chooser call; board, history, rights and active player unchanged                                                                                            | :white_check_mark: |

## Task 19 (#85) — `checkTimeout()` and `handleSquareClick(Location)`

**BVA / equivalence partitions:** poll without input; status change/no change; selection/no selection; accepted
move/terminal rejection; chooser choice/cancel and reentrant/no reentrant polling. Use real domain objects, strict
EasyMock time, chooser and listeners. Distinguish listener registration from transition notifications.

| Test case                               | System under test                                                                       | Expected output                                                                                                            | Implemented?       |
| --------------------------------------- | --------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC15: Positive or untimed poll          | Register listener; select piece; poll while positive or untimed                         | No new callbacks; selection retained; no move                                                                              | :white_check_mark: |
| TC16: Timeout poll after completed move | Make prior move/capture; select current piece; advance to deadline; poll twice          | One status callback; no false turn/move callback; selection/destinations cleared; last move, history and captures retained | :white_check_mark: |
| TC17: Late listener                     | Register listener after timeout                                                         | Initial turn/status exactly once; result available; no synthetic move                                                      | :white_check_mark: |
| TC18: Click at deadline                 | No polling yet; click source or selected destination at zero                            | Timeout before chooser/selection/move; one status notification                                                             | :white_check_mark: |
| TC19: Timeout during move validation    | Click valid destination, entry positive, final sample expired                           | One status notification; no turn/move notification; selection cleared                                                      | :white_check_mark: |
| TC20: Terminal successful move          | Controller executes checkmating or stalemating move                                     | One turn and move notification for real move; one terminal status notification; selection cleared                          | :white_check_mark: |
| TC21: Promotion late choice or cancel   | Chooser advances time past deadline without nested poll, returns valid choice or empty  | Timeout; no move/turn; selection cleared; no stale source dereference                                                      | :white_check_mark: |
| TC22: Reentrant promotion timeout       | Mock chooser calls controller.checkTimeout at deadline before returning choice or empty | Single status event; no second event or stale selection; no move                                                           | :white_check_mark: |
| TC23: In-time promotion regression      | Chooser advances time but returns before deadline                                       | One successful promotion; correct charge and notifications; no terminal status event                                       | :white_check_mark: |
| TC24: In-time cancellation regression   | Chooser cancels at positive time                                                        | No move/turn/status event; source stays selected and clock continues                                                       | :white_check_mark: |

## Task 20: Insufficient Material Detection

**Scope:** Terminal capture notifications, selection cleanup, post-draw input and listener synchronization.

### Methods under test: `handleSquareClick(Location location)`, `checkTimeout()`,

`addListener(GameStateListener listener)`

| Test case                                        | System under test                                                      | Expected output                                                                | Implemented?       |
| ------------------------------------------------ | ---------------------------------------------------------------------- | ------------------------------------------------------------------------------ | ------------------ |
| TC25: Terminal capture notification order        | Final capture through selected source and destination; strict listener | Turn then move then one status; selection cleared; last move/captures retained | :white_check_mark: |
| TC26: Post-draw clicks, polls and late listeners | Further clicks/poll; late listener after draw                          | No transition events; late listener initial turn/status only                   | :white_check_mark: |

## Task 21: Fifty-Move and Seventy-Five-Move Rules

**Scope:** Completed-halfmove claims at 100 and automatic draws at 150; existing terminal results and exact deadline
precedence are preserved. No repetition or prospective-move claims.

**BVA / equivalence partitions:** Below/at/above 100; 149/150; quiet move versus pawn move or capture; timed/untimed;
positive, exact-zero and overdue deadlines; live versus terminal.

### Methods under test: `claimFiftyMoveDraw()` and `canClaimFiftyMoveDraw()`

| Test case                        | System under test                                                              | Expected output                                                             | Implemented?       |
| -------------------------------- | ------------------------------------------------------------------------------ | --------------------------------------------------------------------------- | ------------------ |
| TC27: Accepted status-only claim | Eligible selected position; successful claim                                   | One status event, no turn/move; selection cleared; prior last move retained | :white_check_mark: |
| TC28: Rejected claim or timeout  | Ineligible positive claim; expired ineligible/eligible claim; already terminal | No event if live; one TIMEOUT event if new timeout; no duplicate events     | :white_check_mark: |

## Task 23: Check and Game Result Display

**Scope:** Nonterminal check indication and localized terminal results. Check does not change game status or clock
ownership.

### Method under test: `getCheckedKingLocation()`

| Test case                  | System under test                                                                               | Expected output                                                                  | Implemented?       |
| -------------------------- | ----------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------- | ------------------ |
| TC29: Current checked king | Real controller clicks give check, reject an unrelated click and resolve check for either color | Current active king only; no query side effects; selection and history unchanged | :white_check_mark: |

## Task 25: Draw by Agreement

**Scope:** Local two-player mutual consent; a distinct terminal result; exact acceptance checkpoint. No persistent offer
state.

### Method under test: `offerDraw(Predicate<PieceColor> confirmation)`

| Test case                            | System under test                                                                  | Expected output                                                                                                         | Implemented?       |
| ------------------------------------ | ---------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC30: Affirmative consent            | Both active colors; selected legal piece; consent callback true before expiry      | True; correct offerer; selection cleared; exactly one DRAW_AGREEMENT status, no move/turn event                         | :white_check_mark: |
| TC31: Acceptance at expired deadline | Consent returns true with no prior timeout notification; exact or overdue deadline | False; selection cleared; exactly one TIMEOUT status; no fake move or turn                                              | :white_check_mark: |
| TC32: Declined or dismissed offer    | Live selection; callback false                                                     | False; no status event, no clock pause; selection and game retained                                                     | :white_check_mark: |
| TC33: Stale confirmation             | Terminal before offer, or timeout/move during callback, or recursive offer attempt | No extra dialog on terminal/reentrant call; stale consent cannot change current result or position; no duplicate status | :white_check_mark: |
| TC34: Repeated terminal action       | Attempt offer again after a newly agreed draw or timeout                           | False; no callback, sample or additional event                                                                          | :white_check_mark: |

## Task 26: New Game and Rematch

### Methods under test: `deactivate()` and subsequent controller actions

| Test case                    | System under test                                                                                                                         | Expected output                                               | Implemented?       |
| ---------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------- | ------------------ |
| TC35: Deactivated controller | Live selected piece; untimed or paused exact expiry; deactivate repeatedly; attempt moves, resign, claim, offer, timeout and add listener | No mutation, new callback, or clock sample; selection cleared | :white_check_mark: |
| TC36: Stale draw consent     | Deactivation during confirmation, then accept                                                                                             | No agreement or event                                         | :white_check_mark: |
| TC37: Stale promotion choice | Deactivation during promotion chooser, then choose piece                                                                                  | No move, capture or event                                     | :white_check_mark: |

## Final maintenance audit (#111)

**Scope:** Only active pieces with at least one legal destination can be selected. Null clicks are ignored; invalid
squares and repeated source clicks clear selection. A different movable friendly piece replaces the selection. Canceling
promotion remains a distinct interaction that preserves selection. Resignation is immediate for the active player;
terminal actions must not publish duplicate status events.

**BVA / equivalence partitions:** Null versus on-board click; zero versus positive legal destinations; no selection
versus existing selection; same versus different source; both active colors; in-progress versus terminal game. Off-board
coordinates cannot be constructed as `Location`. Use real domain objects and a strict EasyMock listener to verify the
absence of extra events.

| Test case                  | System under test                                                                               | Expected output                                                                                                  | Implemented?       |
| -------------------------- | ----------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC38: Null click           | No selection or selected pawn; null input                                                       | Ignore; preserve selection and game state                                                                        | :white_check_mark: |
| TC39: Unselectable square  | Empty square, opponent piece, or blocked friendly piece; both colors; with or without selection | No selection or destinations; no domain mutation; no callbacks                                                   | :white_check_mark: |
| TC40: Repeated source      | Select pawn, switch to knight, click knight again; both colors                                  | Valid selection switches; repeated click clears both selection and destinations; no move or callbacks            | :white_check_mark: |
| TC41: Repeated resignation | Resign twice or resign after agreed draw; both active colors                                    | Exactly one status notification for the original terminal transition; no result overwrite, no move or turn event | :white_check_mark: |

### Method under test: `handleSquareClick(Location)`

Regression suite: `ControllerQualityTest`. The retirement check inspects the private collection solely to verify resource release.

| Test case                                   | System under test                                                        | Expected output                                                   | Implemented?       |
| ------------------------------------------- | ------------------------------------------------------------------------ | ----------------------------------------------------------------- | ------------------ |
| TC01-staleSelection: Selected piece removed | Select a pawn, remove it from Board, then click former legal destination | No move, no turn change, no history entry                         | :white_check_mark: |
| TC01-deactivateListeners: Retire controller | Register a real listener, then deactivate                                | Controller drops its listener references and ignores later clicks | :white_check_mark: |

### Method under test: `getSelectedLocation()`, `getLegalDestinations()`, `getWinner()`

| Test case                                            | System under test                           | Expected output                                   | Implemented?                                                                                        |
| ---------------------------------------------------- | ------------------------------------------- | ------------------------------------------------- | --------------------------------------------------------------------------------------------------- |
| TC-query-selection: Repeated source                  | Select movable piece then click same source | Selection and destinations empty                  | :white_check_mark: — `BoardControllerTest.handleSquareClick_RepeatedSource_DeselectsWithoutMoving`  |
| TC-query-timeout-winner: Expired clock after capture | Time expires with opponent able to mate     | Winner is White; selection and destinations empty | :white_check_mark: — `BoardControllerTest.checkTimeout_AfterCapture_ClearsSelectionAndNotifiesOnce` |

### Method under test: `getLegalDestinations()` — encapsulation

| Test case                  | System under test                                                        | Expected output                                                                                                                                                        | Implemented?       |
| -------------------------- | ------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC42: Destination snapshot | Empty selection; select a pawn; attempt to clear returned list; deselect | Empty initial snapshot; selected snapshot contains both destinations; modification rejected; internal state unchanged; prior snapshot remains stable after deselection | :white_check_mark: |
