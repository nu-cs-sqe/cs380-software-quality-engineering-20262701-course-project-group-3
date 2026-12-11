# BVA Analysis for MoveResult

### Method under test: `MoveResult(Status, Move)`, `getStatus()`, `getMove()`, `isSuccess()`

| Test case               | System under test                                                                  | Expected output                                                                         | Implemented?       |
| ----------------------- | ---------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------- | ------------------ |
| TC01: Status partitions | Each of the eight status values, successful move present and failures without move | Status retained; optional move present only for supplied move; success only for SUCCESS | :white_check_mark: |

### Method under test: `equals(Object)`, `hashCode()`

| Test case                 | System under test                                                                                   | Expected output                                                                | Implemented?       |
| ------------------------- | --------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------ | ------------------ |
| TC02: Equality partitions | Same instance, equal result, different status, different move, absent move, null and unrelated type | Correct equality and equal hashes for equal results; hash uses status and move | :white_check_mark: |
