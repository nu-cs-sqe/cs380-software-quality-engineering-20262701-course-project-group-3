# BVA Analysis for Player Timer GUI Integration

# Author: Sebastian Pacheco

**Scope:** Player timer GUI integration only. Players can select a time control before starting a game and view both
players' initial remaining time. Countdown, pausing, switching the active clock, and timeout handling will be
implemented in a later feature. Move increments will not be supported.

**Selected presets:**

| Game mode | Time control | Initial time per player | Display  |
|-----------|--------------|-------------------------|----------|
| Untimed   | Unlimited    | -1 seconds (sentinel)   | Untimed  |
| Blitz     | 3\|0         | 180 seconds             | 03:00    |
| Rapid     | 10\|0        | 600 seconds             | 10:00    |
| Classical | 60\|0        | 3,600 seconds           | 01:00:00 |

### Method under test: `TimeControlSelector()` and `getSelectedTimeControl()`

|                         | System under test                          | Expected output                                                                 | Implemented?       |
|-------------------------|--------------------------------------------|---------------------------------------------------------------------------------|--------------------|
| TC01: Default selection | Create selector without changing selection | Returns `TimeControl.UNTIMED`                                                   | :white_check_mark: |
| TC02: Available presets | Inspect available dropdown options         | Contains exactly Untimed, Blitz, Rapid, and Classical                           | :white_check_mark: |
| TC03: Display names     | Inspect each dropdown option               | Displays `Untimed`, `Blitz (3 min)`, `Rapid (10 min)`, and `Classical (60 min)` | :white_check_mark: |
| TC04: Change selection  | Select each available time control         | Returns the corresponding selected `TimeControl`                                | :white_check_mark: |
| TC05: Revert selection  | Select Classical, then select Untimed      | Returns `TimeControl.UNTIMED`                                                   | :white_check_mark: |

### Method under test: `ClockTimeFormatter.format(long remainingSeconds)`

|                                      | System under test                             | Expected output                                             | Implemented?       |
|--------------------------------------|-----------------------------------------------|-------------------------------------------------------------|--------------------|
| TC06: Invalid negative time          | Call: `format(-2)`                            | Throws `IllegalArgumentException` with a meaningful message | :white_check_mark: |
| TC07: Untimed boundary               | Call: `format(-1)`                            | Returns `Untimed`                                           | :white_check_mark: |
| TC08: Zero remaining time            | Call: `format(0)`                             | Returns `00:00`                                             | :white_check_mark: |
| TC09: Smallest positive time         | Call: `format(1)`                             | Returns `00:01`                                             | :white_check_mark: |
| TC10: Below one minute               | Call: `format(59)`                            | Returns `00:59`                                             | :white_check_mark: |
| TC11: Exactly one minute             | Call: `format(60)`                            | Returns `01:00`                                             | :white_check_mark: |
| TC12: Below ten minutes              | Call: `format(599)`                           | Returns `09:59`                                             | :white_check_mark: |
| TC13: Exactly ten minutes            | Call: `format(600)`                           | Returns `10:00`                                             | :white_check_mark: |
| TC14: Below one hour                 | Call: `format(3599)`                          | Returns `59:59`                                             | :white_check_mark: |
| TC15: Exactly one hour               | Call: `format(3600)`                          | Returns `01:00:00`                                          | :white_check_mark: |
| TC16: Above one hour                 | Call: `format(3601)`                          | Returns `01:00:01`                                          | :white_check_mark: |
| TC17: Beyond 23 hours                | Call: `format(86400)`                         | Returns `24:00:00` without wrapping hours                   | :white_check_mark: |
| TC18: Maximum supported initial time | Call: `format((long) Integer.MAX_VALUE * 60)` | Returns `35791394:07:00` without overflow                   | :white_check_mark: |

### Method under test: `GameStatsView(String whiteName, String blackName, GameClock clock)`

|                                   | System under test                                                                                  | Expected output                                                                                  | Implemented?       |
|-----------------------------------|----------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|--------------------|
| TC19: Invalid null clock          | Construct with `null` clock                                                                        | Throws `IllegalArgumentException` with a meaningful message                                      | :white_check_mark: |
| TC20: Untimed game                | Construct with `new GameClock(0)`                                                                  | Both players display `Untimed`                                                                   | :white_check_mark: |
| TC21: Blitz game                  | Construct with `new GameClock(3)`                                                                  | Both players display `03:00`                                                                     | :white_check_mark: |
| TC22: Rapid game                  | Construct with `new GameClock(10)`                                                                 | Both players display `10:00`                                                                     | :white_check_mark: |
| TC23: Classical game              | Construct with `new GameClock(60)`                                                                 | Both players display `01:00:00`                                                                  | :white_check_mark: |
| TC24: Existing player information | Construct with valid player names; call `onTurnChanged()`                                          | Player names and colors remain visible, and the current-player label displays the correct player | :white_check_mark: |
| TC25: Selected preset integration | For each `TimeControl`, initialize `GameClock` with its minute value and construct `GameStatsView` | Both players display the correct and equal initial times for all four presets                    | :white_check_mark: |

### Method under test: `GameStatsView` countdown refresh and `Main.startGame()`

| Test case                           | System under test                                                                | Expected output                                                              | Implemented?       |
|-------------------------------------|----------------------------------------------------------------------------------|------------------------------------------------------------------------------|--------------------|
| TC26: Automatic countdown startup   | Start a Blitz game through `Main.startGame()`; allow time to elapse              | White's countdown starts automatically without user interaction              | :white_check_mark: |
| TC27: Below first display change    | Start Blitz countdown; advance 999 milliseconds; refresh GUI                     | WHITE displays `03:00`; BLACK displays `03:00`                               | :white_check_mark: |
| TC28: First countdown update        | Start Blitz countdown; advance 1,000 milliseconds; trigger scheduled GUI refresh | WHITE displays `02:59` automatically                                         | :white_check_mark: |
| TC29: Black display unchanged       | Start Blitz countdown; advance 2 seconds; refresh GUI                            | WHITE displays `02:58`; BLACK displays `03:00`                               | :white_check_mark: |
| TC30: Paused countdown display      | Start; advance 1 second; pause; advance 5 more seconds; refresh GUI              | WHITE continues displaying `02:59`                                           | :white_check_mark: |
| TC31: Resumed countdown display     | Pause at 179 seconds remaining; resume; advance 1 second; refresh GUI            | WHITE displays `02:58`; BLACK still displays `03:00`                         | :white_check_mark: |
| TC32: Just before expiration        | Start Blitz countdown; advance 179 seconds; refresh GUI                          | WHITE displays `00:01`                                                       | :white_check_mark: |
| TC33: Exactly at expiration         | Start Blitz countdown; advance 180 seconds; refresh GUI                          | WHITE displays `00:00`; BLACK displays `03:00`                               | :white_check_mark: |
| TC34: Beyond expiration             | Start Blitz countdown; advance 181 seconds; refresh GUI                          | WHITE remains at `00:00`; no negative or invalid display                     | :white_check_mark: |
| TC35: Untimed game integration      | Start an Untimed game; advance time; refresh GUI                                 | Both labels remain `Untimed`; no countdown refresh timer is activated        | :white_check_mark: |
| TC36: Window disposal stops updates | Start a timed game; close or dispose of the game window                          | The GUI refresh timer stops and no further clock-label updates are scheduled | :white_check_mark: |

**Scope:** Verify both existing GUI labels reflect the same shared clock after successful moves. No changes to polling
interval, formatting, selection, or board rendering. Existing TC01–TC36 remain regression cases.

### Method under test: `GameStatsView.refreshClocks()`,
`Main.createStartedClock(TimeControl timeControl, LongSupplier nanoTimeSource)` and
`GameState.makeMove(Board board, Location from, Location to)`

| Test case                                           | System under test                                                                                                                                        | Expected output                                                                              | Implemented?       |
|-----------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|--------------------|
| TC37: First legal move switches displayed countdown | On EDT, create started Blitz clock with `Main.createStartedClock`; inject same clock into GameState and GameStatsView; W 2 s, play e2-e4; B 3 s; refresh | White `Time: 02:58`; Black `Time: 02:57`; move `SUCCESS`.                                    | :white_check_mark: |
| TC38: Second legal move resumes White display       | Same shared clock setup; W 2 s, e2-e4; B 3 s, e7-e5; W 1 s; refresh                                                                                      | White `Time: 02:57`; Black `Time: 02:57`; both moves `SUCCESS`.                              | :white_check_mark: |
| TC39: Black expiration display boundary             | Start Blitz; switch immediately; advance 179,999,999,999 ns; refresh; advance 1 ns; refresh; advance 1 ns; refresh                                       | Black `Time: 00:01`, then `Time: 00:00`, then `Time: 00:00`; White `Time: 03:00` throughout. | :white_check_mark: |
| TC40: Untimed move preserves display                | Create shared untimed clock, state and view; start clock and view updates; play e2-e4; advance 5 s; refresh                                              | Both labels `Time: Untimed`; no refresh timer running; move `SUCCESS`.                       | :white_check_mark: |

## Task 19 (#85) — Clock polling and terminal display

**BVA / equivalence partitions:** existing 200 ms timer, integrated controller versus legacy view-only constructor, both
colors, win/draw, timed/untimed, EN/FR. New tests use deterministic EasyMock time and EDT calls; manual evidence rows
are separate.

| Test case                                          | System under test                                                                                             | Expected output                                                                                                 | Implemented?       |
|----------------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------|--------------------|
| TC41: Integrated timeout refresh                   | Wire real controller/view; invoke actual refresh callback at zero with no click                               | TIMEOUT; correct winner label; final clock values; timer stopped                                                | :white_check_mark: |
| TC42: Positive integrated refresh                  | Refresh at 1 ns positive; timed timer active                                                                  | IN_PROGRESS; 00:01 active display; timer remains running                                                        | :white_check_mark: |
| TC43: Localized timeout draw                       | Both locales; integrated live timeout with insufficient nonflagging material and sufficient flagging material | Localized draw and clock labels; no winner displayed; frozen times                                              | :white_check_mark: |
| TC44: Terminal move display                        | Integrated timed checkmate and stalemate                                                                      | Correct localized status/result; final clock values; timer stopped                                              | :white_check_mark: |
| TC45: Unequal constructor clocks                   | Construct view after White spent time                                                                         | White label reads White time; Black label reads Black time                                                      | :white_check_mark: |
| TC46: Terminal start and disposal                  | Attempt to start refresh after termination; dispose window                                                    | No terminal timer restart; existing disposal behavior preserved                                                 | :white_check_mark: |
| TC47: Manual timer and board repaint               | Shortest preset, select piece and wait for flag without clicking; both colors                                 | Timer detects flag; selection/dots cleared visually; last highlight/history/captures retained; no further moves | :white_check_mark: |
| TC48: Manual timed terminal and untimed regression | Timed checkmate/stalemate; untimed moves; English/French                                                      | Final result and clocks correct; untimed unaffected; capture screenshot evidence                                | :white_check_mark: |

## Task 20: Insufficient Material Detection

**Scope:** Localized terminal result and preservation of final clock, history and capture displays.

### Methods under test: `onGameStatusChanged(Status status)`, `refreshClocks()`

| Test case                                          | System under test                                           | Expected output                                                                         | Implemented?       |
|----------------------------------------------------|-------------------------------------------------------------|-----------------------------------------------------------------------------------------|--------------------|
| TC49: Localized material draw and terminal display | Integrated final capture; English/French; timed and untimed | Localized draw, no winner; timer stopped; final labels/history/capture display retained | :white_check_mark: |

## Task 21: Fifty-Move and Seventy-Five-Move Rules

**Scope:** Completed-halfmove claims at 100 and automatic draws at 150; existing terminal results and exact deadline precedence are preserved. No repetition or prospective-move claims.

**BVA / equivalence partitions:** Below/at/above 100; 149/150; quiet move versus pawn move or capture; timed/untimed; positive, exact-zero and overdue deadlines; live versus terminal.

### Methods under test: `onTurnChanged()`, `onGameStatusChanged()` and claim button action

| Test case                      | System under test                                         | Expected output                                                                      | Implemented? |
| ------------------------------ | --------------------------------------------------------- | ------------------------------------------------------------------------------------ | ------------ |
| TC50: Claim button eligibility | Initial/99, 100/101, reset by pawn, 150 or other terminal | Disabled, enabled, disabled, disabled respectively; controller-less constructor safe | :white_check_mark:          |
| TC51: Claim button deadline    | Click enabled button before deadline vs at deadline       | Draw vs timeout; history/captures unchanged; clock timer stops; no fake move         | :white_check_mark:          |
| TC52: Localized draw results   | English/French fifty and seventy-five results             | Distinct localized reason, no winner; final labels frozen                            | :white_check_mark:          |

<!-- End Task 21 BVA. -->
<!-- Case IDs above remain reserved. -->
<!-- Later task sections append below. -->
