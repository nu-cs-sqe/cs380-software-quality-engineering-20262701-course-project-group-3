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
- Automatic detection of draws due to insufficient mating material.
- Resignation with winner determination.
- Timeout handling, including insufficient mating material adjudication.
- Game status and winner announcements.

### Player Information
Our implementation includes things such as:

- Display of player names and active player.
- Individual clocks for timed games.
- Captured-piece tracking for both players.
- Move history displayed in algebraic notation.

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
| FR-12 | The system shall maintain and display move history in algebraic notation.               |
| FR-13 | The system shall display the current game status.                                       |
| FR-14 | The system shall support English and French localization.                               |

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
| `PlayerState` | Maintains player-specific state and information during a game.                                          |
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

## ⦿ Testing

### Code Coverage
JaCoCo is configured to automatically generate a code coverage report when running:
```bash
./gradlew.bat test
```
Report: `build/reports/jacoco/test/html/index.html`

Current coverage is incomplete, particularly in `domain.piece` and `domain.state`. No minimum coverage threshold is enforced.
### Mutation Testing
PIT is configured to run mutation testing with:
```bash
./gradlew.bat pitest
```
Report: `build/reports/pitest/index.html`

Mutation testing currently targets the `domain` packages and excludes Swing UI classes. No minimum mutation coverage threshold is enforced.
### Others
- **Checkstyle:** Configured with team-specific rules in `config/checkstyle/`. Both `checkstyleMain` and `checkstyleTest` pass.
- **SpotBugs:** Configured to analyze production and test code. Run `./gradlew.bat spotbugsMain spotbugsTest` to generate HTML reports under `build/reports/spotbugs/`. Only high-priority warnings are reported and treated as build failures. Medium-priority findings are reviewed and addressed as necessary. Before applying this threshold, the analysis identified two remaining medium-priority warnings: an intentional MVC controller reference in `BoardView` and an unused game-status field in `GameState` reserved for upcoming functionality.
- **TDD Violation:** `GameState` was merged into `main` without corresponding tests, violating the required TDD workflow. This historical violation was identified in the [Week 7 instructor code review (PR #23)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pull/23).

## Acknowledgements
1. Images used in the project are under Creative Commons License and can be found at:
    - [board](https://commons.wikimedia.org/wiki/File:Chess_Board.svg)
    - [pieces](https://commons.wikimedia.org/wiki/Category:SVG_chess_pieces)

2. [Northwestern Color Palette](https://www.northwestern.edu/brand/visual-identity/color-palettes/)