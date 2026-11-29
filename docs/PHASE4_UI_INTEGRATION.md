# TokenTrack – Phase 4: UI Integration

## Delivered
- Hilt ViewModel observes active meter, readings and token purchases.
- First-run setup creates a meter and saves the initial kWh balance.
- Purchase form stores Rupiah amount and received kWh independently.
- Meter-reading form records a new balance.
- Dashboard, Transactions, Reports and Settings are connected through bottom navigation.
- UI reads Room-backed data and recalculates summary when readings or purchases change.
- Compose previews are included for the dashboard and input dialogs; existing individual screen previews remain available.

## Important
- This phase uses the first active meter as the selected meter.
- Tariff configuration and energy nominal-value calculation are not connected yet; UI shows a dash rather than inventing a value.
- OCR, Google sign-in, Drive backup/restore, multi-meter switching, edit/delete flows and chart visualizations are not included.
- Monthly usage uses reading-based intervals assigned to the month of the closing reading.
- The initial balance is stored as an initial meter reading.

## Apply
Extract this patch into the project root. It updates MainActivity and app/build.gradle.kts and adds the ViewModel and app navigation.
Run:
`.\gradlew.bat :app:testDebugUnitTest`
then:
`.\gradlew.bat :app:assembleDebug`
