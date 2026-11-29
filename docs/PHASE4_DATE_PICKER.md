# TokenTrack – Purchase and Recording Dates

## Purchase form
- Tanggal pembelian: business date when the token was bought; used in energy ledger interval calculations.
- Tanggal pencatatan: date the user entered the transaction into TokenTrack; stored in `createdAtEpochMillis`.
- Both fields use Material 3 DatePicker and default to today's date.
- Rupiah amount remains formatted in the input while only digits are passed to the ViewModel.

## Data model
`TokenPurchase.createdAtEpochMillis` was added with a default equal to `purchasedAtEpochMillis` for source compatibility.
Room's `TokenPurchaseEntity` already had `createdAtEpochMillis`; no database schema migration is required.

## Apply and verify
Extract into project root. Run:
`.\gradlew.bat :app:testDebugUnitTest`
`.\gradlew.bat :app:assembleDebug`
