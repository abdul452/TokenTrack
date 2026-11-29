# Phase 8 OCR – accept decimal readings even when kWh label is misread

The previous fallback required the exact OCR label `kWh`. In the supplied screenshot,
ML Kit read the label as `Wh` and the text included the decimal reading `1622.01`,
so the fallback returned null and the old warning remained visible.

This patch:
- First searches the cropped OCR text for a decimal number such as `1622.01` or `1622,01`.
- If no decimal is present, accepts a six-digit integer such as `162201` and converts it to `1622.01`.
- Has a final fallback for 4–5 digits adjacent to `kWh` or `Wh`.
- Keeps the existing UI behavior: a candidate shows the clickable button and hides the no-reading warning.

Note: the six-digit conversion assumes the meter uses two decimal places. Check the actual meter display before saving.

Apply over project root and run:
` .\gradlew.bat :app:testDebugUnitTest `
` .\gradlew.bat :app:assembleDebug `
