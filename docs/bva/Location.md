# BVA Analysis for Location

### Method under test: `Location()`

| Test case                                       | System under test                                                                       | Expected output                      | Implemented?       |
| ----------------------------------------------- | --------------------------------------------------------------------------------------- | ------------------------------------ | ------------------ |
| TC01: Top left corner                           | Call `Location()` constructor with `row = 0`, `col = 0`                                 | Location successfully created        | :white_check_mark: |
| TC02: Bottom right corner                       | Call `Location()` constructor with `row = 7`, `col = 7`                                 | Location successfully created        | :white_check_mark: |
| TC03: Top left out of bounds                    | Call `Location()` constructor with `row = -1`, `col = -1`                               | `IllegalArgumentException` is thrown | :white_check_mark: |
| TC04: Bottom right out of bounds                | Call `Location()` constructor with `row = 8`, `col = 8`                                 | `IllegalArgumentException` is thrown | :white_check_mark: |
| TC05: Top left out of bounds w/ integer min     | Call `Location()` constructor with `row = Integer.MIN_VALUE`, `col = Integer.MIN_VALUE` | `IllegalArgumentException` is thrown | :white_check_mark: |
| TC06: Bottom right out of bounds w/ integer max | Call `Location()` constructor with `row = Integer.MAX_VALUE`, `col = Integer.MAX_VALUE` | `IllegalArgumentException` is thrown | :white_check_mark: |

### Method under test: `Location(int, int)`, `getRow()`, `getCol()`, `equals(Object)`, `hashCode()`, `toString()`

| Test case                               | System under test                                                                                 | Expected output                                                                                   | Implemented?       |
| --------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------ |
| TC07: Independent coordinate boundaries | Rows and columns independently at -1, 0, 7 and 8, other coordinate valid                          | Valid corners/edges retained; out-of-range coordinates throw                                      | :white_check_mark: |
| TC08: Value equality                    | Same object, distinct equal coordinates, different row, different column, null and unrelated type | Equality is reflexive and symmetric; unequal values rejected; equal hash codes and correct string | :white_check_mark: |
