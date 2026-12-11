# Coding standards and Clean Code conventions

The project follows the course code-review criteria in [instructor-code-review.md](instructor-code-review.md), including Clean Code Chapters 1–7, 9 and 10. The following conventions supplement the automated checks; a passing linter alone does not establish good design.

## Production code

- Use descriptive, intention-revealing names and consistent chess terminology (`row`, `col`, active color, halfmove clock).
- Use four spaces for indentation, no tabs, braces around control statements, and a maximum of 100 characters per production line as configured in Checkstyle.
- Use UpperCamelCase types, lowerCamelCase methods, parameters and fields, and UPPER_SNAKE_CASE constants. Keep imports explicit and remove unused imports.
- Keep functions cohesive. Extract a helper when a distinct responsibility or repeated rule makes the caller harder to read; avoid splitting methods merely to reduce line count.
- Prefer named constants for domain thresholds and meaningful configuration values. Keep simple coordinate calculations readable without gratuitous abstraction.
- Write comments that explain intent, invariants or non-obvious ordering constraints; avoid comments that merely repeat the code. Keep public contracts and Javadoc accurate.
- Preserve MVC responsibilities: domain objects enforce chess rules, controllers coordinate interactions, and views display state. Do not move game rules into Swing components.
- Preserve invariants through validation and appropriate exceptions. Expose immutable snapshots where callers should not mutate internal state; keep optional results explicit.
- Keep the existing behavior and event ordering during refactoring. Add tests before fixing a discovered behavioral defect.

## Automated tests

- Follow the BVA and equivalence partitioning conventions in [bva/README.md](bva/README.md). Use descriptive names, preferably `method_Condition_ExpectedResult` for new tests, and separate Arrange, Act and Assert logically.
- Use parameterized tests for related partitions, real domain objects for deterministic chess behavior, and EasyMock for injected clocks or relevant collaborator interactions. Avoid sleeps for time-dependent tests.
- Assert meaningful results, state changes, and relevant side effects. Do not add execution-only tests solely to satisfy a metric.
- Keep historical test traceability and use focused regression tests for behavioral defects. Behavior-preserving refactorings rely on the existing passing suite rather than manufacturing a failing test.
- Use Swing's event dispatch thread for GUI integration and release temporary sessions, listeners and timers as appropriate.
- The test-specific Checkstyle exceptions for method naming, assertion imports, line length and overload ordering are documented in `config/checkstyle/suppressions.xml`.

## Verification

Run the project quality gates before opening or merging a PR:

```bash
./gradlew clean test jacocoTestReport complexityBadge
./gradlew build
./gradlew spotbugsMain spotbugsTest
./gradlew pitest
```

Checkstyle uses `config/checkstyle/checkstyle.xml` and `config/checkstyle/suppressions.xml`. SpotBugs reports high-confidence findings under the configured CI policy; this is not a claim that lower-confidence findings cannot exist. Review JaCoCo complexity and PIT results, including any surviving mutants, against the agreed scope and the [mutation analysis](mutation-testing.md).

Changes are reviewed through pull requests; preserve meaningful TDD/BDD evidence and resolve genuine review findings. Follow the repository's existing required CI and peer-review policy. See [development process](development-process.md) for historical evidence and review procedures.
