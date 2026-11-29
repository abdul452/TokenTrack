# Phase 8 – LCD-priority OCR

- Candidate extraction now inspects ML Kit text lines and their bounding boxes.
- It accepts only six-digit meter-style readings (`162179` or `1621.79`).
- Among candidates, it selects the one with the largest OCR line bounding-box area,
  which favors large LCD digits and ignores small nearby printed values like `4.3`.
- The old broad rule that selected the first decimal number anywhere was removed.
- If no six-digit candidate is found, no OCR suggestion is shown; manual entry remains available.
- The selected suggestion is still user-confirmed and editable before saving.

Reference test case from the supplied meter photo: expected `1621.79 kWh`.
This assumes this meter model uses two decimal places.

Apply over the project root and run:
` .\gradlew.bat :app:testDebugUnitTest `
` .\gradlew.bat :app:assembleDebug `
