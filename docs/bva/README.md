# Overall Rule

This folder should contain the BVA analysis. There should be one .md for each non-view and non-enum class, and there
should be BVA analysis for each public method.

# What to Include in each BVA Analysis File (like `MyVector.md`)

You are encouraged to document your intermediate analysis results for Steps 1-3.
However, you are only required to document Step 4.

For each test case, you may choose **any easy-to-read format** you like. Regardless of the format, you are required to
specify the following for each test case:

1. A unique ID
2. The method(s) under test
3. The state of the system under test
4. The expected output
5. Whether it has been implemented

Here are 2 formats as references. You can use any of them or a revised version of them.

## Format 1:

### Method under test: `abc()`

|             | State of the System | Expected output | Implemented?              |
| ----------- | ------------------- | --------------- | ------------------------- |
| Test Case 1 |                     |                 | :x: or :white_check_mark: |
| Test Case 2 |                     |                 | :x: or :white_check_mark: |

### Method under test: `efg()`

|             | State of the System | Expected output | Implemented?               |
| ----------- | ------------------- | --------------- | -------------------------- |
| Test Case 3 |                     |                 | :x: or :white_check_mark:  |
| Test Case 4 |                     |                 | implemented in Test Case 1 |

## Format 2:

### Method under test: `abc()`

- **TC1: NAME OF THE TEST CASE** ( :x: or :white_check_mark: )
    - **State of the system**: abc
    - **Expected output**: abc

- **TC2: NAME OF THE TEST CASE** ( :x: or :white_check_mark: )
    - **State of the system**: abc
    - **Expected output**: abc

### Method under test: `efg()`

- **TC3: NAME OF THE TEST CASE** ( :x: or :white_check_mark: )
    - **State of the system**: abc
    - **Expected output**: abc

- **TC4: NAME OF THE TEST CASE** ( implemented in TC1 )
    - **State of the system**: abc
    - **Expected output**: abc

## Project-wide maintenance convention

Use Format 1 for new and updated cases, with the following consistent headings:

| Test case              | System under test                                       | Expected output          | Implemented? |
| ---------------------- | ------------------------------------------------------- | ------------------------ | ------------ |
| TC01: Descriptive case | Preconditions, input and boundary/equivalence partition | Exact observable outcome | :x:          |

Use one method heading per table (or explicitly list the related methods). Case IDs must be unique within the document. Historical method-local numbers can be retained with a method or section suffix to preserve links to existing test names (for example, `TC01-setPiece`). The complete reference is the class/document name and case ID.

Use `:white_check_mark:` only for implemented cases and `:x:` for pending cases. Include the automated test name when practical. A passing suite alone does not prove that every documented expected result is asserted; check correspondence during class-specific review.

For new tests, use `method_Condition_ExpectedResult`, clear arrange/act/assert separation, deterministic fixtures, and exact assertions. Use parameterized tests for equivalent cases with different data, and EasyMock only when an external time source or collaborator interaction requires it. Preserve existing regression coverage and historical test identities when refactoring.
