# BVA Analysis for PlayerNameValidator

### Method under test: `validateLength`

| Test case | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC01: Check on empty name | player 1 name = `""`, player 2 name = `""` | Throws `ValidationException` with messages for both players, "Player name cannot be empty." | :white_check_mark: |
| TC02: Check on one character name | player 1 name = `"a"`, player 2 name = `"b"` | Completes without throwing | :white_check_mark: |
| TC03: Check on max length name (26 characters) | player 1 name = `"abcdefghijklmnopqrstuvwxyz"`, player 2 name = `"zabcdefghijklmnopqrstuvwxy"` | Completes without throwing | :white_check_mark: |
| TC04: Check name length below limit (25 characters) | player 1 name = `"ABCDEFGHIJKLMNOPQRSTUVWXY"`, player 2 name = `"zabcdefghijklmnopqrstuvwx"` | Completes without throwing | :white_check_mark: |
| TC05: Check name length above limit (27 characters) | player 1 name = `"ABCDEFGHIJKLMNOPQRSTUVWXYZA"`, player 2 name = `"zabcdefghijklmnopqrstuvwxyz"` | Throws `ValidationException` with messages for both players, "Player name cannot contain more than 26 characters." | :white_check_mark: |
| TC06: Check name length above limit (player 1) | player 1 name = `"ABCDEFGHIJKLMNOPQRSTUVWXYZA"`, player 2 name = `"abcdefghijklmnopqrstuvwxyz"` | Throws `ValidationException` with message for player 1, "Player name cannot contain more than 26 characters." | :white_check_mark: |

### Method under test: `validateCharacters`

| Test case | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC07: Check on names with one symbol character | player 1 name = `"abc!"`, player 2 name = `"def#"` | Throws `ValidationException` with messages for both players, "Player name must only contain alphanumeric characters." | :white_check_mark: |
| TC08: Check on name with symbol characters (player 1) | player 1 name = `"helloworld123$%^()"`, player 2 name = `"worldhello456"` | Throws `ValidationException` with message for player 1, "Player name must only contain alphanumeric characters." | :white_check_mark: |
| TC09: Check on names with special characters (player 2) | player 1 name = `"helloworld123"`, player 2 name = `"ŵôřłďħëļľø¢∞§¡™£“‘"` | Throws `ValidationException` with message for player 2, "Player name must only contain alphanumeric characters." | :white_check_mark: |
| TC10: Check on names containing the first and last valid character of each range | player 1 name = `"09AZaz"`, player 2 name = `"z0A9Za"` | Completes without throwing | :white_check_mark: |
| TC11: Check on names with characters adjacent to digits (`/` and `:`) | player 1 name = `"123/"`, player 2 name = `"789:"` | Throws `ValidationException` with messages for both players, "Player name must only contain alphanumeric characters." | :white_check_mark: |
| TC12: Check on names with characters adjacent to uppercase letters (`@` and `[`) | player 1 name = `"ABC@"`, player 2 name = `"XYZ["` | Throws `ValidationException` with messages for both players, "Player name must only contain alphanumeric characters." | :white_check_mark: |
| TC13: Check on names with characters adjacent to lowercase letters (`` ` `` and `{`) | player 1 name = `` "abc`" ``, player 2 name = `"abc{"` | Throws `ValidationException` with messages for both players, "Player name must only contain alphanumeric characters." | :white_check_mark: |
| TC14: Check on name with underscore (player 1) | player 1 name = `"abc_def"`, player 2 name = `"worldhello456"` | Completes without throwing | :white_check_mark: |
| TC15: Check on name with period (player 2) | player 1 name = `"abc_def"`, player 2 name = `"world.hello"` | Completes without throwing | :white_check_mark: |
| TC16: Check on names with internal whitespace (player 1) | player 1 name = `"hello world 123"`, player 2 name = `"worldhello456"` | Completes without throwing | :white_check_mark: |
| TC17: Check on names with only one alphanumeric character | player 1 name = `"a"`, player 2 name = `"1"` | Completes without throwing | :white_check_mark: |
| TC18: Check on names with only no alphanumeric characters | player 1 name = `"."`, player 2 name = `"_"` | Throws `ValidationException` with messages for both players, "Player name contain at least one alphanumeric character." | :white_check_mark: |
| TC19: Check on names with only 2 alphanumeric characters | player 1 name = `".h1"`, player 2 name = `"A9_"` | Completes without throwing | :white_check_mark: |

### Method under test: `validateDuplicate`

| Test case | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC20: Check on duplicate names | player 1 name = `"helloworld123"`, player 2 name = `"helloworld123"` | Throws `ValidationException` with message for both players, "Player names cannot match." | :white_check_mark: |
| TC21: Check on duplicate names (mixed case) | player 1 name = `"HelloWorld123"`, player 2 name = `"helloworld123"` | Throws `ValidationException` with message for both players, "Player names cannot match." | :white_check_mark: |
| TC22: Check on unique names | player 1 name = `"helloworld123"`, player 2 name = `"worldhello456"` | Completes without throwing | :white_check_mark: |
| TC23: Check on unique names (near duplicate) | player 1 name = `"helloworld123"`, player 2 name = `"helloworld124"` | Completes without throwing | :white_check_mark: |
