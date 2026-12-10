# BVA Analysis for GameClock

# Author: Sebastian Pacheco

**Scope:** Player timer initialization only. Countdown, switching the active clock, and timeout handling will be
implemented in a later feature. Move increments will not be supported.

**Selected presets:**

| Game mode | Time control | Initial time per player |
|-----------|--------------|-------------------------|
| Untimed   | Unlimited    | -1 seconds (sentinel)   |
| Blitz     | 3\|0         | 180 seconds             |
| Rapid     | 10\|0        | 600 seconds             |
| Classical | 60\|0        | 3,600 seconds           |

### Method under test: `GameClock(int minutesPerPlayer)`

|                              | System under test                        | Expected output                                                                  | Implemented?       |
|------------------------------|------------------------------------------|----------------------------------------------------------------------------------|--------------------|
| TC01: Invalid negative time  | Call: `new GameClock(-1)`                | Throws `IllegalArgumentException`                                                | :white_check_mark: |
| TC02: Untimed boundary       | Call: `new GameClock(0)`                 | Clock is untimed; both players have unlimited time (-1)                          | :white_check_mark: |
| TC03: Smallest positive time | Call: `new GameClock(1)`                 | Both players start with 60 seconds                                               | :white_check_mark: |
| TC04: Blitz preset           | Call: `new GameClock(3)`                 | Both players start with 180 seconds                                              | :white_check_mark: |
| TC05: Rapid preset           | Call: `new GameClock(10)`                | Both players start with 600 seconds                                              | :white_check_mark: |
| TC06: Classical preset       | Call: `new GameClock(60)`                | Both players start with 3,600 seconds                                            | :white_check_mark: |
| TC07: Maximum integer input  | Call: `new GameClock(Integer.MAX_VALUE)` | Both players start with `(long) Integer.MAX_VALUE * 60` seconds without overflow | :white_check_mark: |

### Method under test: `isTimed()`

|                             | System under test                             | Expected output | Implemented?       |
|-----------------------------|-----------------------------------------------|-----------------|--------------------|
| TC08: Untimed game          | Clock: `new GameClock(0)`; call: `isTimed()`  | Returns false   | :white_check_mark: |
| TC09: Minimum positive time | Clock: `new GameClock(1)`; call: `isTimed()`  | Returns true    | :white_check_mark: |
| TC10: Blitz game            | Clock: `new GameClock(3)`; call: `isTimed()`  | Returns true    | :white_check_mark: |
| TC11: Classical game        | Clock: `new GameClock(60)`; call: `isTimed()` | Returns true    | :white_check_mark: |

### Method under test: `getRemainingSeconds(PieceColor color)`

|                                 | System under test                                                    | Expected output                                  | Implemented?       |
|---------------------------------|----------------------------------------------------------------------|--------------------------------------------------|--------------------|
| TC12: Untimed for both colors   | Clock: `new GameClock(0)`; call with WHITE and BLACK                 | Returns -1 for both                              | :white_check_mark: |
| TC13: Minimum positive time     | Clock: `new GameClock(1)`; call with WHITE and BLACK                 | Returns 60 for both                              | :white_check_mark: |
| TC14: Blitz for both colors     | Clock: `new GameClock(3)`; call with WHITE and BLACK                 | Returns 180 for both                             | :white_check_mark: |
| TC15: Rapid for both colors     | Clock: `new GameClock(10)`; call with WHITE and BLACK                | Returns 600 for both                             | :white_check_mark: |
| TC16: Classical for both colors | Clock: `new GameClock(60)`; call with WHITE and BLACK                | Returns 3,600 for both                           | :white_check_mark: |
| TC17: Maximum integer input     | Clock: `new GameClock(Integer.MAX_VALUE)`; call with WHITE and BLACK | Returns `(long) Integer.MAX_VALUE * 60` for both | :white_check_mark: |
| TC18: Invalid null color        | Clock: `new GameClock(3)`; call: `getRemainingSeconds(null)`         | Throws `IllegalArgumentException`                | :white_check_mark: |

### Method under test: `TimeControl.getMinutesPerPlayer()`

|                        | System under test                      | Expected output | Implemented?       |
|------------------------|----------------------------------------|-----------------|--------------------|
| TC19: Untimed preset   | Call on `TimeControl.UNTIMED`          | Returns 0       | :white_check_mark: |
| TC20: Blitz preset     | Call on `TimeControl.BLITZ_3_MIN`      | Returns 3       | :white_check_mark: |
| TC21: Rapid preset     | Call on `TimeControl.RAPID_10_MIN`     | Returns 10      | :white_check_mark: |
| TC22: Classical preset | Call on `TimeControl.CLASSICAL_60_MIN` | Returns 60      | :white_check_mark: |

### Method under test: `start()`, `pause()`, and `getRemainingSeconds(PieceColor color)`

| Test case                      | System under test                                                                         | Expected output                                                                         | Implemented?       |
|--------------------------------|-------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------|--------------------|
| TC23: Countdown not started    | Create `GameClock(3)`; advance 5 seconds without calling `start()`                        | WHITE and BLACK both remain at 180 seconds                                              | :white_check_mark: |
| TC24: Start countdown          | Create `GameClock(3)`; call `start()`; advance 2 seconds                                  | WHITE has 178 seconds; BLACK has 180 seconds                                            | :white_check_mark: |
| TC25: Zero elapsed time        | Call `start()`; query remaining time immediately with zero elapsed time                   | WHITE remains at 180 seconds                                                            | :white_check_mark: |
| TC26: Below first second       | Call `start()`; advance 999 milliseconds                                                  | WHITE remains at 180 seconds                                                            | :white_check_mark: |
| TC27: Exactly one second       | Call `start()`; advance 1,000 milliseconds                                                | WHITE has 179 seconds remaining                                                         | :white_check_mark: |
| TC28: Just above one second    | Call `start()`; advance 1,001 milliseconds                                                | WHITE still has 179 seconds remaining                                                   | :white_check_mark: |
| TC29: Just before expiration   | Call `start()`; advance 179,999 milliseconds                                              | WHITE has 1 second remaining                                                            | :white_check_mark: |
| TC30: Exactly at expiration    | Call `start()`; advance 180,000 milliseconds                                              | WHITE has exactly 0 seconds remaining                                                   | :white_check_mark: |
| TC31: Beyond expiration        | Call `start()`; advance 180,001 milliseconds                                              | WHITE remains at 0 seconds; never negative                                              | :white_check_mark: |
| TC32: Black timer unchanged    | Call `start()`; advance 181 seconds; query BLACK                                          | BLACK still has 180 seconds remaining                                                   | :white_check_mark: |
| TC33: Pause before starting    | Create `GameClock(3)`; call `pause()`; advance 5 seconds                                  | WHITE and BLACK remain at 180 seconds                                                   | :white_check_mark: |
| TC34: Pause active countdown   | Call `start()`; advance 1 second; call `pause()`; advance another 10 seconds              | WHITE remains at 179 seconds while paused                                               | :white_check_mark: |
| TC35: Resume paused countdown  | Start; advance 500 ms; pause; advance 10 seconds; resume; advance 500 ms                  | WHITE has 179 seconds; paused time is excluded and fractional elapsed time is preserved | :white_check_mark: |
| TC36: Repeated start and pause | Start; advance 500 ms; start again; advance 500 ms; pause; advance 5 seconds; pause again | WHITE remains at 179 seconds; repeated calls do not reset or double-count time          | :white_check_mark: |
| TC37: Untimed countdown        | Create `GameClock(0)`; call `start()` and `pause()`; advance time                         | `isTimed()` remains false; WHITE and BLACK both return -1                               | :white_check_mark: |

**Scope:** Extend countdown to both colors; commit elapsed nanoseconds on pause and turn switch; preserve remaining
fractional time, constructor range, and untimed behavior. Move increments, game termination on timeout, and
terminal-game clock shutdown are outside this ticket. TC01–TC37 remain regression cases.

### Method under test: `switchTurn()` and `getRemainingSeconds(PieceColor color)`

| Test case                                    | System under test                                                                                             | Expected output                                                                                           | Implemented?       |
|----------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------|--------------------|
| TC38: White to Black switch                  | Start; advance 2 s; switch; query both; advance 3 s                                                           | At switch `(178, 180)`; afterward `(178, 177)`.                                                           | :white_check_mark: |
| TC39: Black to White switch                  | Start; advance 2 s; switch; advance 3 s; switch; advance 1 s                                                  | At second switch `(178, 177)`; afterward `(177, 177)`.                                                    | :white_check_mark: |
| TC40: Repeated alternating switches          | Start; W 2 s, B 3 s, W 4 s, B 5 s; switch after each interval                                                 | After each switch `(178, 180)`, `(178, 177)`, `(174, 177)`, `(174, 172)`; advance 1 s gives `(173, 172)`. | :white_check_mark: |
| TC41: Zero elapsed at switch                 | Start; switch immediately; advance 1 s                                                                        | At switch `(180, 180)`; afterward `(180, 179)`.                                                           | :white_check_mark: |
| TC42: Consecutive switches at same timestamp | Start; advance 2 s; switch twice without advancing time; advance 1 s                                          | After both switches `(178, 180)`; afterward `(177, 180)`; no extra deduction.                             | :white_check_mark: |
| TC43: Fractional White time across turns     | Start; W 600 ms; switch; B 2 s; switch; W 400 ms                                                              | At first switch `(180, 180)`; at second `(180, 178)`; finally `(179, 178)`.                               | :white_check_mark: |
| TC44: Fractional Black time across turns     | Start; switch immediately; B 600 ms; switch; W 2 s; switch; B 400 ms                                          | At first Black-to-White switch `(180, 180)`; finally `(178, 179)`.                                        | :white_check_mark: |
| TC45: Black just below one second            | Start; switch immediately; advance 999,999,999 ns                                                             | `(180, 180)`.                                                                                             | :white_check_mark: |
| TC46: Black exactly one second               | Start; switch immediately; advance 1,000,000,000 ns                                                           | `(180, 179)`.                                                                                             | :white_check_mark: |
| TC47: Black just above one second            | Start; switch immediately; advance 1,000,000,001 ns                                                           | `(180, 179)`.                                                                                             | :white_check_mark: |
| TC48: Black just before expiration           | Start; switch immediately; advance 179,999,999,999 ns                                                         | `(180, 1)`.                                                                                               | :white_check_mark: |
| TC49: Black exactly at expiration            | Start; switch immediately; advance 180,000,000,000 ns                                                         | `(180, 0)`; `isTimed()` remains true.                                                                     | :white_check_mark: |
| TC50: Black just beyond expiration           | Start; switch immediately; advance 180,000,000,001 ns                                                         | `(180, 0)`; no negative time.                                                                             | :white_check_mark: |
| TC51: Switch after White expiration          | Start; advance 181 s; switch; advance 2 s                                                                     | At switch `(0, 180)`; afterward `(0, 178)`; expired White time is clamped when committed.                 | :white_check_mark: |
| TC52: Switch after Black expiration          | Start; W 2 s; switch; B 181 s; switch; advance 1 s                                                            | At second switch `(178, 0)`; afterward `(177, 0)`.                                                        | :white_check_mark: |
| TC53: One timestamp per running switch       | Start with counting fake supplier; W 2 s; reset call count; switch; inspect call count before querying clocks | Switch reads supplier exactly once; at switch `(178, 180)`; after 1 s `(178, 179)`.                       | :white_check_mark: |

### Method under test: `pause(), start(), switchTurn()` and `getRemainingSeconds(PieceColor color)`

| Test case                                    | System under test                                                                                 | Expected output                                                                    | Implemented?       |
|----------------------------------------------|---------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------|--------------------|
| TC54: Pause during Black turn                | Start; W 2 s; switch; B 3 s; pause; advance 10 s                                                  | `(178, 177)` remains frozen.                                                       | :white_check_mark: |
| TC55: Resume during Black turn               | Start; W 2 s; switch; B 3 s; pause; advance 10 s; start; advance 2 s                              | `(178, 175)`; White does not resume.                                               | :white_check_mark: |
| TC56: Black pause preserves fractional time  | Start; switch immediately; B 500 ms; pause; advance 10 s; start; advance 500 ms                   | `(180, 179)`; paused interval is excluded.                                         | :white_check_mark: |
| TC57: Repeated start and pause on Black turn | Start; switch immediately; B 500 ms; start again; advance 500 ms; pause; advance 5 s; pause again | `(180, 179)`; no lost or double-counted time.                                      | :white_check_mark: |
| TC58: Switch before first start              | Create clock without starting; advance 5 s; switch; advance 5 s; start; advance 2 s               | Both stay 180 before start; afterward `(180, 178)`.                                | :white_check_mark: |
| TC59: Switch while paused                    | Start; W 2 s; pause; advance 5 s; switch; advance 5 s; start; advance 3 s                         | While paused `(178, 180)`; after resume `(178, 177)`; switch does not start clock. | :white_check_mark: |
| TC60: Pause expired Black clock              | Start; switch immediately; advance 181 s; pause; advance 10 s; start; advance 1 s                 | `(180, 0)` throughout pause and resume; `isTimed()` remains true.                  | :white_check_mark: |
| TC61: Untimed switch and lifecycle           | Create `GameClock(0, supplier)`; start; switch twice; advance 10 s; pause; switch; start          | `(-1, -1)` throughout; `isTimed()` false; no exception and no supplier calls.      | :white_check_mark: |

### Method under test: `GameClock(int minutesPerPlayer, LongSupplier nanoTimeSource)` and
`getRemainingSeconds(PieceColor color)`

| Test case                                        | System under test                                                         | Expected output                                                                          | Implemented?       |
|--------------------------------------------------|---------------------------------------------------------------------------|------------------------------------------------------------------------------------------|--------------------|
| TC62: Largest minutes fitting long nanoseconds   | Create clock with 153,722,867 minutes; start; advance 1 s; switch         | Initial both = `153722867 * 60L`; after switch White = initial minus 1, Black = initial. | :white_check_mark: |
| TC63: First minutes exceeding long nanoseconds   | Create clock with 153,722,868 minutes; start; advance 1 s; switch         | Initial both = `153722868 * 60L`; after switch White = initial minus 1, Black = initial. | :white_check_mark: |
| TC64: Maximum constructor input during countdown | Create clock with `Integer.MAX_VALUE`; start; W 1 s; switch; B 2 s; pause | `(Integer.MAX_VALUE * 60L - 1, Integer.MAX_VALUE * 60L - 2)`; no overflow.               | :white_check_mark: |
| TC65: Null injected supplier                     | Create `new GameClock(3, null)`                                           | Throws `NullPointerException` as before.                                                 | :white_check_mark: |

## Task 19: Timeout Detection and Enforcement (#85) — `checkpoint()` and `finishMove(boolean terminal)`

**BVA / equivalence partitions:** timed/untimed; running/paused/not started; White/Black active; remaining
positive/zero/overdue; normal/terminal completion. Use real GameClock and strict EasyMock LongSupplier. For a one-minute
clock use a nonzero start t0, and t0 + 59,999,999,999 / 60,000,000,000 / 60,000,000,001 ns. `checkpoint()` is proposed
to debit elapsed time at one sample, reanchor running time, and stop on zero. `finishMove` is called only after an
accepted final checkpoint and board commitment; no new sample. Legacy low-level switchTurn remains unchanged (TC51–TC52
are not gameplay).

| Test case                                  | System under test                                                                        | Expected output                                                                                                         | Implemented?       |
|--------------------------------------------|------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------|--------------------|
| TC66: Positive boundary                    | Both colors, active clock has 1 ns left                                                  | checkpoint false; active display 1; opponent unchanged; running                                                         | :white_check_mark: |
| TC67: Exact boundary                       | Both colors, remaining 0 ns                                                              | checkpoint true; active 0; both frozen; one source read                                                                 | :white_check_mark: |
| TC68: Overdue boundary                     | Both colors, 1 ns overdue or substantially overdue                                       | checkpoint true; active 0; no negative time; inactive unchanged                                                         | :white_check_mark: |
| TC69: Untimed                              | Strict supplier with no expectations; checkpoint and completion                          | false; both -1; no source reads                                                                                         | :white_check_mark: |
| TC70: Not started or paused positive       | Checkpoint before start and after positive pause; advance time                           | false; no supplier read; remaining unchanged                                                                            | :white_check_mark: |
| TC71: Paused expired / repeated checkpoint | Pause at zero or checkpoint after flag; advance time and checkpoint again                | true; no supplier read; both frozen                                                                                     | :white_check_mark: |
| TC72: In-time completion                   | Running clock; final checkpoint at t; finishMove(false); later read crosses old deadline | No read during finish; exact debit; only opponent decreases from t; no retroactive expiration                           | :white_check_mark: |
| TC73: Fractional accounting                | Repeated positive checkpoints, then finish and later return to mover                     | Fractional elapsed preserved; no refund or double debit                                                                 | :white_check_mark: |
| TC74: Terminal completion                  | Both colors; positive final checkpoint; finishMove(true); advance time                   | Both times frozen at accepted instant; no extra source read                                                             | :white_check_mark: |
| TC75: Paused completion                    | Positive paused or unstarted clock; checkpoint then finishMove(false)                    | No read and no resume; next start runs opponent                                                                         | :white_check_mark: |
| TC76: Long arithmetic                      | Large minute control and a nanoTime wrap across Long.MAX_VALUE to Long.MIN_VALUE         | Positive checkpoint; elapsed subtraction stays correct within nanoTime interval contract; no overflow of stored balance | :white_check_mark: |

## Task 21: Fifty-Move and Seventy-Five-Move Rules

**Scope:** Completed-halfmove claims at 100 and automatic draws at 150; existing terminal results and exact deadline precedence are preserved. No repetition or prospective-move claims.

**BVA / equivalence partitions:** Below/at/above 100; 149/150; quiet move versus pawn move or capture; timed/untimed; positive, exact-zero and overdue deadlines; live versus terminal.

### Method under test: `freezeAtCheckpoint()`

| Test case                            | System under test                                                                                     | Expected output                                                                            | Implemented? |
| ------------------------------------ | ----------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------ | ------------ |
| TC77: Freeze without clock switch    | White/Black running with unequal balances, positive checkpoint; freeze; inspect after later timestamp | No read during freeze; both balances unchanged; restart for test proves original ownership | :white_check_mark:          |
| TC78: Nonrunning and repeated freeze | Untimed, unstarted, paused, repeated freeze                                                           | No reads, no ownership change; no resume                                                   | :white_check_mark:          |

<!-- End Task 21 BVA. -->
<!-- Case IDs above remain reserved. -->
<!-- Later task sections append below. -->
