# BVA Analysis for LocaleComboBoxItem

## Method: `LocaleComboBoxItem()`

| Test case         | System under test                      | Expected output                  | Implemented? |
|-------------------|----------------------------------------|----------------------------------|--------------|
| TC1: Valid locale | Call constructor with `Locale.ENGLISH` | Item is created                  | :x:          |
| TC2: Null locale  | Call constructor with `null`           | `NullPointerException` is thrown | :x:          |

## Method: `getLocale()`

| Test case             | System under test                                  | Expected output         | Implemented? |
|-----------------------|----------------------------------------------------|-------------------------|--------------|
| TC3: Stored locale    | Call `getLocale()` on an item with `Locale.FRENCH` | Returns `Locale.FRENCH` | :x:          |

## Method: `supported()`

| Test case               | System under test                                 | Expected output                               | Implemented? |
|-------------------------|---------------------------------------------------|-----------------------------------------------|--------------|
| TC4: Supported locales  | Call `supported()`                                | Returns 2 items: English, then French         | :x:          |
| TC5: Independent arrays | Replace an element, then call `supported()` again | New array still contains English, then French | :x:          |

## Method: `toString()`

| Test case                 | System under test                                            | Expected output     | Implemented? |
|---------------------------|--------------------------------------------------------------|---------------------|--------------|
| TC6: English display name | Default locale is English; call `toString()` on English item | Returns `"English"` | :x:          |
| TC7: French display name  | Default locale is English; call `toString()` on French item  | Returns `"French"`  | :x:          |
| TC8: Empty language       | Call `toString()` on an item with `Locale.ROOT`              | Returns `""`        | :x:          |

## Method: `equals()`

| Test case                              | System under test                              | Expected output | Implemented? |
|----------------------------------------|------------------------------------------------|-----------------|--------------|
| TC9: Same instance                     | Compare an item with itself                    | Returns true    | :x:          |
| TC10: Equal locales                    | Compare two separate English items             | Returns true    | :x:          |
| TC11: Different locales                | Compare an English item with a French item     | Returns false   | :x:          |
| TC12: Null                             | Compare an item with `null`                    | Returns false   | :x:          |
| TC13: Different class                  | Compare an English item with `Locale.ENGLISH`  | Returns false   | :x:          |
| TC14: Same language, different country | Compare `Locale.ENGLISH` and `Locale.US` items | Returns false   | :x:          |

## Method: `hashCode()`

| Test case                    | System under test                                    | Expected output                     | Implemented? |
|------------------------------|------------------------------------------------------|-------------------------------------|--------------|
| TC15: Equal items            | Call `hashCode()` on two separate English items      | Hash codes are equal                | :x:          |
| TC16: Matches locale         | Call `hashCode()` on an English item                 | Equals `Locale.ENGLISH.hashCode()`  | :x:          |