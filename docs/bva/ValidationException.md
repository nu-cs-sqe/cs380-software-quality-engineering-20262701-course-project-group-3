# BVA Analysis for ValidationException

The constructor and accessor are exercised through player validation. The following cases are supported by existing assertions; no claim is made that direct defensive-copy or immutable-map behavior is tested.

### Method under test: `ValidationException(Map<Field, String>)`, `getErrors()`

| Test case                  | System under test                                  | Expected output                                                     | Implemented?                                                                                   |
| -------------------------- | -------------------------------------------------- | ------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- |
| TC01: Two invalid fields   | Both names empty                                   | Exception contains the localized empty-name message for both fields | :white_check_mark: — `PlayerNameValidatorTests.validateLength_EmptyName`                       |
| TC02: Single invalid field | White name 27 characters; Black name 26 characters | White has the length error; Black has no error                      | :white_check_mark: — `PlayerNameValidatorTests.validateLength_AboveLimit_Player1`              |
| TC03: Localized error      | French locale; White name 27 characters            | White error includes the formatted limit of 26                      | :white_check_mark: — `LocalizationMaintenanceTest.validateLength_FrenchOverLimit_FormatsError` |
