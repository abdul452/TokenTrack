# TokenTrack -- Technical Design Document (TDD)

**Version:** 1.0\
**Status:** Initial technical baseline\
**Related PRD:** `docs/PRD.md` v1.2\
**Related UI guide:** `docs/UI_DESIGN_GUIDELINES.md`

------------------------------------------------------------------------

## 1. Purpose

This document defines the initial technical architecture and
implementation approach for TokenTrack. It translates product
requirements into modules, domain models, persistence design,
calculation rules, OCR flow, Google identity, and Google Drive
backup/restore.

Implementation details and library versions must be validated against
the project's selected Android Gradle Plugin, Kotlin, and Android SDK
versions when the repository is created. Prefer stable, mutually
compatible versions rather than chasing preview releases.

## 2. Architecture Overview

Use Clean Architecture with a pragmatic single Android application
module initially.

Layers:

-   **Presentation:** Compose screens, ViewModels, UI state, navigation.
-   **Domain:** business models, repository contracts, use cases,
    calculation engine.
-   **Data:** Room entities/DAOs, repository implementations, mappers,
    backup data source.
-   **Core:** common utilities, date/time, money and kWh formatting,
    dispatchers, error types, design system.

Dependency direction:

`Presentation -> Domain <- Data`

Domain must not depend on Android framework, Room, Compose, Google SDKs,
or OCR libraries.

### 2.1 Suggested Package Structure

``` text
com.abdul.tokentrack/
├── app/
│   ├── navigation/
│   └── di/
├── core/
│   ├── common/
│   ├── datetime/
│   ├── formatting/
│   ├── database/
│   └── designsystem/
├── domain/
│   ├── model/
│   ├── repository/
│   ├── calculation/
│   └── usecase/
│       ├── meter/
│       ├── reading/
│       ├── purchase/
│       ├── tariff/
│       ├── dashboard/
│       ├── report/
│       └── backup/
├── data/
│   ├── local/
│   │   ├── entity/
│   │   ├── dao/
│   │   └── database/
│   ├── repository/
│   ├── mapper/
│   ├── backup/
│   └── identity/
└── feature/
    ├── dashboard/
    ├── transactions/
    ├── purchase/
    ├── reading/
    ├── ocr/
    ├── reports/
    ├── settings/
    └── account/
```

The package name is a placeholder and must be replaced before
publishing.

## 3. Technology Choices

  -----------------------------------------------------------------------
  Concern                             Initial choice
  ----------------------------------- -----------------------------------
  Language                            Kotlin

  UI                                  Jetpack Compose

  Design system                       Material 3

  Local database                      Room / SQLite

  Async                               Kotlin Coroutines and Flow

  Dependency injection                Hilt

  Camera                              CameraX

  OCR                                 ML Kit Text Recognition, on-device

  Charts                              Compose-compatible chart library,
                                      evaluate at implementation

  Preferences                         DataStore

  Background work                     WorkManager

  Testing                             JUnit, coroutine test utilities,
                                      Room tests

  Google identity                     Official Android Google
                                      Identity/Credential Manager flow

  Cloud backup                        Google Drive API with
                                      least-privilege authorization
  -----------------------------------------------------------------------

Use Gradle Version Catalog (`gradle/libs.versions.toml`) to centralize
dependency versions. Pin compatible stable versions during project
setup.

## 4. Core Domain Model

Domain models should be independent of Room entities.

### 4.1 Meter

``` kotlin
data class Meter(
    val id: String,
    val name: String,
    val location: String?,
    val powerCapacityVa: Int?,
    val isActive: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant
)
```

### 4.2 MeterReading

``` kotlin
enum class ReadingType {
    INITIAL_BALANCE,
    REGULAR
}

enum class ReadingSource {
    MANUAL,
    OCR
}

data class MeterReading(
    val id: String,
    val meterId: String,
    val recordedAt: Instant,
    val remainingMilliKwh: Long,
    val type: ReadingType,
    val source: ReadingSource,
    val ocrRawText: String?,
    val ocrConfidence: Float?,
    val photoReference: String?,
    val notes: String?
)
```

### 4.3 TokenPurchase

``` kotlin
data class TokenPurchase(
    val id: String,
    val meterId: String,
    val purchasedAt: Instant,
    val purchaseAmountRupiah: Long,
    val receivedMilliKwh: Long,
    val promoDescription: String?,
    val notes: String?
)
```

### 4.4 ElectricityTariff

Represent tariff with integer scaling to preserve two decimal places.

``` kotlin
data class ElectricityTariff(
    val id: String,
    val meterId: String,
    val tariffPerKwhScaled: Long,
    val effectiveFrom: Instant
)
```

Interpretation:

`tariffPerKwh = tariffPerKwhScaled / 100.0`

For example, Rp1.444,70/kWh is stored as `144470`.

### 4.5 AccountProfile

Store only the profile fields required by the product: - Google subject
identifier. - Display name. - Email. - Optional photo URL. - Last
successful sign-in time.

Never store a Google password. Do not use email as the stable account
identifier; use the provider's stable subject identifier.

### 4.6 BackupMetadata

-   Backup ID.
-   Drive file ID.
-   Schema version.
-   Created timestamp.
-   App version.
-   Checksum.
-   Backup status.
-   Last successful backup timestamp.

Keep cloud metadata and identity state separate from electricity
transactions.

## 5. Numeric Precision and Units

Avoid `Double` for persisted financial and energy values.

Recommended storage: - Energy: `Long` milli-kWh.
`1 kWh = 1,000 milli-kWh`. - Purchase amount: `Long` rupiah. - Tariff:
`Long` hundredths of rupiah per kWh.

Use a domain value type or helper for conversions and formatting.
Calculation intermediates should use exact integer arithmetic where
possible, or `BigDecimal` with an explicit rounding policy when division
is required.

Rounding policy must be centralized and tested. Do not round every
intermediate daily estimate; retain precision internally and round only
for display/report output.

## 6. Room Database Design

Initial tables:

### 6.1 meters

  Column              Type      Constraints
  ------------------- --------- -------------
  id                  TEXT      PK
  name                TEXT      NOT NULL
  location            TEXT      nullable
  power_capacity_va   INTEGER   nullable
  is_active           INTEGER   NOT NULL
  created_at          INTEGER   NOT NULL
  updated_at          INTEGER   NOT NULL

### 6.2 meter_readings

  Column                Type      Constraints
  --------------------- --------- --------------
  id                    TEXT      PK
  meter_id              TEXT      FK meters.id
  recorded_at           INTEGER   NOT NULL
  remaining_milli_kwh   INTEGER   NOT NULL
  reading_type          TEXT      NOT NULL
  source                TEXT      NOT NULL
  ocr_raw_text          TEXT      nullable
  ocr_confidence        REAL      nullable
  photo_reference       TEXT      nullable
  notes                 TEXT      nullable
  created_at            INTEGER   NOT NULL
  updated_at            INTEGER   NOT NULL

### 6.3 token_purchases

  Column                   Type      Constraints
  ------------------------ --------- --------------
  id                       TEXT      PK
  meter_id                 TEXT      FK meters.id
  purchased_at             INTEGER   NOT NULL
  purchase_amount_rupiah   INTEGER   NOT NULL
  received_milli_kwh       INTEGER   NOT NULL
  promo_description        TEXT      nullable
  notes                    TEXT      nullable
  created_at               INTEGER   NOT NULL
  updated_at               INTEGER   NOT NULL

### 6.4 electricity_tariffs

  Column                  Type      Constraints
  ----------------------- --------- --------------
  id                      TEXT      PK
  meter_id                TEXT      FK meters.id
  tariff_per_kwh_scaled   INTEGER   NOT NULL
  effective_from          INTEGER   NOT NULL
  created_at              INTEGER   NOT NULL

### 6.5 Indexes

-   `meter_readings(meter_id, recorded_at)`
-   `token_purchases(meter_id, purchased_at)`
-   `electricity_tariffs(meter_id, effective_from)`

Use foreign keys and restrict destructive deletion of meters that have
history. Historical meter data should be retained.

### 6.6 Preferences

Use DataStore for non-transactional preferences: - Selected meter ID. -
Display preferences. - Average usage window. - Notification settings. -
Automatic backup preference. - Last selected report period.

Do not store the transaction ledger in DataStore.

## 7. Repository Contracts

Suggested contracts:

``` kotlin
interface MeterRepository {
    fun observeMeters(): Flow<List<Meter>>
    suspend fun getMeter(id: String): Meter?
    suspend fun saveMeter(meter: Meter)
}

interface MeterReadingRepository {
    fun observeReadings(meterId: String): Flow<List<MeterReading>>
    suspend fun getReadingsBetween(
        meterId: String,
        from: Instant,
        to: Instant
    ): List<MeterReading>
    suspend fun saveReading(reading: MeterReading)
    suspend fun deleteReading(id: String)
}

interface TokenPurchaseRepository {
    fun observePurchases(meterId: String): Flow<List<TokenPurchase>>
    suspend fun getPurchasesBetween(
        meterId: String,
        from: Instant,
        to: Instant
    ): List<TokenPurchase>
    suspend fun savePurchase(purchase: TokenPurchase)
    suspend fun deletePurchase(id: String)
}

interface TariffRepository {
    fun observeTariffs(meterId: String): Flow<List<ElectricityTariff>>
    suspend fun getTariffAt(meterId: String, at: Instant): ElectricityTariff?
    suspend fun saveTariff(tariff: ElectricityTariff)
}
```

Repository APIs may be refined to support paging and transactional
writes.

## 8. Calculation Engine

The calculation engine must be pure Kotlin and deterministic. It must
not access Room, Android, network, OCR, or UI classes.

Suggested services:

-   `BalanceCalculator`
-   `UsageCalculator`
-   `DailyAverageCalculator`
-   `RemainingDaysEstimator`
-   `MonthlyReportCalculator`
-   `TariffResolver`

### 8.1 Interval Usage

For two consecutive valid readings A and B:

`Usage(B interval) = A.remaining + purchases(A.time, B.time] - B.remaining`

Use a clearly defined timestamp boundary: - Purchases strictly after
reading A and at or before reading B belong to the interval. - A
purchase with exactly the same timestamp as a reading requires a
deterministic ordering policy or a more precise event timestamp. - Store
timestamps consistently and display them in the meter's local timezone.

Reject or flag: - Negative interval usage. - Missing initial reading. -
Out-of-order or duplicate readings at the same timestamp. - Invalid
negative purchase values. - Purchases that cannot be unambiguously
assigned to an interval.

Do not silently clamp anomalous usage to zero. Return a domain
validation/anomaly result for the UI to explain.

### 8.2 Projected Balance

At a reference time after the latest actual reading:

`Projected balance = Latest actual balance + purchases after latest reading - estimated consumption after latest reading`

The consumption estimate uses a documented daily average. It is an
estimate, not a new meter reading.

### 8.3 Daily Average

Initial recommendation: - Calculate from valid measured intervals. - Use
total valid interval usage divided by total elapsed days for the
selected observation window (weighted by interval duration). - Prefer a
configurable recent window; an initial default such as 30 days can be
evaluated during implementation. - If the recent window has insufficient
data, optionally fall back to all valid history and clearly label the
basis. - Do not count overlapping intervals twice. - Define behavior for
partial days and same-day readings in tests.

### 8.4 Remaining Days

`Remaining days = max(projected balance, 0) / average daily usage`

If there is no valid positive average, return `Unavailable` rather than
infinity or an arbitrary estimate.

### 8.5 Remaining Energy Value

`Remaining energy value = estimated remaining kWh × applicable energy tariff`

This is an indicative energy value, not cash value or a refund of token
purchase amount. Any taxes or fees must be modeled separately if later
included.

### 8.6 Monthly Attribution

Default policy is reading-based: - Calculate usage between two
consecutive readings. - Attribute the entire interval usage to the
calendar month of the later reading. - Report the interval's start and
end dates so the user can understand the covered period. - Do not imply
that the interval usage occurred entirely within that calendar month.

Optional calendar estimate: - Allocate interval usage proportionally by
elapsed days across calendar months. - Label this as an estimate. - Keep
it separate from reading-based totals.

### 8.7 Monthly Cost

`Estimated usage cost = monthly attributed usage × tariff applicable to the usage interval`

If a tariff changes within a measured interval, exact consumption by
tariff period is unknown without an additional reading. The initial
policy should either: 1. Attribute the interval using the tariff
effective at the later reading, with a visible approximation label; or
2. Split the interval proportionally by days across tariff periods and
label it as estimated.

Prefer an explicit policy and tests. Do not silently claim exact cost
when the interval crosses a tariff change.

## 9. Use Cases

Initial use cases:

### Meter

-   `CreateMeterUseCase`
-   `ObserveMetersUseCase`
-   `UpdateMeterUseCase`

### Reading

-   `AddInitialBalanceUseCase`
-   `AddMeterReadingUseCase`
-   `UpdateMeterReadingUseCase`
-   `DeleteMeterReadingUseCase`
-   `ObserveMeterReadingsUseCase`

### Purchase

-   `AddTokenPurchaseUseCase`
-   `UpdateTokenPurchaseUseCase`
-   `DeleteTokenPurchaseUseCase`
-   `ObserveTokenPurchasesUseCase`

### Dashboard and Analytics

-   `ObserveDashboardUseCase`
-   `CalculateUsageSummaryUseCase`
-   `CalculateMonthlyReportUseCase`
-   `EstimateRemainingBalanceUseCase`

### Tariff

-   `AddTariffUseCase`
-   `ObserveTariffsUseCase`

### Account and Backup

-   `SignInWithGoogleUseCase`
-   `SignOutGoogleUseCase`
-   `RequestDriveAuthorizationUseCase`
-   `BackupToGoogleDriveUseCase`
-   `ListAvailableBackupsUseCase`
-   `RestoreFromGoogleDriveUseCase`
-   `ObserveBackupStatusUseCase`

## 10. OCR Design

Use CameraX for capture and on-device text recognition.

Flow: 1. Request camera permission when the user enters scan flow. 2.
Capture a photo. 3. Run OCR. 4. Extract candidate numeric strings. 5.
Present candidate(s) for user selection/correction. 6. Validate against
the latest reading and known purchases. 7. Save only after explicit
confirmation.

OCR extraction must not assume every number on the display is the kWh
balance. Keep the original OCR text for troubleshooting if the user
consents. Photo retention should be optional and documented.

If OCR fails or confidence is inadequate, fall back to manual input.

## 11. Google Identity and Profile

-   Use the official supported Android Google identity flow selected at
    implementation time.
-   Login is optional.
-   Store only the minimum profile data required for greeting and
    account display.
-   Use the provider's stable subject identifier as account identity.
-   Do not use email as the only stable identifier.
-   Never request or store Google passwords.
-   Keep sign-in state distinct from Drive authorization state.
-   Logout must not delete local electricity data.
-   Dashboard greeting falls back to a generic greeting when signed out.

Credential/token lifecycle must follow the official SDK. Do not store
access tokens in ordinary preferences or logs.

## 12. Google Drive Backup and Restore

### 12.1 Storage Strategy

Evaluate Google Drive application-specific storage (`appDataFolder`) as
the default because backups are private to the application and do not
clutter the user's visible Drive files. Confirm that the selected Google
authorization flow and Drive API scope support the intended UX before
implementation.

If users must browse or manually manage backup files in Drive, evaluate
a user-visible app folder as an alternative. The choice must be
documented before implementation.

### 12.2 Backup Format

Do not upload a live SQLite database file while it is being modified.

Create a consistent snapshot: 1. Use Room's supported database
consistency/backup strategy or export normalized records. 2. Include a
manifest. 3. Include schema version and app version. 4. Include creation
timestamp and backup ID. 5. Include integrity checksum. 6. Validate the
snapshot before upload.

Prefer a versioned archive containing structured records and metadata if
this makes migrations and validation safer than a raw database copy. The
exact format is an implementation decision.

### 12.3 Restore Safety

1.  Download selected backup to a temporary location.
2.  Validate file format, checksum, schema version, and required
    records.
3.  Show backup date and target account to the user.
4.  Explain whether restore replaces local data.
5.  Create a local safety backup where feasible.
6.  Restore in a controlled database transaction or replace the database
    atomically.
7.  Rebuild derived calculations from source records.
8.  Verify counts and relationships.
9.  Report success/failure.

Never partially overwrite local data without a recoverable strategy.

### 12.4 Sync Semantics

MVP provides controlled backup and restore, not real-time multi-device
sync.

-   Manual backup is required.
-   Automatic backup is optional.
-   Restore is user-initiated and confirmed.
-   Do not silently merge or overwrite divergent device datasets.
-   Track backup revision and source device metadata.
-   Multi-device conflict resolution is future scope.

### 12.5 WorkManager

Use WorkManager for deferrable automatic backup when the user enables
it. Respect network constraints, retry transient failures with backoff,
and report the last successful backup. Do not promise an exact execution
time.

## 13. UI Architecture

Use unidirectional data flow:

`Compose UI -> ViewModel -> UseCase -> Repository`

Each screen should expose: - Immutable UI state. - User
actions/events. - Loading, content, empty, and error states.

Suggested ViewModels: - `DashboardViewModel` - `TransactionsViewModel` -
`PurchaseViewModel` - `MeterReadingViewModel` - `ReportsViewModel` -
`SettingsViewModel` - `AccountViewModel`

Follow `docs/UI_DESIGN_GUIDELINES.md` for colors, typography, cards,
navigation, and accessibility.

## 14. Error Handling

Use typed domain/data errors where useful: - Validation error. -
Insufficient data. - Calculation anomaly. - Database error. - Permission
denied. - Authentication required. - Drive authorization expired. -
Network unavailable. - Backup invalid or unsupported schema. - Restore
conflict.

UI messages must be understandable to end users. Technical details
belong in diagnostic logs without exposing credentials, tokens, or
sensitive data.

## 15. Testing Strategy

### 15.1 Unit Tests

Calculation Engine tests: - Initial reading. - Reading without
purchases. - One purchase between readings. - Multiple purchases between
readings. - Promotional purchase where kWh is unusually high. - Reading
after purchase. - Negative usage anomaly. - Same-day readings. - Month
boundary. - Missing reading. - Tariff change. - Remaining days with no
usage history. - Rounding and large values.

Use real examples from the user's spreadsheet as fixtures, including
February 2025 and October/November 2026 examples. Confirm expected
values independently before locking assertions.

### 15.2 Data Tests

-   Room DAO CRUD.
-   Foreign-key constraints.
-   Ordering and time-boundary queries.
-   Database migration.
-   Transactional writes.
-   Backup export/import round-trip.

### 15.3 UI Tests

-   Purchase form validation.
-   Manual meter reading.
-   OCR result correction.
-   Dashboard actual/estimated labels.
-   Empty report.
-   Google sign-in states.
-   Backup and restore confirmation.

### 15.4 Integration Tests

-   OCR pipeline with sample meter images.
-   Google identity sign-in and sign-out.
-   Drive upload/download.
-   Invalid backup rejection.
-   Interrupted upload/download recovery.
-   Restore rollback on failure.

## 16. Security and Privacy

-   Request only necessary Android permissions.
-   Request camera permission only when scanning.
-   Request Google Drive access only when the user enables backup.
-   Use least-privilege Drive scope.
-   Do not log Google tokens, credentials, or private backup contents.
-   Keep local transaction data available after logout.
-   Validate all downloaded backup content.
-   Explain what data is uploaded to Google Drive.
-   Provide a clear backup deletion/disconnect policy if supported.
-   Consider Android backup behavior so local backup mechanisms do not
    unintentionally duplicate or conflict with the explicit Drive backup
    design.

## 17. Implementation Milestones

### Phase 1 -- Foundation

-   Create Android project.
-   Configure Kotlin, Compose, Material 3, Hilt, Room, DataStore.
-   Establish package structure and theme.
-   Add CI and baseline tests.

### Phase 2 -- Local Ledger

-   Meter setup.
-   Initial reading.
-   Token purchase.
-   Meter reading.
-   DAO and repository implementations.

### Phase 3 -- Calculation Engine

-   Interval reconciliation.
-   Daily average.
-   Projected balance.
-   Remaining value and days.
-   Monthly report.
-   Spreadsheet fixture tests.

### Phase 4 -- Product UI

-   Dashboard.
-   Purchase and reading forms.
-   Transaction history.
-   Reports.
-   Tariff settings.

### Phase 5 -- Smart Capture

-   CameraX.
-   OCR.
-   Candidate extraction.
-   Review and correction flow.

### Phase 6 -- Google Integration

-   Google sign-in.
-   Dashboard greeting.
-   Drive authorization.
-   Backup and restore.
-   Backup status.
-   Optional WorkManager backup.

### Phase 7 -- Release Readiness

-   Accessibility.
-   Performance.
-   Migration and restore testing.
-   Privacy review.
-   Play Store assets and release.

## 18. Open Decisions

The following must be resolved during implementation: 1. Final Android
application ID and minimum SDK. 2. Exact stable dependency versions. 3.
Google Identity implementation and consent UX. 4. Drive `appDataFolder`
versus user-visible folder. 5. Backup archive format and migration
policy. 6. Automatic backup trigger/frequency. 7. Default daily-average
observation window. 8. Tariff-change allocation for intervals without a
reading. 9. OCR candidate selection rules for supported meter types. 10.
Whether meter photos are retained locally.

**End of TDD v1.0**
