# Phase 8 OCR clickable suggestion fix

- Adds a fallback extractor when `MeterOcrParser` does not identify the value.
- Detects digits after `kWh`, including when OCR puts the digits on the next line.
- Converts six digits such as `162201` to `1622.01`.
- Hides the “angka kWh belum terdeteksi” message when a suggestion exists.
- Shows a full-width, prominent button; tapping fills the still-editable field.
- The input starts blank so the user explicitly chooses the suggestion.

Apply over project root, then run unit tests and assembleDebug.
