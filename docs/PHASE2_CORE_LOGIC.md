# Phase 2 – Core Business Logic

## Implemented in this increment

- Domain models for meter readings, purchases, tariffs, and usage intervals.
- Pure Kotlin `TokenCalculationEngine`.
- Interval usage reconciliation using:
  `previous balance + purchases in (start, end] - current balance`.
- Average daily usage weighted by elapsed interval duration.
- Estimated balance after the latest actual reading.
- Remaining days and indicative remaining energy value.
- Reading-based monthly usage attribution.
- Tariff lookup by effective date.
- Room entities and DAOs for meter, reading, purchase, and tariff.
- Database version raised to 2.

## Spreadsheet fixtures

- February 2025 example: 1,496.93 + 1,544.50 - 3,030.86 = 10.57 kWh.
- October/November 2026 example: 1,782.88 - 1,712.20 = 70.68 kWh.

These fixtures should be checked against the source spreadsheet before adding further expected values.

## Important behavior

- Purchases are counted in the interval `(start reading time, end reading time]`.
- Negative calculated usage is returned as an anomaly; it is not silently clamped.
- Monthly reading-based usage is attributed to the month of the closing reading.
- The monthly cost calculation uses the tariff effective at the closing reading. If a tariff changed inside an interval, the result is an approximation until an additional reading splits that interval.
- No daily average means no remaining-days prediction.
- Energy is stored as milli-kWh and tariff as hundredths of Rupiah/kWh.

## Next

1. Run `.\gradlew.bat :app:testDebugUnitTest`.
2. Fix any compilation/test failures.
3. Add Room migration tests for database version 1 -> 2.
4. Add repository implementations and use cases.
5. Add meter setup and purchase/reading forms.
