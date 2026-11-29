# TokenTrack – Phase 3: Data Layer, Use Cases & UI Previews

## Included
- Repository contract and Room-backed implementation.
- Hilt binding for the repository and calculation engine.
- Use cases for creating meters, initial balance, meter readings, token purchases, observing meters and calculating dashboard summary.
- Compose screen previews for Dashboard, Transactions, Reports and Settings.
- A use-case unit test verifies that purchase nominal and received kWh are stored independently.

## Important data rules
- Energy is stored in milli-kWh (1 kWh = 1,000 milli-kWh).
- Token nominal is stored in Rupiah and is not used to infer received kWh.
- Initial and subsequent meter readings are stored as separate ledger records.
- Monthly usage attribution remains reading-based (month of closing reading).
- Dashboard average and remaining-days estimates require valid reading intervals.

## UI scope
The three new screens are presentation scaffolds with sample preview data. Navigation, real screen state, form submission, OCR, Google sign-in and Drive backup are later phases. Buttons shown as placeholders are not yet connected to actions.

## Apply patch
Extract this ZIP into the project root and allow file overwrite for the existing DashboardScreen.kt only.
Do not replace Gradle wrapper files.
Then run:
`.\gradlew.bat :app:testDebugUnitTest`
