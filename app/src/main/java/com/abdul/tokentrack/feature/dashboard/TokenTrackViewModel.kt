package com.abdul.tokentrack.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abdul.tokentrack.data.local.entity.MeterEntity
import com.abdul.tokentrack.domain.model.MeterReading
import com.abdul.tokentrack.domain.model.TokenPurchase
import com.abdul.tokentrack.domain.calculation.TokenCalculationEngine
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import com.abdul.tokentrack.domain.usecase.AddInitialBalanceUseCase
import com.abdul.tokentrack.domain.usecase.AddMeterReadingUseCase
import com.abdul.tokentrack.domain.usecase.AddMeterUseCase
import com.abdul.tokentrack.domain.usecase.AddTokenPurchaseUseCase
import com.abdul.tokentrack.domain.usecase.AddTariffUseCase
import com.abdul.tokentrack.domain.usecase.CalculateDashboardUseCase
import com.abdul.tokentrack.domain.usecase.DashboardSummary
import com.abdul.tokentrack.domain.usecase.ObserveMetersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionRowUi(
    val title: String,
    val subtitle: String,
    val amount: String,
    val isPurchase: Boolean,
    val sortTimestamp: Long,
    val recordId: String,
    val rawAmountRupiah: String = "",
    val rawKwh: String = "",
    val rawNotes: String = "",
    val isInitialBalance: Boolean = false
)

data class MonthlyReportRowUi(
    val monthLabel: String,
    val periodLabel: String,
    val usageKwh: String,
    val estimatedCost: String,
    val hasTariff: Boolean,
    val monthStartEpochMillis: Long = 0L,
    val usageMilliKwh: Long = 0L,
    val estimatedCostRupiah: Long? = null,
    val hasUsageData: Boolean = false,
    val elapsedMillis: Long = 0L
)

data class TokenTrackUiState(
    val isLoading: Boolean = true,
    val meterId: String? = null,
    val meterName: String = "Rumah",
    val requiresSetup: Boolean = false,
    val actualBalance: String = "—",
    val projectedBalance: String = "—",
    val averageDaily: String = "—",
    val remainingDays: String = "—",
    val monthlyUsage: String = "—",
    val estimatedValue: String = "—",
    val tariffPerKwh: String = "Belum diatur",
    val monthlyEstimatedCost: String = "—",
    val reportBars: List<Pair<String, Float>> = emptyList(),
    val reportCostBars: List<Pair<String, Float>> = emptyList(),
    val monthlyReports: List<MonthlyReportRowUi> = emptyList(),
    val transactions: List<TransactionRowUi> = emptyList(),
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

@HiltViewModel
class TokenTrackViewModel @Inject constructor(
    private val observeMeters: ObserveMetersUseCase,
    private val addMeter: AddMeterUseCase,
    private val addInitialBalance: AddInitialBalanceUseCase,
    private val addMeterReading: AddMeterReadingUseCase,
    private val addTokenPurchase: AddTokenPurchaseUseCase,
    private val addTariff: AddTariffUseCase,
    private val calculateDashboard: CalculateDashboardUseCase,
    private val calculationEngine: TokenCalculationEngine,
    private val repository: TokenTrackRepository,
    private val editPurchase: com.abdul.tokentrack.domain.usecase.EditTokenPurchaseUseCase,
    private val editReading: com.abdul.tokentrack.domain.usecase.EditMeterReadingUseCase,
    private val deletePurchase: com.abdul.tokentrack.domain.usecase.DeleteTokenPurchaseUseCase,
    private val deleteReading: com.abdul.tokentrack.domain.usecase.DeleteMeterReadingUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TokenTrackUiState())
    val uiState: StateFlow<TokenTrackUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeMeters().collectLatest { meters ->
                val meter = meters.firstOrNull()
                if (meter == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        meterId = null,
                        requiresSetup = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        meterId = meter.id,
                        meterName = meter.name,
                        requiresSetup = false
                    )
                    observeMeterData(meter)
                }
            }
        }
    }

    private suspend fun observeMeterData(meter: MeterEntity) {
        combine(
            repository.observeReadings(meter.id),
            repository.observePurchases(meter.id),
            repository.observeTariffs(meter.id)
        ) { readings, purchases, tariffs -> Triple(readings, purchases, tariffs) }
            .collectLatest { (readings, purchases, tariffs) ->
            val summary = calculateDashboard(meter.id)
            val tariff = calculationEngine.resolveTariffAt(tariffs, meter.id, System.currentTimeMillis())
            val projectedMilliKwh = summary.projectedBalanceKwh
                ?.multiply(java.math.BigDecimal(1000))
                ?.setScale(0, java.math.RoundingMode.HALF_UP)?.toLong()
            val energyValue = if (tariff != null && projectedMilliKwh != null) {
                calculationEngine.calculateRemainingEnergyValueRupiah(projectedMilliKwh, tariff.tariffPerKwhScaled)
            } else null
            val currentMonth = java.time.LocalDate.now()
            val monthCost = calculationEngine.calculateMonthlyCostRupiah(
                summary.usageIntervals, tariffs, meter.id, currentMonth.year,
                currentMonth.monthValue, java.time.ZoneId.systemDefault()
            )
            val reportBars = buildMonthlyBars(summary.usageIntervals)
            val reportCostBars = buildMonthlyCostBars(summary.usageIntervals, tariffs, meter.id)
            val monthlyReports = buildMonthlyReports(summary.usageIntervals, tariffs, meter.id)
            _uiState.value = _uiState.value.copy(
                estimatedValue = energyValue?.let { rupiah(it) } ?: "Belum ada tarif",
                tariffPerKwh = tariff?.let {
                    java.math.BigDecimal(it.tariffPerKwhScaled).divide(java.math.BigDecimal(100))
                        .stripTrailingZeros().toPlainString() + " Rp/kWh"
                } ?: "Belum diatur",
                monthlyEstimatedCost = monthCost?.let { rupiah(it) } ?: "Tarif belum tersedia",
                reportBars = reportBars,
                reportCostBars = reportCostBars,
                monthlyReports = monthlyReports,
                actualBalance = summary.actualBalanceKwh?.let { "${it.stripTrailingZeros().toPlainString()} kWh" } ?: "Belum ada saldo",
                projectedBalance = summary.projectedBalanceKwh?.let { "${it.stripTrailingZeros().toPlainString()} kWh" } ?: "Belum cukup data",
                averageDaily = summary.averageDailyUsageKwh?.let { "${it.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString()} kWh/hari" } ?: "Belum cukup data",
                remainingDays = summary.remainingDays?.let { "${it.setScale(1, java.math.RoundingMode.HALF_UP).toPlainString()} hari" } ?: "—",
                monthlyUsage = monthlyUsageText(summary),
                transactions = buildList {
                    purchases.forEach {
                        add(TransactionRowUi(
                            "Pembelian token",
                            "Dibeli: ${formatDate(it.purchasedAtEpochMillis)} • Dicatat: ${formatDate(it.createdAtEpochMillis)} • ${rupiah(it.purchaseAmountRupiah)}",
                            "+${formatKwh(it.receivedMilliKwh)} kWh",
                            true,
                            it.purchasedAtEpochMillis,
                            it.id,
                            rawAmountRupiah = it.purchaseAmountRupiah.toString(),
                            rawKwh = formatKwh(it.receivedMilliKwh),
                            rawNotes = it.notes.orEmpty()
                        ))
                    }
                    readings.forEach {
                        add(TransactionRowUi(
                            if (it.type.name == "INITIAL_BALANCE") "Saldo awal meter" else "Pembacaan meter",
                            formatDate(it.recordedAtEpochMillis),
                            "${formatKwh(it.remainingMilliKwh)} kWh",
                            false,
                            it.recordedAtEpochMillis,
                            it.id,
                            rawKwh = formatKwh(it.remainingMilliKwh),
                            isInitialBalance = it.type.name == "INITIAL_BALANCE"
                        ))
                    }
                }.sortedByDescending { row -> row.sortTimestamp }
            )
        }
    }

    fun createMeterAndInitialBalance(name: String, balanceKwh: String, recordedAt: Long) {
        val balance = balanceKwh.toDoubleOrNull()
        if (balance == null || !balance.isFinite() || balance < 0.0) {
            showError("Saldo awal harus berupa angka kWh yang valid.")
            return
        }
        viewModelScope.launch {
            val meterResult = addMeter(name)
            meterResult.onSuccess { id ->
                addInitialBalance(id, balance, recordedAt).onSuccess {
                    _uiState.value = _uiState.value.copy(infoMessage = "Meter dan saldo awal berhasil disimpan.", errorMessage = null)
                }.onFailure { showError(it.message ?: "Gagal menyimpan saldo awal.") }
            }.onFailure { showError(it.message ?: "Gagal membuat meter.") }
        }
    }

    fun savePurchase(
        amount: String,
        receivedKwh: String,
        notes: String,
        purchasedAt: Long
    ) {
        val meterId = _uiState.value.meterId ?: return
        val amountValue = amount.filter { it.isDigit() }.toLongOrNull()
        val kwhValue = receivedKwh.replace(",", ".").toDoubleOrNull()
        if (amountValue == null || kwhValue == null) {
            showError("Isi nominal rupiah dan kWh diterima dengan benar.")
            return
        }
        viewModelScope.launch {
            addTokenPurchase(
                meterId = meterId,
                amountRupiah = amountValue,
                receivedKwh = kwhValue,
                purchasedAt = purchasedAt,
                notes = notes
            )
                .onSuccess { _uiState.value = _uiState.value.copy(infoMessage = "Pembelian token berhasil disimpan.", errorMessage = null) }
                .onFailure { showError(it.message ?: "Gagal menyimpan pembelian.") }
        }
    }

    fun saveReading(balance: String, recordedAt: Long) {
        val meterId = _uiState.value.meterId ?: return
        val kwhValue = balance.replace(",", ".").toDoubleOrNull()
        if (kwhValue == null) {
            showError("Saldo meter harus berupa angka kWh.")
            return
        }
        viewModelScope.launch {
            addMeterReading(meterId, kwhValue, recordedAt)
                .onSuccess { _uiState.value = _uiState.value.copy(infoMessage = "Pembacaan meter berhasil disimpan.", errorMessage = null) }
                .onFailure { showError(it.message ?: "Gagal menyimpan pembacaan.") }
        }
    }


    fun saveTariff(tariff: String, effectiveFrom: Long) {
        val meterId = _uiState.value.meterId ?: return
        viewModelScope.launch {
            addTariff(meterId, tariff, effectiveFrom)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        infoMessage = "Tarif listrik berhasil disimpan.",
                        errorMessage = null
                    )
                }
                .onFailure { showError(it.message ?: "Gagal menyimpan tarif.") }
        }
    }

    private fun buildMonthlyBars(
        intervals: List<com.abdul.tokentrack.domain.model.UsageInterval>
    ): List<Pair<String, Float>> {
        val zone = java.time.ZoneId.systemDefault()
        val today = java.time.LocalDate.now()
        return (5 downTo 0).map { offset ->
            val month = today.minusMonths(offset.toLong())
            val usage = intervals.filter { interval ->
                val date = java.time.Instant.ofEpochMilli(interval.endEpochMillis)
                    .atZone(zone).toLocalDate()
                date.year == month.year && date.monthValue == month.monthValue
            }.sumOf { it.usageMilliKwh }
            val label = month.month.getDisplayName(
                java.time.format.TextStyle.SHORT,
                java.util.Locale.forLanguageTag("id-ID")
            )
            label to (usage / 1000f)
        }
    }


    private fun buildMonthlyCostBars(
        intervals: List<com.abdul.tokentrack.domain.model.UsageInterval>,
        tariffs: List<com.abdul.tokentrack.domain.model.ElectricityTariff>,
        meterId: String
    ): List<Pair<String, Float>> {
        val zone = java.time.ZoneId.systemDefault()
        val today = java.time.LocalDate.now()
        return (5 downTo 0).map { offset ->
            val month = today.minusMonths(offset.toLong())
            val monthHasUsage = intervals.any { interval ->
                val closingDate = java.time.Instant.ofEpochMilli(interval.endEpochMillis)
                    .atZone(zone).toLocalDate()
                closingDate.year == month.year && closingDate.monthValue == month.monthValue
            }
            val cost = if (monthHasUsage) {
                calculationEngine.calculateMonthlyCostRupiah(
                    intervals = intervals,
                    tariffs = tariffs,
                    meterId = meterId,
                    year = month.year,
                    month = month.monthValue,
                    zoneId = zone
                )
            } else null
            val label = month.month.getDisplayName(
                java.time.format.TextStyle.SHORT,
                java.util.Locale.forLanguageTag("id-ID")
            )
            label to (cost?.toFloat() ?: -1f)
        }
    }


    private fun buildMonthlyReports(
        intervals: List<com.abdul.tokentrack.domain.model.UsageInterval>,
        tariffs: List<com.abdul.tokentrack.domain.model.ElectricityTariff>,
        meterId: String
    ): List<MonthlyReportRowUi> {
        if (intervals.isEmpty()) return emptyList()

        val zone = java.time.ZoneId.systemDefault()
        val firstMonth = java.time.Instant.ofEpochMilli(
            intervals.minOf { it.endEpochMillis }
        ).atZone(zone).toLocalDate().withDayOfMonth(1)
        val currentMonth = java.time.LocalDate.now().withDayOfMonth(1)
        val monthCount = java.time.temporal.ChronoUnit.MONTHS
            .between(firstMonth, currentMonth).toInt().coerceAtLeast(0)

        return (0..monthCount).map { offset ->
            val month = firstMonth.plusMonths(offset.toLong())
            val monthIntervals = intervals.filter { interval ->
                val closing = java.time.Instant.ofEpochMilli(interval.endEpochMillis)
                    .atZone(zone).toLocalDate()
                closing.year == month.year && closing.monthValue == month.monthValue
            }
            val usageMilli = monthIntervals.sumOf { it.usageMilliKwh }
            val cost = if (monthIntervals.isEmpty()) null else {
                calculationEngine.calculateMonthlyCostRupiah(
                    intervals = intervals,
                    tariffs = tariffs,
                    meterId = meterId,
                    year = month.year,
                    month = month.monthValue,
                    zoneId = zone
                )
            }
            val first = monthIntervals.minByOrNull { it.startEpochMillis }
            val last = monthIntervals.maxByOrNull { it.endEpochMillis }
            val monthLabel = month.month.getDisplayName(
                java.time.format.TextStyle.FULL,
                java.util.Locale.forLanguageTag("id-ID")
            ).replaceFirstChar { it.uppercase() } + " ${month.year}"
            val period = if (first != null && last != null) {
                "${formatDate(first.startEpochMillis)} – ${formatDate(last.endEpochMillis)}"
            } else {
                "Belum ada interval pembacaan valid"
            }
            MonthlyReportRowUi(
                monthLabel = monthLabel,
                periodLabel = period,
                usageKwh = "${formatKwh(usageMilli)} kWh",
                estimatedCost = cost?.let { rupiah(it) }
                    ?: if (monthIntervals.isEmpty()) "Belum ada data" else "Tarif belum tersedia",
                hasTariff = cost != null,
                monthStartEpochMillis = month.atStartOfDay(zone).toInstant().toEpochMilli(),
                usageMilliKwh = usageMilli,
                estimatedCostRupiah = cost,
                hasUsageData = monthIntervals.isNotEmpty(),
                elapsedMillis = monthIntervals.sumOf { (it.endEpochMillis - it.startEpochMillis).coerceAtLeast(0L) }
            )
        }.asReversed()
    }


    fun editPurchaseRecord(
        id: String,
        amount: String,
        receivedKwh: String,
        notes: String,
        purchasedAt: Long
    ) {
        val amountValue = amount.filter(Char::isDigit).toLongOrNull()
        val kwhValue = receivedKwh.replace(",", ".").toDoubleOrNull()
        if (amountValue == null || kwhValue == null) {
            showError("Nominal dan kWh harus diisi dengan benar.")
            return
        }
        viewModelScope.launch {
            editPurchase(id, amountValue, kwhValue, purchasedAt, notes)
                .onSuccess { _uiState.value = _uiState.value.copy(infoMessage = "Pembelian berhasil diperbarui.", errorMessage = null) }
                .onFailure { showError(it.message ?: "Gagal memperbarui pembelian.") }
        }
    }

    fun editReadingRecord(id: String, balance: String, recordedAt: Long) {
        val kwhValue = balance.replace(",", ".").toDoubleOrNull()
        if (kwhValue == null) {
            showError("Saldo meter harus berupa angka yang valid.")
            return
        }
        viewModelScope.launch {
            editReading(id, kwhValue, recordedAt)
                .onSuccess { _uiState.value = _uiState.value.copy(infoMessage = "Pembacaan meter berhasil diperbarui.", errorMessage = null) }
                .onFailure { showError(it.message ?: "Gagal memperbarui pembacaan.") }
        }
    }

    fun deleteRecord(id: String, isPurchase: Boolean) {
        viewModelScope.launch {
            val result = if (isPurchase) deletePurchase(id) else deleteReading(id)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(infoMessage = "Data berhasil dihapus dari histori aktif.", errorMessage = null)
            }.onFailure { showError(it.message ?: "Data tidak dapat dihapus.") }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, infoMessage = null)
    }

    private fun showError(message: String) {
        _uiState.value = _uiState.value.copy(errorMessage = message, infoMessage = null)
    }

    private fun monthlyUsageText(summary: DashboardSummary): String {
        val now = java.time.LocalDate.now()
        val usage = summary.usageIntervals.filter {
            val date = java.time.Instant.ofEpochMilli(it.endEpochMillis)
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            date.year == now.year && date.month == now.month
        }.sumOf { it.usageMilliKwh }
        return if (summary.usageIntervals.isEmpty()) "Belum ada data" else "${formatKwh(usage)} kWh"
    }

    private fun formatKwh(milli: Long) =
        java.math.BigDecimal(milli).divide(java.math.BigDecimal(1000))
            .stripTrailingZeros().toPlainString()

    private fun rupiah(value: Long) =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(value).substringBefore(",00")

    private fun formatDate(epoch: Long) =
        java.text.SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(java.util.Date(epoch))
}
