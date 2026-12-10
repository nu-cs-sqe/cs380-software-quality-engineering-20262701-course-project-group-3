# BVA Analysis for New Game and Rematch GUI

# Author: Sebastian Pacheco

## Task 26: New Game and Rematch

Terminal-only replay; New Game returns to setup; Rematch preserves names, colors and time control. Locale is retained.

### Methods under test: `createSession`, `disposeSession`, replay actions and fresh view/controller

| Test case                         | System under test                                                                  | Expected output                                                                                                                                        | Implemented?       |
|-----------------------------------|------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------|
| TC01: Fresh configuration         | All four time controls; two independent sessions                                   | Correct names, initial board, white turn, independent clocks and objects                                                                               | :white_check_mark: |
| TC02: Fresh clock origin          | Advance old time; start replacement at a later origin                              | Full selected preset; only White counts down; untimed never samples                                                                                    | :white_check_mark: |
| TC03: Dirty previous game         | Capture, move counters, en passant, lost castling rights, agreement or resignation | Fresh history, captures, counters, EP, rights and result; original unchanged                                                                           | :white_check_mark: |
| TC04: Dispose running session     | Live timed/untimed, repeated disposal; stale refresh/start                         | Stop refresh and freeze elapsed clock once; do not adjudicate abandonment                                                                              | :white_check_mark: |
| TC05: Dispose terminal session    | Terminal timed/untimed, repeated disposal                                          | No further clock sample or result mutation                                                                                                             | :white_check_mark: |
| TC06: Replay navigation           | New Game or Rematch after terminal; repeated/queued actions                        | Deactivate old session before window closure; exactly one setup or start callback; duplicate setup submission ignored; rematch preserves configuration | :white_check_mark: |
| TC07: Replay control availability | Live/terminal, configured/unconfigured, both locales                               | Only configured terminal session exposes enabled localized actions                                                                                     | :white_check_mark: |
| TC08: Fresh display               | Dirty old game with capture/check/history; replacement                             | No old capture, history, turn, check, selection or clock leakage                                                                                       | :white_check_mark: |
| TC09: Replacement first move      | All presets, real controller and views                                             | Exactly one move; correct black ownership and history; old result unchanged                                                                            | :white_check_mark: |
| TC10: Manual window navigation    | Actual New Game, Rematch, setup validation, window close, EN/FR                    | Single visible game/setup window; correct inputs, locale, and initial display                                                                          | :white_check_mark: |
| TC11: Manual replay flow          | Timed/untimed terminal outcomes, repeated replay, first move                       | New board and full clock; no stale controls or window; accessible layout                                                                               | :white_check_mark: |
