# BVA Analysis for Draw by Agreement GUI

# Author: Sebastian Pacheco

## Task 25: Draw by Agreement

**Scope:** Local two-player mutual consent; a distinct terminal result; exact acceptance checkpoint. No persistent offer
state.

### Methods under test: offer button action, `onGameStatusChanged(Status)` and `refreshClocks()`

| Test case                            | System under test                                                               | Expected output                                                                                                  | Implemented?       |
| ------------------------------------ | ------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC01: Offer control availability     | Live with controller, without controller, after every terminal result           | Enabled only for a live connected game; existing claim remains independent                                       | :white_check_mark: |
| TC02: Identified consent             | English/French; active White or Black; accept or reject/dismiss                 | Correct offerer and opposing recipient; only affirmative consent ends game                                       | :white_check_mark: |
| TC03: Integrated agreement rendering | Timed or untimed; real controller, selected piece and history/captures          | Distinct localized draw text; final clocks frozen; refresh stopped; selection cleared; history/captures retained | :white_check_mark: |
| TC04: Live cancellation              | Decline/dismiss with timer running and selected piece                           | No agreed draw; timer remains active; selection/history unchanged                                                | :white_check_mark: |
| TC05: Timeout in confirmation        | Nested timer refresh while modal open; accept or decline afterward              | TIMEOUT retained; exactly one terminal event; frozen display; no stale agreement                                 | :white_check_mark: |
| TC06: Deadline reached on acceptance | No nested refresh; affirmative response at exact expiry                         | TIMEOUT rather than agreed draw; refresh stopped; final clock labels                                             | :white_check_mark: |
| TC07: Manual modal and layout        | Both locales; close/decline/accept actual dialog; resize game                   | Names and opposing colors identified; localized choices; no clipped controls; distinct claim and offer           | :white_check_mark: |
| TC08: Manual game flow               | Timed and untimed; capture/select; decline then agree; timed flag during dialog | No state loss on decline; terminal freeze, correct result/overlays, no further move                              | :white_check_mark: |
