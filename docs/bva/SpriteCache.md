# BVA Analysis for SpriteCache

**Scope:** Resource loading, cache keys, and sprite reuse.

### Method under test: `get(PieceColor, PieceType)`

| Test case | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC01-localeIndependentResource: Turkish system locale | Load a White king with empty cache and Turkish default locale | Correct sprite loads regardless of OS language | :white_check_mark: |

Regression suite: `SpriteCacheQualityTest`. Tests isolate and reset the static cache under its class lock and restore the original locale.
