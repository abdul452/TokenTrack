# TokenTrack – Phase 5: Tariff & Reports

- Configure tariff per meter with effective date.
- Tariff values stored as hundredths of Rupiah per kWh (Rp1,444.70 -> 144470).
- Dashboard computes indicative energy value from projected balance and currently effective tariff.
- Monthly estimated cost uses valid reading intervals and tariff effective at each interval's closing reading.
- Reports screen adds estimated monthly cost and a six-month usage bar chart.
- Usage intervals remain attributed to month of closing reading.
- No schema migration: electricity_tariffs table already exists.
- Energy value is indicative energy value, not cash/refund value.

Apply ZIP into project root, then run unit tests and assembleDebug.
