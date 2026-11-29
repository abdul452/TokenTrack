# TokenTrack Phase 8 – Crop OCR to yellow guide

This patch changes OCR from full-frame processing to a center crop corresponding approximately to the yellow guide in the CameraX portrait FILL_CENTER preview.

- Converts ImageProxy to Bitmap.
- Rotates according to CameraX image rotation metadata.
- Crops the centered guide area (approximately 50% of sensor width x 14% of upright height).
- Runs ML Kit only on the cropped bitmap.
- The result remains a candidate and still requires user review before saving.

The crop ratio is an initial calibration for the current portrait preview. If the real meter display is clipped or the OCR misses digits, we should tune the crop using a sample photo/device screenshot.

Apply over the project root, then run:
```powershell
.\\gradlew.bat :app:testDebugUnitTest
.\\gradlew.bat :app:assembleDebug
```
