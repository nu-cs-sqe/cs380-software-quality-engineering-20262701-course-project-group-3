# BVA Analysis for SpriteCache

**Scope:** Resource loading, cache keys, and sprite reuse.

### Method under test: `get(PieceColor, PieceType)`

| Test case                                             | System under test                                             | Expected output                                | Implemented?       |
| ----------------------------------------------------- | ------------------------------------------------------------- | ---------------------------------------------- | ------------------ |
| TC01-localeIndependentResource: Turkish system locale | Load a White king with empty cache and Turkish default locale | Correct sprite loads regardless of OS language | :white_check_mark: |

Regression suite: `SpriteCacheQualityTest`. Tests isolate and reset the static cache under its class lock and restore the original locale.

### Method under test: `preload(), get(PieceColor, PieceType), getScaled(PieceColor, PieceType, int)`

| Test case                        | System under test                                                  | Expected output                                                                           | Implemented?       |
| -------------------------------- | ------------------------------------------------------------------ | ----------------------------------------------------------------------------------------- | ------------------ |
| TC01-cacheLifecycle: All sprites | Empty cache; preload all colors and types; request sizes 18 and 36 | All 12 originals loaded; same key reuses instance; distinct sizes have correct dimensions | :white_check_mark: |

### Method under test: `readSprite(InputStream, String)`

| Test case                                 | System under test                | Expected output                                                   | Implemented?       |
| ----------------------------------------- | -------------------------------- | ----------------------------------------------------------------- | ------------------ |
| TC01-resourceDecode: Missing input stream | Null stream and missing path     | IllegalStateException includes resource path                      | :white_check_mark: |
| TC02-resourceDecode: Valid PNG            | Read existing White king sprite  | Non-null image with positive dimensions                           | :white_check_mark: |
| TC03-resourceDecode: I/O failure          | Valid PNG stream throws on close | IllegalStateException identifies resource and preserves I/O cause | :white_check_mark: |
