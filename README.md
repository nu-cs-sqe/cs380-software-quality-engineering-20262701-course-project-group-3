# 2D Chess

[![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/main.yml/badge.svg?branch=main)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/main.yml)
[![Missed complexity](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/raw/badges/complexity.svg)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/badge.yml)
[![PIT killed](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/raw/badges/mutation.svg)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/badge.yml)
[![SpotBugs](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/spotbugs.yml/badge.svg?branch=main)](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions/workflows/spotbugs.yml)

A local two-player chess application built with Java 11 and Swing for Northwestern COMP_SCI 380: Software Quality Engineering. The project uses a model-view-controller architecture, automated tests, continuous integration and peer-reviewed pull requests.

## Features

- Standard 8×8 board, all six piece types, legal move highlighting and king-safety validation.
- Pawn promotion, en passant, kingside and queenside castling.
- Turn indicator, captured pieces, move history, last-move and check highlights.
- Untimed, Blitz (3 min), Rapid (10 min) and Classical (60 min) controls.
- Checkmate, stalemate, timeout, insufficient material, fifty-move claims, automatic seventy-five-move draws, resignation and draw by agreement.
- New Game and Rematch after termination; English and French at startup.

See [game rules and requirements](docs/requirements/game-rules.md) for exact behavior and intentional limitations, including repetition draws and exhaustive mate-reachability analysis not being supported.

## Getting started

Install JDK 11 and Git. A graphical desktop is required to play. The included Gradle 8.10 wrapper downloads build dependencies; no separate Gradle installation is necessary.

```bash
git clone https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3.git
cd cs380-software-quality-engineering-20262701-course-project-group-3
./gradlew build
./gradlew run
```

On Windows Command Prompt or PowerShell use `gradlew.bat` or `./gradlew.bat` instead of `./gradlew`. On Unix, run `chmod +x gradlew` if the wrapper is not executable.

### Playing the game

1. Select English or French, then enter distinct names for White and Black and select a time control.
2. White moves first. Click an active player's movable piece, then a highlighted legal destination. Click the selected piece again to deselect.
3. When promoting a pawn, choose a queen, rook, bishop or knight. For castling, select the king and its legal castling destination.
4. Follow the clocks, move history, captures and check indicator. Claim an eligible fifty-move draw, offer a draw, or resign using the available controls. Resignation is immediate; a draw offer requires the opponent's consent.
5. After a result is displayed, select New Game to return to setup or Rematch to reuse the previous configuration.

## Quality and verification

Verified local baseline: [9739d6b156c0f1b0287409d7f792aa91abb559a4](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/commit/9739d6b156c0f1b0287409d7f792aa91abb559a4), December 10, 2026 (Central Time). The badges above report CI status and the latest successfully published measurements on `main`.

| Measure                      | Baseline                                                                                   | Evidence                                                        |
| ---------------------------- | ------------------------------------------------------------------------------------------ | --------------------------------------------------------------- |
| JUnit 5 / EasyMock           | 1,244 passing, 0 failures, errors or skips                                                 | [Automated tests](src/test/java/)                               |
| Required cyclomatic coverage | 667 / 667 covered (100%); 0 missed                                                         | [Badge calculation](build.gradle.kts)                           |
| PIT raw killed-mutant score  | 855 / 863 (99.07%); 0 not covered                                                          | [Mutation analysis](docs/mutation-testing.md)                   |
| Surviving mutants            | 8 with conditional equivalence arguments; 100% of classified non-equivalent mutants killed | [Individual justifications and scope](docs/mutation-testing.md) |
| Checkstyle                   | 0 reported violations                                                                      | [Team configuration](config/checkstyle/)                        |
| SpotBugs                     | 0 reported findings at configured high-confidence threshold                                | [Configuration](build.gradle.kts)                               |

JaCoCo's required-class calculation excludes View classes, Main, enums and the UI widget `TimeControlSelector`. PIT uses the documented proposed scope across domain and UI classes; the instructor has not independently confirmed the additional mutation exclusions or equivalence assumptions. The raw score is not adjusted to hide survivors.

### Reproduce the reports

```bash
./gradlew clean build jacocoTestReport complexityBadge
./gradlew pitest
```

| Report                     | Local output                                |
| -------------------------- | ------------------------------------------- |
| Unit and integration tests | `build/reports/tests/test/index.html`       |
| JaCoCo                     | `build/reports/jacoco/test/html/index.html` |
| Required missed complexity | `build/badges/complexity.json`              |
| PIT                        | `build/reports/pitest/index.html`           |
| Checkstyle                 | `build/reports/checkstyle/`                 |
| SpotBugs                   | `build/reports/spotbugs/`                   |

The Gradle Build and SpotBugs workflows run on pull requests and pushes to `main`. The badge workflow publishes both metric badges and archives the JaCoCo, PIT and test reports on successful runs. See [Actions](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/actions) for workflow results and report artifacts. The numerical targets and individual survivor analysis are reviewed separately; neither coverage nor raw PIT score is a mandatory Gradle threshold.

## Documentation and project evidence

| Topic                                        | Location                                                                                                                                                                                                                                                                                                                                                                                                                         |
| -------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Requirements and acceptance criteria         | [Game rules](docs/requirements/game-rules.md); [setup #3](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/3), [first move #36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/36), [complete game #86](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/86) |
| Architecture and design                      | [System design](docs/design/README.md), [PlantUML class diagram](docs/design/chess-system-design.puml)                                                                                                                                                                                                                                                                                                                           |
| Definition of done / boundary value analysis | [BVA conventions and class-specific cases](docs/bva/README.md), [all BVA files](docs/bva/)                                                                                                                                                                                                                                                                                                                                       |
| Unit and regression testing                  | [Domain tests](src/test/java/domain/), [UI tests](src/test/java/ui/)                                                                                                                                                                                                                                                                                                                                                             |
| Coverage and mutation analysis               | [Gradle configuration](build.gradle.kts), [equivalent-mutant analysis](docs/mutation-testing.md), [quality workflow](.github/workflows/badge.yml)                                                                                                                                                                                                                                                                                |
| Clean Code and team standards                | [Coding standards](docs/coding-standards.md), [instructor feedback](docs/instructor-code-review.md), [Checkstyle rules](config/checkstyle/)                                                                                                                                                                                                                                                                                      |
| Integration testing                          | [Captured pieces](src/test/java/ui/CapturedPiecesIntegrationTest.java), [new game and rematch](src/test/java/ui/NewGameSessionTest.java)                                                                                                                                                                                                                                                                                         |
| Internationalization                         | [Language resources](src/main/resources/i18n/), [locale extension and BVA](docs/bva/I18n.md#adding-another-language-resource-only), [translation tests](src/test/java/domain/locale/LocalizationMaintenanceTest.java)                                                                                                                                                                                                            |
| Planning and progress                        | [Weekly reports](docs/weekly-reports.md), [issues](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues), [final quality audit #111](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/issues/111)                                                                                                                               |
| TDD/BDD, CI and peer review                  | [Development process and evidence](docs/development-process.md), [commits](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/commits/main/), [pull requests](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-3/pulls), [CI workflows](.github/workflows/)                                                                            |

### Integration testing

Two main features have dedicated integration suites using real application components on the Swing event-dispatch thread:

| Feature                  | Test suite                                                                           | Coverage                                                                                                                                              |
| ------------------------ | ------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------- |
| Captured-piece rendering | [CapturedPiecesIntegrationTest](src/test/java/ui/CapturedPiecesIntegrationTest.java) | 8 scenarios across board, game state, controller and player/statistics panels, including normal captures, en passant, promotion and terminal results. |
| New game and rematch     | [NewGameSessionTest](src/test/java/ui/NewGameSessionTest.java)                       | 36 invocations covering session initialization, reset, replay actions, timers, listeners and GUI state.                                               |

### Internationalization

English is the default resource bundle; French is selectable before game setup. To add a language, translate a copy of `messages.properties` into a locale-specific bundle and register its BCP 47 tag in `locales.properties`. No application Java changes are necessary. Follow the [resource-only extension instructions](docs/bva/I18n.md#adding-another-language-resource-only) and verify the translated interface.

## Contributors

- Larry Ling
- Raymond Gu
- Sebastian Pacheco

## Acknowledgements

- Chess artwork: [board](https://commons.wikimedia.org/wiki/File:Chess_Board.svg) and [pieces](https://commons.wikimedia.org/wiki/Category:SVG_chess_pieces) from Wikimedia Commons (see individual asset pages for licensing).
- [Northwestern Color Palette](https://www.northwestern.edu/brand/visual-identity/color-palettes/).
