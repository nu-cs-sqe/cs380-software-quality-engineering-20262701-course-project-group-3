# BVA Analysis for LocaleComboBoxItem

### Method under test: `LocaleComboBoxItem(Locale)`, `getLocale()`, `toString()`, `supported()`

| Test case                    | System under test                             | Expected output                                                                                          | Implemented?       |
| ---------------------------- | --------------------------------------------- | -------------------------------------------------------------------------------------------------------- | ------------------ |
| TC01: Configured locale      | English and French; null constructor argument | Locale retained; native display name; null rejected                                                      | :white_check_mark: |
| TC02: Resource configuration | Test-only registry includes en, fr, es        | Configured order and native names; see `LocalizationMaintenanceTest.supported_UsesResourceConfiguration` | :white_check_mark: |

### Method under test: `equals(Object)`, `hashCode()`

| Test case                 | System under test                                                    | Expected output                            | Implemented?       |
| ------------------------- | -------------------------------------------------------------------- | ------------------------------------------ | ------------------ |
| TC03: Equality partitions | Same instance, equal locale, unequal locale, null and unrelated type | Correct equality; hash matches locale hash | :white_check_mark: |
