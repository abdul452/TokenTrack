# TokenTrack Phase 7 – Edit/Delete and History Safety

## Included
- Soft delete for token purchases and meter readings.
- Database migration 2 -> 3 adds nullable `deletedAtEpochMillis`.
- Active queries exclude soft-deleted records.
- Edit purchase amount, received kWh, purchase date and notes.
- Edit meter balance and reading timestamp.
- Reading edit validates all adjacent intervals before saving.
- Reading delete protects initial balance and the only remaining reading.
- Dashboard/report flows recalculate because Room Flow emits updated active rows.

## Safety rules
- Deleted rows remain in the database for audit/restore potential.
- Initial balance cannot be deleted in this phase.
- A reading edit is rejected if it causes a negative calculated usage interval.
- Purchase edit must remain within the reading timeline when readings exist.
- No hard-delete operation is exposed.

## Important
This patch provides domain/data support and migration. It does not yet include complete edit/delete dialogs in the UI. The UI action flow is the next increment after database tests/build validation.

## Apply
Extract into project root, allow overwrite.
Run:
`.\gradlew.bat :app:testDebugUnitTest`
`.\gradlew.bat :app:assembleDebug`
