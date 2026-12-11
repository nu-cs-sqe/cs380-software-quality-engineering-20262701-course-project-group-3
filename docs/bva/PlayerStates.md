# BVA Analysis for PlayerState

**Author**: Raymond Gu

**Scope:** The `PlayerState` class currently stores player states that cannot be derived from only looking at the
board. Future features may extend this class and track additional features.

### Constructor: `PlayerState()`

| Test case                               | System under test         | Expected output                                    | Implemented?       |
| --------------------------------------- | ------------------------- | -------------------------------------------------- | ------------------ |
| TC01-PlayerState: New player can castle | Call: `new PlayerState()` | Kingside and queenside eligibility are both `true` | :white_check_mark: |

### Method under test: `getCastleKingsideEligible`

| Test case                                                      | System under test                                                     | Expected output | Implemented?       |
| -------------------------------------------------------------- | --------------------------------------------------------------------- | --------------- | ------------------ |
| TC01-getCastleKingsideEligible: Initial state                  | Call: `new PlayerState().getCastleKingsideEligible()`                 | Returns `true`  | :white_check_mark: |
| TC02-getCastleKingsideEligible: After kingside revoked         | Call: `getCastleKingsideEligible()` after `revokeKingsideCastling()`  | Returns `false` | :white_check_mark: |
| TC03-getCastleKingsideEligible: Unaffected by queenside revoke | Call: `getCastleKingsideEligible()` after `revokeQueensideCastling()` | Returns `true`  | :white_check_mark: |

### Method under test: `getCastleQueensideEligible`

| Test case                                                      | System under test                                                      | Expected output | Implemented?       |
| -------------------------------------------------------------- | ---------------------------------------------------------------------- | --------------- | ------------------ |
| TC01-getCastleQueensideEligible: Initial state                 | Call: `new PlayerState().getCastleQueensideEligible()`                 | Returns `true`  | :white_check_mark: |
| TC02-getCastleQueensideEligible: After queenside revoked       | Call: `getCastleQueensideEligible()` after `revokeQueensideCastling()` | Returns `false` | :white_check_mark: |
| TC03-getCastleQueensideEligible: Unaffected by kingside revoke | Call: `getCastleQueensideEligible()` after `revokeKingsideCastling()`  | Returns `true`  | :white_check_mark: |

### Method under test: `revokeKingsideCastling`

| Test case                                           | System under test                                                 | Expected output                                           | Implemented?       |
| --------------------------------------------------- | ----------------------------------------------------------------- | --------------------------------------------------------- | ------------------ |
| TC01-revokeKingsideCastling: Revoke from eligible   | Call: `revokeKingsideCastling()` on a new `PlayerState`           | Kingside eligibility is `false`; queenside remains `true` | :white_check_mark: |
| TC02-revokeKingsideCastling: Revoke already revoked | Call: `revokeKingsideCastling()` twice                            | Kingside eligibility stays `false`; no exception thrown   | :white_check_mark: |
| TC03-revokeKingsideCastling: Revoke both sides      | Call: `revokeKingsideCastling()` then `revokeQueensideCastling()` | Both eligibility flags are `false`                        | :white_check_mark: |

### Method under test: `revokeQueensideCastling`

| Test case                                            | System under test                                                 | Expected output                                           | Implemented?       |
| ---------------------------------------------------- | ----------------------------------------------------------------- | --------------------------------------------------------- | ------------------ |
| TC01-revokeQueensideCastling: Revoke from eligible   | Call: `revokeQueensideCastling()` on a new `PlayerState`          | Queenside eligibility is `false`; kingside remains `true` | :white_check_mark: |
| TC02-revokeQueensideCastling: Revoke already revoked | Call: `revokeQueensideCastling()` twice                           | Queenside eligibility stays `false`; no exception thrown  | :white_check_mark: |
| TC03-revokeQueensideCastling: Revoke both sides      | Call: `revokeQueensideCastling()` then `revokeKingsideCastling()` | Both eligibility flags are `false`                        | :white_check_mark: |
