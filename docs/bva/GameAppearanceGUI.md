# BVA Analysis for Consistent Game Appearance

# Author: Sebastian Pacheco

## Task 26: GUI appearance follow-up

### Methods under test: game view construction, localized title rendering

| Test case               | System under test                                 | Expected output                                                                                        | Implemented?       |
|-------------------------|---------------------------------------------------|--------------------------------------------------------------------------------------------------------|--------------------|
| TC01: Game palette      | Initial, terminal and replacement sessions; EN/FR | Purple history and light lavender player panels; readable labels and unchanged captured-piece identity | :white_check_mark: |
| TC02: Window title      | English/French; timed and untimed                 | Localized Chess title with selected duration; no example wording                                       | :white_check_mark: |
| TC03: Manual appearance | Language, setup, game, and replay windows         | Consistent purple palette, readable captured pieces, correct title, accessible controls                | :white_check_mark: |
