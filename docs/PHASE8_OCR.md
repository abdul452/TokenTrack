# TokenTrack Phase 8 – OCR Meter Reading (MVP)

## Included
- Google ML Kit on-device Latin text recognition.
- Camera capture using Android `TakePicturePreview` contract.
- OCR runs on-device; no image upload or network call is required for recognition.
- Parser auto-fills only a number explicitly followed by a `kWh` label.
- If no kWh label is found, the user enters the value manually.
- Recognized text is shown as a review aid.
- User can edit the candidate before saving.
- Existing reading date picker remains available.
- Parser unit tests cover integer, decimal comma, false-positive avoidance and unrelated numbers.

## MVP limitations
- `TakePicturePreview` returns a small preview bitmap; close-up and good lighting improve accuracy.
- This version does not persist the photo. It is processed in memory only.
- OCR output is never saved automatically; user must review and press Save.
- Meter displays without a visible `kWh` label require manual entry.

## Apply
Extract into project root. This patch modifies `app/build.gradle.kts` and `TokenTrackApp.kt`, adds parser and unit tests.
Run:
`.\gradlew.bat :app:testDebugUnitTest`
`.\gradlew.bat :app:assembleDebug`
