# Phase 8 OCR – Fix 1

Fixes compilation errors from the first OCR patch:
- Adds `androidx.hilt:hilt-navigation-compose:1.2.0` for `hiltViewModel()`.
- Adds the missing `androidx.compose.ui.Alignment` import used by transaction rows.

Apply this patch over the project root, then run:
`.\gradlew.bat :app:testDebugUnitTest`
`.\gradlew.bat :app:assembleDebug`
