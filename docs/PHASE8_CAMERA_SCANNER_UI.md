# Phase 8 – CameraX Scanner UI

- Replaces external camera app with an in-app CameraX scanner.
- Adds centered yellow framing guide based on the supplied PLN/SwaCAM reference.
- Capture and flash controls, camera permission flow, ML Kit OCR.
- Dashboard quick actions: Beli token, Scan meter, Input manual.
- OCR candidate is transferred to the reading form and remains editable.
- Adds small electricity bolt accents.
- The framing box is a guide; OCR currently processes the full camera image, not a cropped rectangle.
- Photo is not persisted in this MVP.

Apply over the project root, then run unit tests and assembleDebug. Test camera on a physical device.
