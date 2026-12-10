# BVA Analysis for RookMovement

**Scope:** Existing immutable rook source/destination metadata reused by Task 18. No new domain class or production changes planned. Location itself validates board bounds; Board validates castling geometry.

**BVA / equivalence partitions:** Valid and null constructor inputs; identical instance, equivalent instance, differing source, differing destination, null and other type for equality.

### Methods under test: `RookMovement(Location, Location)`, `getFrom()`, `getTo()`, `toString()`

| Test case                    | System under test                                                        | Expected output                                                              | Implemented?         |
|------------------------------|--------------------------------------------------------------------------|------------------------------------------------------------------------------|----------------------|
| TC01: Valid rook endpoints   | Construct with corner and transit Locations; call getters and toString   | Getters return original locations; string includes exact from/to coordinates | :white_check_mark:   |
| TC02: Null endpoint          | Null from with valid to, or valid from with null to                      | NullPointerException                                                         | :white_check_mark:   |

### Methods under test: `equals(Object)`, `hashCode()`

| Test case                                | System under test                                                            | Expected output                                  | Implemented?        |
|------------------------------------------|------------------------------------------------------------------------------|--------------------------------------------------|---------------------|
| TC03: Identical or equivalent metadata   | Compare object to itself and independent RookMovement with equal coordinates | Equals true; equal objects have equal hash codes | :white_check_mark:  |
| TC04: Different metadata                 | Compare with only from different or only to different                        | Equals false                                     | :white_check_mark:  |
| TC05: Nonmatching object                 | Compare with null or unrelated type                                          | Equals false                                     | :white_check_mark:  |
