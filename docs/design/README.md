# System design

The [class diagram](chess-system-design.puml) describes the implemented architecture, with selected members rather than a complete API listing. It distinguishes session ownership, controller/domain dependencies and listener callbacks.

## Responsibilities

- `Main` is the Swing entry point and composition root. It selects the locale, opens setup, constructs a fresh `Main.Session`, and configures new-game/rematch callbacks.
- `Main.Session` creates and retains the board, clock, game state, controller and views. `MainView` displays the board and statistics and disposes the session through `GameStatsView`.
- `BoardController` coordinates selection, legal destinations, promotion selection, moves, draw claims, draw consent, resignation and timeout polling. It delegates chess rules to `GameState` and broadcasts state changes through `GameStateListener`. `BoardView` paints the board from controller state and forwards on-board clicks; `GameStatsView` renders clocks, history, results and captured pieces and manages the Swing refresh timer and replay actions.
- `GameState` tracks players, active color, terminal status, castling rights, en passant target, counters, move history and captured-piece counts. It accepts a `Board` as a method argument rather than owning one. It coordinates legal-move filtering, state updates and clock checkpoints. `Board` holds pieces, executes validated move descriptions, detects attacks and supplies independent copies for simulation.
- `Piece` subclasses generate pseudo-legal destinations; `Move`, `RookMovement` and `Location` represent move data; `MoveResult` reports an attempted operation. `GameClock` uses an injected `LongSupplier` for monotonic time and owns the countdown state. `TimeControl` defines the supported presets.
- `I18n` reads resource bundles. Views use localized keys; `LocaleComboBoxItem` reads supported language tags from `i18n/locales.properties`; adding a translated resource bundle and registering its tag extends the language selector without Java changes. `PlayerNameValidator` validates setup inputs. `PlayerState` remains a standalone class from an earlier design ticket; the live game stores castling rights in `GameState` instead.

## Main interactions

1. Startup: `Main` opens language selection, selects the resource bundle, opens `WelcomeView`, validates names and creates the configured session.
2. Move: `BoardView` forwards a click to `BoardController`, which queries legal destinations and delegates an accepted attempt to `GameState`. The domain validates and applies the move, updates counters and evaluates the result; controller notifications refresh both views.
3. Timeout: the statistics view polls the controller, which asks the state to checkpoint the clock and adjudicate expiration. A new terminal result is published to the listeners.
4. Replay: the statistics view invokes the configured session action, releases the timer and listeners, closes the old window and opens setup or creates a fresh session with the previous configuration.

See [Game Rules and Requirements](../requirements/game-rules.md) for supported gameplay behavior.
