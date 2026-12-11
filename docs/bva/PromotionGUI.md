# BVA Analysis for Pawn Promotion GUI

# Author: Sebastian Pacheco

**Scope:** Automated Swing component tests where practical; actual modal interaction and visual rendering require manual
verification. Use SwingTestSupport.onEventThread for Swing tests. Timeout enforcement belongs to Task 19; this feature
never pauses or resets a clock to show the dialog.

### Method under test: Promotion dialog / `BoardView` / `GameStatsView.onMoveMade(...)`

| Test case                          | System under test                                                | Expected output                                                                           | Implemented?       |
| ---------------------------------- | ---------------------------------------------------------------- | ----------------------------------------------------------------------------------------- | ------------------ |
| TC01: Choice set                   | Open promotion dialog on legal destination                       | Exactly four choices: queen, rook, bishop, knight; no king/pawn; no default move on close | :white_check_mark: |
| TC02: English strings              | Set English locale, open dialog                                  | Localized title, prompt and all four piece names; no missing-key markers                  | :white_check_mark: |
| TC03: French strings               | Set French locale, open dialog                                   | Localized title, prompt and all four piece names; no missing-key markers                  | :white_check_mark: |
| TC04: Choice mapping               | Select each displayed option in separate attempts                | Maps to corresponding PieceType, including knight                                         | :white_check_mark: |
| TC05: Dialog close/cancel          | Cancel button or window close                                    | No move; previous board and history preserved                                             | :white_check_mark: |
| TC06: Board redraw                 | Complete white and black promotion with each type                | New sprite with chosen type and original color; source empty                              | :white_check_mark: |
| TC07: Legal destination indicators | Select pawn with forward and capture promotions                  | One dot on empty square; one ring on enemy square; no duplicate indicators                | :white_check_mark: |
| TC08: Quiet history                | Complete e7-e8=Q                                                 | Single history cell e7-e8=Q; correct move number                                          | :white_check_mark: |
| TC09: Capture history and sprites  | Complete e7xf8=N capturing Black rook                            | Single history cell e7xf8=N; White captured row shows Black rook                          | :white_check_mark: |
| TC10: Last move highlight          | Complete promotion; select another piece or cancel later attempt | Both original source and destination highlighted; distinct from current selection         | :white_check_mark: |
| TC11: Clock display while choosing | Timed game; leave modal dialog open for multiple seconds         | Active player clock visibly decreases; opponent clock unchanged until accepted            | :white_check_mark: |
| TC12: Untimed game                 | Open and close/select from dialog in untimed game                | Both clock labels remain Untimed (or localized equivalent)                                | :white_check_mark: |

## Task 19 (#85) — Modal timeout integration

**Manual integration partitions:** timeout during modal choice; choice versus cancel; no new timer.

| Test case                                | System under test                                              | Expected output                                                                                   | Implemented?       |
| ---------------------------------------- | -------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------ |
| TC13: Manual late promotion choice       | Keep promotion dialog open until clock expires; choose a piece | Timeout visible; no promotion; board, history, captures and last move retained; selection cleared | :white_check_mark: |
| TC14: Manual late promotion cancellation | Keep promotion dialog open until clock expires; cancel/close   | Same terminal result, no false move or turn, no stale-selection exception                         | :white_check_mark: |
