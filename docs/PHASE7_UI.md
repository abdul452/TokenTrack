# Phase 7 UI – Edit and Delete

This increment adds transaction-list actions and edit/confirmation dialogs on top of the Phase 7 data-layer patch.

- Purchase rows can open an edit dialog for nominal, received kWh, purchase date, and notes.
- Meter-reading rows can open an edit dialog for remaining kWh and reading date.
- Delete requires explicit confirmation and invokes soft-delete use cases.
- The initial balance row must remain protected; use case rejects deleting it. UI should avoid offering delete for the initial row.
- Room Flow refreshes dashboard and reports after a successful update/delete.

Before applying, ensure the Phase 7 data-layer patch is already applied. Extract this patch over the project root and run unit tests and assembleDebug.
