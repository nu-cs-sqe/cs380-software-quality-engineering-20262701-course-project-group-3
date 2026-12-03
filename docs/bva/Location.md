# BVA Analysis for Location

## Method: `Location()`

- **TC1: Bottom left corner** ( :white_check_mark: )
    - **State of the system**: Call `Location()` constructor with `x = 0`, `y = 0`
    - **Expected output**: Location successfully created
- **TC2: Top right corner** ( :white_check_mark: )
    - **State of the system**: Call `Location()` constructor with `x = 7`, `y = 7`
    - **Expected output**: Location successfully created
- **TC3: Bottom left out of bounds** ( :white_check_mark: )
    - **State of the system**: Call `Location()` constructor with `x = -1`, `y = -1`
    - **Expected output**: `IllegalArgumentException` is thrown
- **TC4: Top right out of bounds** ( :white_check_mark: )
    - **State of the system**: Call `Location()` constructor with `x = 8`, `y = 8`
    - **Expected output**: `IllegalArgumentException` is thrown
- **TC5: Bottom left out of bounds w/ integer min** ( :white_check_mark: )
    - **State of the system**: Call `Location()` constructor with `x = Int.MIN_VALUE`, `y = Int.MIN_VALUE`
    - **Expected output**: `IllegalArgumentException` is thrown
- **TC6: Top right out of bounds w/ integer max** ( :white_check_mark: )
    - **State of the system**: Call `Location()` constructor with `x = Int.MAX_VALUE`, `y = Int.MAX_VALUE`
    - **Expected output**: `IllegalArgumentException` is thrown