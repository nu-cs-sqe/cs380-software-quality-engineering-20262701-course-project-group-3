# Final Feature and Requirements Audit (Issue #111)

Baseline: `feature-new-game-rematch` repository snapshot (assumed merged), 55 exported GitHub issues and supplied local quality reports. Source and test review is not a substitute for fresh CI or manual GUI verification. Baseline JUnit: 1,161 tests across 36 classes, 0 failures/errors/skipped. Checkstyle reports contain no violations. The complexity badge reports 49 missed of 673 eligible units; PIT reports 668 killed, 29 survived, 14 uncovered. Coverage remediation belongs to Group 3.

## User story traceability

| Story / issues | Source and test evidence | Assessment |
| --- | --- | --- |
| #3, #5, #6, #11, #13, #14, #8, #15 | WelcomeView, PlayerNameValidator, Board, GameClock, TimeControl, GameStatsView; PlayerNameValidatorTests, BoardTest, GameClockTest, MainTest, GameStatsViewTest | Core setup present; original default-name and random-color alternatives superseded by validated explicit inputs. No separate startup main menu. |
| #36, #37–41, #52–57, #68, #70, #72 | Move, Board, piece subclasses, GameState, GameClock; MoveTest, BoardTest, piece tests, GameStateTest, GameClockTest, BoardControllerTest | Core first-move rules, counters, clock ownership and history present; no increments. Special-move restrictions of older issues superseded. |
| #69, #71 | BoardController, BoardView | Selection fixes supplied in maintenance patches; verify A1 below. |
| #86, #82–85, #88–91, #96 | GameState, Board, GameClock, BoardController, GameStatsView; GameStateTest, BoardTest, CheckStateTest, DrawAgreementTest, DrawAgreementControllerTest, CapturedPiecesIntegrationTest, CheckResultViewTest | Special moves, check, terminal results, capture rendering and draw agreement implemented; material approximation documented. |
| #92 | GameState, BoardController, GameStatsView; ResignationClockTest, GameStateTest | Domain supports either color; active-player immediate GUI resignation is the revised scope; verify notification fix A2. |
| #97 | Main.Session, MainView, GameStatsView, BoardController; NewGameSessionTest | Session replacement/reset and terminal replay present; revised scope A3. |
| #33 | LanguageSelectView, LocaleComboBoxItem, I18n, messages resource bundles; I18nTest, CheckI18nTest | English/French supported after selection; startup strings and locale-list extensibility deferred to Group 5. |

## Functional discrepancies and scope decisions

- **A1 — Selection (#69, #71, #86):** The maintenance patches restrict selection to active pieces with legal destinations, ignore null, clear selection on repeated or invalid clicks, and preserve promotion cancellation. Verify TC38–TC40 and the existing check-indicator regression.
- **A2 — Resignation (#92):** Revised scope permits immediate active-player resignation without a confirmation dialog. The maintenance patch prevents repeated terminal status notifications. Verify TC41 and existing timeout/result tests.
- **A3 — Replay (#97, #86):** Revised scope restricts New Game and Rematch to completed games, matching the existing implementation and tests. No production change is required.

Issue edits were reported by the contributor; the revised live issue bodies and team approval have not been independently verified. A1 and A2 require regression verification; A3 is a scope reconciliation, not a newly implemented feature. Do not close #86 or mark #111 complete merely on the basis of this audit. The original full course rubric and Git history were not included in this audit, and live branch protections/approvals are not verified here.

## Scope decisions and issue reconciliation

The newer #5 validation rule takes precedence over default names in #3. The actual setup assigns White to the first field and Black to the second; no random assignment, separate main menu, or startup cancel-to-menu is implemented. Update #3 accordingly. #36's increment language is obsolete for the supported no-increment presets. #41's special-move rejection was a temporary first-move scope restriction superseded by #82–84. #18 was an earlier design proposal: `GameState` holds the live rights. #85's wording about all possible mating continuations must be qualified by the supported material analysis in #88/#92 and the existing #86 scope. #86 already excludes repetition and exhaustive dead-position detection. No new chess rules are proposed.

## Verification before closing Group 1

- [ ] Review the scope reconciliations above with the team and align current user stories.
- [ ] Verify the TDD fixes for A1 and A2 and the revised scope for A3.
- [ ] Run the complete regression suite on the final branch.
- [ ] Manually test setup/validation and time presets, first move and selection, promotion, en passant and castling, terminal results, immediate resignation/draw confirmation, terminal-only New Game/Rematch and session cleanup in both locales.
- [ ] Review the updated requirements and design for consistency with the final implementation.

Groups 2–7 cover remaining BVA standardization, mutation/complexity, Clean Code, integration/i18n, CI/project management, and final documentation. Do not treat their baseline metrics as final acceptance evidence.
