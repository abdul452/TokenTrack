# TokenTrack -- UI Design Guidelines

**Version:** 1.0\
**Status:** Design baseline\
**Platform:** Android\
**UI toolkit:** Jetpack Compose + Material 3

------------------------------------------------------------------------

## 1. Design Direction

TokenTrack uses a **Modern Bright Energy Dashboard** visual direction.

The visual language combines: - The bright blue hero/header and friendly
energy-oriented presentation from the first reference. - The navy
meter-balance card and modular information cards from the second
reference. - A clean Android-native experience built with Jetpack
Compose and Material 3.

The references are visual inspiration only. TokenTrack must use its own
information architecture and product features.

## 2. Design Principles

1.  **Energy data first:** kWh balance, usage, and estimated remaining
    days must be easy to find.
2.  **Actual versus estimated:** actual meter readings and calculated
    estimates must be visually distinguishable.
3.  **Friendly, not playful:** use soft colors and rounded cards without
    making the app look like a game.
4.  **Readable at a glance:** important numbers should have clear
    hierarchy and sufficient contrast.
5.  **Consistent components:** shared components and spacing tokens
    should be used across screens.
6.  **Accessible:** support scalable text, meaningful content
    descriptions, adequate touch targets, and contrast.

## 3. Color Palette

Initial palette; values may be refined after implementation and
accessibility checks.

  -----------------------------------------------------------------------
  Token                   Hex                     Usage
  ----------------------- ----------------------- -----------------------
  Primary Blue            `#0878D1`               Primary actions,
                                                  selected navigation,
                                                  links

  Navy                    `#142D50`               Balance hero card,
                                                  strong emphasis

  Secondary Blue          `#1677C8`               Secondary actions and
                                                  chart series

  Background              `#F5F7FA`               App background

  Surface                 `#FFFFFF`               Cards and sheets

  Soft Blue               `#EAF3FC`               Informational cards

  Soft Green              `#EAF8F2`               Positive/healthy status

  Teal                    `#16A085`               Success and positive
                                                  indicators

  Soft Purple             `#F0EEFC`               Secondary analytics
                                                  card

  Soft Amber              `#FFF5DD`               Warning/attention card

  Text Primary            `#17212F`               Main text

  Text Secondary          `#667085`               Supporting text

  Divider                 `#E6EAF0`               Borders and separators

  Error                   `#D92D20`               Validation and error
                                                  states
  -----------------------------------------------------------------------

Do not communicate status through color alone. Pair color with text
and/or an icon.

## 4. Typography

Use Material 3 typography with a modern sans-serif family supported by
Android. Prefer the platform default unless a bundled font is approved.

Hierarchy: - `displaySmall` / `headlineLarge`: primary balance values
when space permits. - `headlineSmall`: section or card headline. -
`titleMedium`: card titles and list item titles. - `bodyLarge` /
`bodyMedium`: primary explanatory content. - `labelSmall` /
`labelMedium`: metadata, dates, and helper text.

Numbers should use tabular numerals where available to reduce visual
movement when values update.

Use Indonesian locale formatting: - Decimal separator: comma. -
Thousands separator: period. - Currency: `Rp`. - Example:
`1.712,20 kWh`, `Rp2.473.615`.

## 5. Shape, Spacing, and Elevation

Recommended baseline: - Small card radius: 12 dp. - Standard card
radius: 16 dp. - Hero card radius: 22--24 dp. - Button radius: 12--16
dp. - Standard screen horizontal padding: 20 dp. - Card internal
padding: 16 dp. - Common spacing scale: 4, 8, 12, 16, 20, 24, 32 dp. -
Use subtle elevation or tonal surfaces; avoid heavy shadows.

All values should be centralized as design tokens rather than scattered
literals.

## 6. Dashboard Layout

Recommended order:

1.  Greeting header.
2.  Main balance hero card.
3.  Usage and cost summary cards.
4.  Estimated remaining-days card.
5.  Quick actions.
6.  Monthly usage chart.
7.  Recent transactions.

### 6.1 Greeting Header

-   Display `Hello, {displayName}` or `Selamat datang, {displayName}`
    when a Google profile name is available.
-   If the user is not signed in or no name is available, use a generic
    greeting.
-   Include a notification entry point only when notifications are
    implemented.
-   Do not block dashboard access when Google sign-in is unavailable.

### 6.2 Balance Hero Card

Use a navy surface with high-contrast white text.

Display: - Estimated current balance as the primary large value. - Unit
`kWh`. - Estimated energy value in rupiah. - Last actual meter reading
date. - A clear status label such as `Estimasi saat ini` or
`Pembacaan aktual`.

Do not present an estimated balance as an actual meter reading. If the
estimate cannot be calculated, show the latest actual reading and
explain that a current estimate is unavailable.

### 6.3 Summary Cards

Suggested cards: - Pemakaian bulan ini (kWh). - Estimasi biaya
penggunaan bulan ini. - Rata-rata pemakaian harian. - Pembelian token
terakhir.

Use soft blue, green, purple, or amber backgrounds sparingly. Ensure
text contrast.

### 6.4 Quick Actions

Primary actions: - Beli Token. - Scan Meter. - Input Meter.

Actions should be visually distinct and reachable without scrolling on
common phone sizes.

### 6.5 Monthly Usage Chart

-   Show a clear period selector.
-   Label units and dates.
-   Distinguish actual interval usage from calendar-based estimates.
-   Provide an empty state when there is insufficient data.
-   Do not fabricate daily values from monthly totals without labeling
    them as estimates.

### 6.6 Recent Transactions

Show transaction type, date, and key value: - Token purchase: nominal
amount and kWh received. - Meter reading: remaining kWh and source
(manual/OCR). - Usage interval: calculated kWh, where useful.

## 7. Navigation

Use a four-item bottom navigation:

1.  Dashboard
2.  Transactions
3.  Reports
4.  Settings

Keep labels visible. Selected state uses Primary Blue. Navigation
destinations should preserve expected back-stack behavior.

## 8. Screen Guidelines

### 8.1 Add Token Purchase

Fields: - Purchase date/time. - Purchase amount in rupiah. - Received
kWh. - Optional promo description. - Optional notes.

Important: - Amount and received kWh are independent fields. - Never
auto-derive received kWh from amount. - Show a preview of the projected
balance impact when possible. - Validate positive amount and positive
received kWh.

### 8.2 Add Meter Reading

Fields: - Date/time. - Remaining kWh. - Source: manual or OCR. -
Optional note.

For OCR: 1. Capture or select a meter photo. 2. Show OCR candidates. 3.
Let the user correct the reading. 4. Show validation warnings if it
differs unexpectedly from the projected balance. 5. Save only after
explicit confirmation.

### 8.3 Reports

-   Month selector.
-   Total reading-based usage.
-   Estimated usage cost.
-   Token purchases and total purchased kWh.
-   Daily average and comparison to previous month.
-   Clear explanation of reading-based monthly attribution.
-   Keep calendar-estimated usage separate.

### 8.4 Settings

Sections: - Meter and tariff. - Usage estimation preferences. -
Notifications. - Google account. - Google Drive backup and restore. -
Export and data management. - About and app version.

## 9. States and Feedback

Every screen with data loading must support: - Loading state. - Content
state. - Empty state. - Error state. - Offline state where relevant.

Forms must provide inline validation. Destructive actions require
confirmation. Backup and restore must display explicit success/failure
states and last successful backup time.

## 10. Accessibility and Responsiveness

-   Support system font scaling.
-   Use content descriptions for meaningful icons and images.
-   Keep touch targets at least 48 dp where practical.
-   Maintain sufficient text/background contrast.
-   Do not rely on color alone for status.
-   Support narrow phones and larger screens.
-   Avoid fixed-height layouts that clip content.
-   Test with TalkBack and large font settings.

## 11. Motion

Use restrained motion: - Short transitions for card updates. - Subtle
chart animation. - Clear loading indicators for OCR and Drive
operations. - Avoid decorative animations that delay common actions.

## 12. Compose Component Inventory

Reusable components to implement:

-   `TokenTrackTopBar`
-   `GreetingHeader`
-   `TokenBalanceCard`
-   `ActualEstimatedStatus`
-   `UsageSummaryCard`
-   `RemainingDaysCard`
-   `QuickActionButton`
-   `MonthlyUsageChart`
-   `TransactionListItem`
-   `PurchaseForm`
-   `MeterReadingForm`
-   `OcrReviewSheet`
-   `BackupStatusCard`
-   `GoogleAccountCard`
-   `EmptyState`
-   `ErrorState`
-   `LoadingState`

## 13. Theme Implementation Notes

-   Implement Material 3 `ColorScheme` for light theme first.
-   Keep color, typography, shape, and spacing definitions centralized.
-   Use semantic theme colors in components; do not hardcode hex values
    in feature screens.
-   Dark theme is a future enhancement unless explicitly added to MVP.
-   Validate contrast and dynamic type behavior before release.

**End of UI Design Guidelines v1.0**
