# BVA Analysis for GameStartHandler

This functional interface has no independent executable implementation. Its production one-shot callback is tested through the session lifecycle.

### Method under test: `start(String, String, TimeControl)`

| Test case               | System under test                                          | Expected output                                          | Implemented?                                                                                                 |
| ----------------------- | ---------------------------------------------------------- | -------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------ |
| TC01: Initial callback  | Invoke one-shot start handler with Cara, Dan, Classical    | Exactly the supplied names and time control are recorded | :white_check_mark: — `NewGameSessionTest.replayActions_TerminalSession_NavigateOnceWithCorrectConfiguration` |
| TC02: Repeated callback | Invoke the same handler again with Other, Players, Untimed | Only the first invocation is forwarded                   | :white_check_mark: — `NewGameSessionTest.replayActions_TerminalSession_NavigateOnceWithCorrectConfiguration` |
