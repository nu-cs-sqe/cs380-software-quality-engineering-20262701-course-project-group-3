# BVA Analysis for ScalingPanel

**Scope:** Layout, label styling, resizing, and parent listener lifetime. Swing tests run on the event dispatch thread.

### Method under test: `ScalingPanel(Color)`, `addFooterLabel(JLabel, int)`

| Test case                                         | System under test                                                      | Expected output                                                             | Implemented?       |
| ------------------------------------------------- | ---------------------------------------------------------------------- | --------------------------------------------------------------------------- | ------------------ |
| TC01-initialStyle: Initial panel                  | Construct with a look and feel whose panel UI defaults to transparency | Explicit opaque panel, vertical BoxLayout, background color, base scale 1.0 | :white_check_mark: |
| TC02-labelStyle: Register label with base size 17 | Add footer label; inspect alignment, font and color                    | Left alignment, bold Arial size 17, White foreground                        | :white_check_mark: |

### Method under test: `addNotify()`, `removeNotify()`, `applyScale()`

| Test case                                                | System under test                                                                               | Expected output                                                                                                              | Implemented?       |
| -------------------------------------------------------- | ----------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| TC01-scaleLifecycle: Attach, resize, detach and reattach | Parent dimensions 800, 802, 100; attach again at 400                                            | Initial scale 2; small change ignored; minimum scale 0.5; fonts and padding rescaled; one parent listener, removed on detach | :white_check_mark: |
| TC02-scaleLifecycle: No parent or unregistered parent    | Add and remove notification on unattached panel; remove notification before listener registered | No exception or listener leakage                                                                                             | :white_check_mark: |
| TC03-scaleLifecycle: Detached resize callback            | Invoke former resize listener after detaching                                                   | No scaling without a parent                                                                                                  | :white_check_mark: |

Regression suite: `ScalingPanelQualityTest`.
