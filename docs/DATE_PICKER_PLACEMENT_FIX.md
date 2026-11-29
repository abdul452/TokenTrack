# Date picker placement correction

Correct intended behavior:
- Purchase token dialog: only `Tanggal pembelian` is user-selectable.
- Purchase record creation timestamp (`createdAtEpochMillis`) is automatically captured when Save is pressed.
- Meter reading dialog: `Tanggal pencatatan` is user-selectable and passed as the reading timestamp.
- No database migration is required.

Apply ZIP at project root, then run unit tests and assembleDebug.
