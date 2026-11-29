# TokenTrack – Phase 6: Transaction History & Monthly Reports

## Included
- Full transaction history (removed the eight-row limit).
- Correct chronological sorting by actual epoch timestamp, not localized subtitle text.
- Monthly report rows for the last six months.
- Each month shows usage, estimated cost, and the actual reading interval dates used.
- Monthly usage remains attributed to the month of the closing reading.
- Monthly cost uses the tariff resolved at each interval's closing reading timestamp.
- Compose previews updated for transaction and monthly report data.

## Notes
- A month without valid reading intervals shows zero usage and no estimated cost (`—`).
- If there is valid usage but no applicable tariff for an interval, cost displays "Tarif belum tersedia".
- Report periods show the earliest opening reading and latest closing reading among the valid intervals attributed to that month.
- This phase is read-only for historical entries; edit/delete workflows are deliberately deferred until audit-safe rules are implemented.

## Apply
Extract into the project root and overwrite the two files.
Run:
`.\gradlew.bat :app:testDebugUnitTest`
`.\gradlew.bat :app:assembleDebug`
