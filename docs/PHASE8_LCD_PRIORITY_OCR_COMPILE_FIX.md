# Phase 8 – LCD-priority OCR compile fix

Removed the stale call to `extractMeterKwhSuggestion`, which was deleted when candidate selection moved to `extractMeterReadingCandidate(result)`. The ReadingDialog now uses only `initialCandidate`, already selected by the LCD-priority OCR flow.

Overlay this patch on the project root and run:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```
