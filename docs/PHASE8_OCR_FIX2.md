# Phase 8 OCR – Fix 2

Adds the missing `androidx.compose.foundation.layout.height` import required by `Modifier.height(...)` in the monthly usage chart.

Apply over the project root, then run:
` .\gradlew.bat :app:testDebugUnitTest `
` .\gradlew.bat :app:assembleDebug `
