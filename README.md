# 2D Chess

![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/main.yml/badge.svg?branch=main)

![Missed complexity](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/raw/badges/complexity.svg)

![SpotBugs](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/spotbugs.yml/badge.svg?branch=main)

![PIT Mutation Testing](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/pitest.yml/badge.svg?branch=main)

## ⦿ Contributors
- Larry Ling
- Raymond Gu
- Sebastian Pacheco

## ⦿ Dependencies
- JDK 11
- JUnit 5.10
- Gradle 8.10
- Swing
- JaCoCo
- PIT Gradle Plugin 1.19.0
- Checkstyle 10.21.0
- SpotBugs Gradle Plugin 6.5.13 (SpotBugs 4.10.5)

## ⦿ Project Features

This project has an interactive chessboard with selectable pieces and highlighted legal moves. It supports standard chess
piece movement including pawn promotion, castling, en passant, etc.

### Game Management
Our implementation includes things such as:

- Automatic detection of checkmate and stalemate.
- Automatic detection of draws due to insufficient mating material and the seventy-five-move rule.
- Fifty-move draw claims and draws by mutual agreement.
- New Game and Rematch after game termination.
- Resignation with winner determination.
- Timeout handling, including insufficient mating material adjudication.
- Game status and winner announcements.

### Player Information
Our implementation includes things such as:

- Display of player names and active player.
- Individual clocks for timed games.
- Captured-piece tracking for both players.
- Move history displayed in coordinate-based algebraic-style notation.

### User Interface
Our implementation includes things such as:

- Graphical interface built with Java Swing. 
- Board, player information, clocks, and move history displayed in a unified window. 
- Board and panel scaling when the window is resized. 
- English and French localization.

## ⦿ Setup Instructions
Use the included Gradle Wrapper to build the application:

### Build
**macOS / Linux**:

> ./gradlew build

**Windows**:

> gradlew.bat build

### Run Application
To launch the chess application in a graphical window, use the following:

**macOS / Linux**:

> ./gradlew run

**Windows**:

> gradlew.bat run

### Running Tests

**macOS / Linux**:

> ./gradlew test

**Windows**:

> gradlew.bat test

## Playing the Game

Choose English or French at startup, enter the player names, and select Untimed, Blitz (3 minutes), Rapid (10 minutes), or Classical (60 minutes). White moves first. Click an active player’s movable piece, then a highlighted destination. Select a promotion piece when prompted. During play, eligible players can claim a draw, offer a draw, or resign on their turn. After termination, use New Game or Rematch. See the [game rules](docs/requirements/game-rules.md) for detailed behavior.

## Software Requirements
The application provides a graphical, two-player chess experience. Players can make legal moves, manage timed games, view move history, and receive notifications when a game reaches a terminal state.

### Functional Requirements

| ID    | Requirement                                                                             |
|-------|-----------------------------------------------------------------------------------------|
| FR-01 | The system shall display a standard chessboard.                                         |
| FR-02 | The system shall allow players to select pieces and make legal moves.                   |
| FR-03 | The system shall reject illegal moves.                                                  |
| FR-04 | The system shall support captures, castling, en passant, and pawn promotion.            |
| FR-05 | The system shall prevent moves that leave the player's king in check.                   |
| FR-06 | The system shall alternate turns between White and Black.                               |
| FR-07 | The system shall detect checkmate and stalemate.                                        |
| FR-08 | The system shall detect draws caused by insufficient mating material.                   |
| FR-09 | The system shall support player resignation and determine the resulting winner or draw. |
| FR-10 | The system shall support timed games and detect timeouts.                               |
| FR-11 | The system shall display player names, clocks, and captured pieces.                     |
| FR-12 | The system shall maintain and display move history in coordinate-based notation.               |
| FR-13 | The system shall display the current game status.                                       |
| FR-14 | The system shall support English and French localization.                               |
| FR-15 | The system shall support fifty-move claims, automatic seventy-five-move draws and draws by agreement. |
| FR-16 | The system shall support New Game and Rematch after termination. |
| FR-17 | The system shall allow additional locales through resource files without Java source changes. |

### Non-Functional Requirements

| ID     | Requirement                                                                                             |
|--------|---------------------------------------------------------------------------------------------------------|
| NFR-01 | The application shall provide an intuitive graphical interface.                                         |
| NFR-02 | The application shall maintain consistent board and panel layouts when resized.                         |
| NFR-03 | The application shall use modular components to separate game logic from presentation logic.            |
| NFR-04 | The application shall validate moves reliably according to chess rules.                                 |
| NFR-05 | The application shall provide automated tests for important game functionality and boundary conditions. |
| NFR-06 | The application shall support execution using Java 11.                                                  |
| NFR-07 | The application shall provide clear feedback when a game ends.                                          |

## ⦿ Design

The chess application uses a layered architecture that separates chess logic, game-state management, and user-interface functionality.

The main layers are:

- **Domain Layer:** Represents the chessboard, pieces, locations, and chess rules.
- **Game State Layer:** Manages the progress of a game, including turns, clocks, and terminal states.
- **Controller Layer:** Connects the game logic to the user interface and processes player interactions.
- **Presentation Layer:** Displays the chessboard, player information, clocks, and move history.

### Domain Layer
The domain layer contains the core objects used to represent a chess game. The main components include:

| Component                                           | Responsibility                                                                           |
|-----------------------------------------------------|------------------------------------------------------------------------------------------|
| `Board`                                             | Maintains piece positions and provides operations for accessing and modifying the board. |
| `Piece`                                             | Defines common behavior and properties shared by chess pieces.                           |
| `Pawn`, `Rook`, `Knight`, `Bishop`, `Queen`, `King` | Implement movement rules for their respective piece types.                               |
| `Location`                                          | Represents a position on the chessboard.                                                 |
| `PieceColor`                                        | Represents the color of a chess piece.                                                   |
| `PieceType`                                         | Identifies the type of chess piece.                                                      |

### Game State Layer
The game state layer manages the overall progress of a chess game. The main components include:

| Component     | Responsibility                                                                                          |
|---------------|---------------------------------------------------------------------------------------------------------|
| `GameState`   | Tracks the active player, game status, and terminal conditions.                                         |
| `PlayerState` | Standalone player-state model from an earlier design; live castling rights are managed by `GameState`. |
| `Move`        | Represents a chess move, including its source, destination, moved piece, and relevant move information. |
| `MoveResult`  | Represents the outcome of an attempted game action.                                                     |

### Controller Layer

`BoardController` coordinates interactions between the presentation layer and the underlying game logic.

Its responsibilities include:

- Processing player clicks on chessboard squares.
- Managing piece selection and legal move destinations.
- Requesting move validation and execution.
- Checking for timeouts.
- Notifying registered listeners when the active player, board, or game status changes.
- Handling player resignation.

### Presentation Layer

The presentation layer uses Java Swing to provide the graphical interface. The main components are:

| Component       | Responsibility                                                       |
|-----------------|----------------------------------------------------------------------|
| `MainView`      | Creates and organizes the main application window.                   |
| `GameStatsView` | Displays game status, player information, clocks, and move history.  |
| `PlayerPanel`   | Displays player-specific information, including captured pieces.     |
| `BoardView`     | Displays the chessboard and allows players to interact with squares. |

## ⦿ Coding Standards

The project follows consistent Java coding conventions to improve readability, maintainability, and collaboration.

### Language and Formatting

- **Java Version:** The project uses Java 11.
- **Indentation:** Use consistent indentation throughout Java source files.
- **Naming Conventions:**
   - Classes and interfaces use `PascalCase`.
   - Methods and variables use `camelCase`.
   - Constants use `UPPER_SNAKE_CASE`.
- **Formatting:** Keep code consistently formatted and avoid unnecessarily long or complicated methods.
- **Imports:** Use explicit imports rather than wildcard imports.

### Automated Code Quality Checks

The project uses automated tools to help enforce coding and quality standards:

| Tool       | Purpose                                                 |
|------------|---------------------------------------------------------|
| Checkstyle | Enforces configured Java coding conventions.            |
| SpotBugs   | Identifies potential bugs and suspicious code patterns. |
| JaCoCo     | Measures automated test coverage.                       |
| PIT        | Evaluates test effectiveness through mutation testing.  |

## ⦿ Testing and Quality

Verified baseline: `9739d6b` (December 10, 2026). Production code, tests, and Gradle quality configuration are unchanged in `8e1ffe4`.

| Quality measure | Verified result |
|---|---|
| JUnit | 1,244 passed; zero failures, errors or skips |
| Required JaCoCo cyclomatic complexity | 667 covered, 0 missed (100%) |
| Raw PIT mutation score | 855/863 killed (99.07%); 8 survivors, 0 not covered |
| Checkstyle | Zero reported violations |
| SpotBugs | Zero reported findings at the configured high-confidence level |

Reproduce the reports from the repository root (use `gradlew.bat` instead of `./gradlew` in Windows Command Prompt):

```bash
./gradlew clean test jacocoTestReport complexityBadge
./gradlew build
./gradlew pitest
```

- JaCoCo: `build/reports/jacoco/test/html/index.html`
- PIT: `build/reports/pitest/index.html` and `build/reports/pitest/mutations.xml`
- JUnit: `build/reports/tests/test/index.html`
- Checkstyle and SpotBugs: `build/reports/checkstyle/` and `build/reports/spotbugs/`

The Gradle build, SpotBugs and PIT workflow badges indicate CI execution status; the missed-complexity badge reports the configured JaCoCo metric. The PIT workflow does not enforce a minimum mutation score; inspect the mutation report and [survivor analysis](docs/mutation-testing.md).

### Integration Testing

Two main features are covered by integration suites using application components:

| Feature | Test suite |
|---|---|
| Captured-piece rendering and synchronization after moves | [CapturedPiecesIntegrationTest](src/test/java/ui/CapturedPiecesIntegrationTest.java) |
| New Game and Rematch, including state reset and resource lifecycle | [NewGameSessionTest](src/test/java/ui/NewGameSessionTest.java) |

### Internationalization

English and French are selectable at startup. To add another language, translate the root bundle (`messages.properties`) into a new locale-specific bundle and register its language tag in [`locales.properties`](src/main/resources/i18n/locales.properties). No existing Java code changes are required. The [localization documentation](docs/bva/I18n.md#adding-another-language-resource-only) explains the procedure; [LocalizationMaintenanceTest](src/test/java/domain/locale/LocalizationMaintenanceTest.java) verifies resource-based registration and translation consistency.

## Special Decisions and Exceptions

- **Cyclomatic coverage:** View classes, Main (including its nested session), and enum classes are excluded as specified by the coverage rubric. `TimeControlSelector` (including its renderer) is treated as a View because it extends Swing's `JComboBox` and handles presentation and selection rather than chess rules. No required complexity units are missed under this classification.
- **Mutation testing:** PIT includes domain and UI production code and tests, with View, Main and enum exclusions aligned to the team's interpretation of the coverage scope. The eight surviving mutants have individual equivalence arguments under the supported application contract, including symmetric attack offsets and scaling invariants. The raw score is 99.07%; the classified non-equivalent score is 100% under these assumptions. No individual mutant is suppressed. The mutation exclusions and equivalence assumptions are detailed in [mutation testing](docs/mutation-testing.md).
- **Gameplay scope:** Local two-player chess only. Repetition-based draws, prospective fifty-move claims, exhaustive dead-position and mate-reachability analysis, persistent draw offers, and tournament administration are outside the supported scope. Timeout and resignation use material-based adjudication. Resignation is immediate for the active player; New Game and Rematch are available only after termination. Move history uses coordinate-based notation rather than full SAN or PGN. See [game rules and limitations](docs/requirements/game-rules.md#scope-and-intentional-limitations).
- **Static analysis:** SpotBugs reports high-confidence findings; zero reported findings does not imply zero findings at all confidence levels.
- **Development process:** Early `GameState` code was merged without corresponding tests, a historical TDD violation discussed in [Week 7 feedback (PR #23)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pull/23). The team addressed the feedback in [issue #30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/30) and subsequently added tests and documented TDD work. This exception is retained for transparency. Weekly reporting was required from Week 4; no completed entries were recorded in Week 3.

## Documentation and Development Evidence

| Resource | Location |
|---|---|
| Detailed requirements and supported rules | [Game rules](docs/requirements/game-rules.md) |
| Architecture and design | [System design](docs/design/README.md), [PlantUML diagram](docs/design/chess-system-design.puml) |
| Boundary value analysis and equivalence partitions | [BVA directory](docs/bva/) |
| Automated tests | [Test source](src/test/java/) |
| Mutation testing and equivalence analysis | [Mutation testing](docs/mutation-testing.md) |
| Team standards and Clean Code conventions | [Coding standards](docs/coding-standards.md), [Checkstyle configuration](config/checkstyle/) |
| Instructor review | [Feedback](docs/instructor-code-review.md), [Week 7 PR](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pull/23) |
| Weekly planning and progress | [Weekly reports](docs/weekly-reports.md) |
| CI configuration and results | [Workflows](.github/workflows/), [Actions](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions) |
| Project management and peer review | [Issues](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues), [Pull requests](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pulls) |

The team uses issue-based task planning, protected `main` with required PR approval, and automated CI checks. Representative development history includes [pawn promotion (PR #93)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pull/93), [clock switching (PR #79)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pull/79), [new game and rematch (PR #110)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pull/110), and [final quality audit (PR #114)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pull/114). These retain BVA, incremental test/implementation, and peer-review history.

## Acknowledgements
1. Images used in the project are under Creative Commons License and can be found at:
    - [board](https://commons.wikimedia.org/wiki/File:Chess_Board.svg)
    - [pieces](https://commons.wikimedia.org/wiki/Category:SVG_chess_pieces)

2. [Northwestern Color Palette](https://www.northwestern.edu/brand/visual-identity/color-palettes/)