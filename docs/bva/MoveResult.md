# BVA Analysis for MoveResult

## Methods: `equals()`, `hashCode()`

| Test case                   | System under test                                                                  | Expected output      | Implemented? |
|-----------------------------|------------------------------------------------------------------------------------|----------------------|--------------|
| TC1: Same instance equality | Call equals() on a MoveResult with itself                                          | Returns true         | ✅           |
| TC2: Null equality          | Call equals() on a MoveResult with null                                            | Returns false        | ✅           |
| TC3: Different class        | Call equals() on a MoveResult with a String                                        | Returns false        | ✅           |
| TC4: Equivalent results     | Compare two separate MoveResults with equal status and move                        | Returns true         | ✅           |
| TC5: Different status       | Compare MoveResults with the same move but different status                        | Returns false        | ✅           |
| TC6: Different move         | Compare MoveResults with the same status but different moves                       | Returns false        | ✅           |
| TC7: Both moves null        | Compare MoveResults with the same status and null moves                            | Returns true         | ✅           |
| TC8: One move null          | Compare MoveResults with the same status, one with a null move, in both directions | Both return false    | ✅           |
| TC9: Equal hash codes       | Call hashCode() on two separate, equal MoveResults                                 | Hash codes are equal | ✅           |