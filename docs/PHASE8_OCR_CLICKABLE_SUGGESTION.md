# Phase 8 – OCR clickable suggestion and decimal handling

- Adds a tappable `Gunakan hasil OCR` suggestion below the reading field.
- Tapping the suggestion copies it into the editable meter balance field.
- The user can still change the value before saving.
- When OCR text contains `kWh` followed by a six-digit integer such as `162201`,
  the helper interprets the final two digits as decimal places and suggests `1622.01`.
- Existing decimal separators (`1622.01` or `1622,01`) are normalized to a dot.
- The value is not auto-saved; the user must tap the suggestion and then Save.

Important assumption: this two-decimal rule is suitable only if the meter display format is known to use two decimal places. Verify against the physical meter before saving.

Apply over project root, then run:
` .\gradlew.bat :app:testDebugUnitTest `
` .\gradlew.bat :app:assembleDebug `
