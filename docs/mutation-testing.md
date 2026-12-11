# Mutation testing: surviving mutant analysis

Baseline: `9739d6b156c0f1b0287409d7f792aa91abb559a4` (local reports after PR #114 merged into main).

- JUnit: 1,244 tests passed; no failures, errors or skips.
- Required JaCoCo cyclomatic complexity (including the documented UI-widget exclusion): 667 covered, 0 missed (100%).
- PIT: 863 generated, 855 killed, 8 survived, 0 not covered. Raw mutation score: 99.07%.
- Checkstyle and SpotBugs: zero reported violations in both production and test reports.

## Measurement scope

PIT includes `domain.*` and `ui.*` production classes and tests. The configured exclusions cover View classes, TimeControlSelector (a UI widget), Main and its nested classes, and enums. These exclusions follow the team's proposed alignment with the course's cyclomatic scope; the mutation exclusions have not been independently confirmed by the instructor. No individual surviving mutant is suppressed. The raw score remains 99.07%.

## Individual surviving mutants

The source lines and bytecode indexes below identify the actual survivors in `build/reports/pitest/mutations.xml` for the baseline. The analysis is conditional on the supported application contract stated below.

| Class and method                           | Line / bytecode index | Mutation                                    | Equivalence argument                                                                                       |
| ------------------------------------------ | --------------------- | ------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `domain.Board.attackedByKing`              | 284 / 35              | `row + direction[0]` → `row - direction[0]` | Reflection across the row axis permutes the eight adjacent offsets; the candidate-square set is unchanged. |
| `domain.Board.attackedByKing`              | 285 / 43              | `col + direction[1]` → `col - direction[1]` | Reflection across the column axis permutes the same set.                                                   |
| `domain.Board.attackedByKnight`            | 262 / 35              | `row + offset[0]` → `row - offset[0]`       | The eight knight offsets are closed under row reflection.                                                  |
| `domain.Board.attackedByKnight`            | 263 / 43              | `col + offset[1]` → `col - offset[1]`       | The eight knight offsets are closed under column reflection.                                               |
| `domain.Board.attackedByPawn`              | 241 / 59              | `col + colOffset` → `col - colOffset`       | The offsets {-1, +1} are exchanged, with the same pawn row and candidate squares.                          |
| `domain.piece.Pawn.getForwardDestinations` | 57 / 50               | `2 * direction` → `2 / direction`           | The private helper receives only -1 or +1, so both integer expressions return -2 or +2 respectively.       |
| `ui.ScalingPanel.applyScale`               | 104 / 29              | `< 0.01` → `<= 0.01`                        | Equality to the binary64 threshold is unreachable for production scales; see numerical argument below.     |
| `ui.ScalingPanel.getScale`                 | 129 / 7               | `lastScale > 0` → `lastScale >= 0`          | The initial value is -1; all subsequently stored production scales are at least 0.5. Zero cannot occur.    |

### Board symmetry

The attack methods return an existential Boolean, not an ordered list. Reflections permute the same offsets, so applying the same board bounds, piece type and attacker-color checks yields the same result for any valid stable board. This argument assumes the published `King.DIRECTIONS` and `Knight.OFFSETS` arrays retain their declared symmetric values; the application does not mutate them. Because Java arrays remain mutable even when references are final, this is not unrestricted public-API equivalence under arbitrary external writes to those arrays. Encapsulation of these constants is a possible follow-up Clean Code improvement; rerun PIT if changed.

### Scaling invariants

The production implementations of `computeScale` (ScalingPanel and the GameStatsView subclass) clamp finite integer-dimension-derived scale factors to at least 0.5. The initial -1 sentinel differs by at least 1.5. For two subsequent positive scales near the threshold, subtraction is exact by Sterbenz's lemma (the scales are within a factor of two). Each binary64 value at or above 0.5 is an integer multiple of 2^-53, so their exact difference is also such a multiple. The binary64 representation of 0.01 equals 5764607523034235 / 2^59, which is not an integer multiple of 2^-53. Equality is therefore impossible. This assumes the production scale contract, not arbitrary subclasses overriding computeScale to return unsupported values.

## Conclusion

Under the supported application contract, the eight survivors have equivalence justifications, giving 855 / (863 - 8) = 100% of classified non-equivalent mutants killed. This adjusted figure is an analysis, not PIT's raw score or an unconditional proof for arbitrary external misuse. The instructor may require a broader mutation scope or stronger encapsulation. Reconcile this document with the final PIT report after any further refactoring; do not reuse obsolete line numbers or counts.
