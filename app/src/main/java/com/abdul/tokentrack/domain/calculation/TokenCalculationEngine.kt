package com.abdul.tokentrack.domain.calculation

import com.abdul.tokentrack.domain.model.CalculationResult
import com.abdul.tokentrack.domain.model.ElectricityTariff
import com.abdul.tokentrack.domain.model.MeterReading
import com.abdul.tokentrack.domain.model.TokenPurchase
import com.abdul.tokentrack.domain.model.UsageInterval
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Pure Kotlin calculation engine. Energy is stored in milli-kWh.
 * Tariff is stored in hundredths of Rupiah per kWh.
 */
class TokenCalculationEngine {

    fun calculateIntervalUsage(
        start: MeterReading,
        end: MeterReading,
        purchases: List<TokenPurchase>
    ): CalculationResult<UsageInterval> {
        if (start.meterId != end.meterId) {
            return CalculationResult.Invalid("Readings belong to different meters.")
        }
        if (end.recordedAtEpochMillis <= start.recordedAtEpochMillis) {
            return CalculationResult.Invalid("End reading must be later than start reading.")
        }
        if (start.remainingMilliKwh < 0L || end.remainingMilliKwh < 0L) {
            return CalculationResult.Invalid("Meter balance cannot be negative.")
        }

        val intervalPurchases = purchases.filter {
            it.meterId == start.meterId &&
                it.purchasedAtEpochMillis >= start.recordedAtEpochMillis &&
                it.purchasedAtEpochMillis < end.recordedAtEpochMillis
        }

        if (intervalPurchases.any { it.receivedMilliKwh < 0L || it.purchaseAmountRupiah < 0L }) {
            return CalculationResult.Invalid("Purchase amount and received kWh cannot be negative.")
        }

        val purchasedMilliKwh = intervalPurchases.sumOf { it.receivedMilliKwh }
        val expectedBalance = start.remainingMilliKwh + purchasedMilliKwh
        val usage = expectedBalance - end.remainingMilliKwh

        if (usage < 0L) {
            return CalculationResult.Invalid(
                "Calculated usage is negative. Check readings and purchases in this interval."
            )
        }

        return CalculationResult.Success(
            UsageInterval(
                meterId = start.meterId,
                startReadingId = start.id,
                endReadingId = end.id,
                startEpochMillis = start.recordedAtEpochMillis,
                endEpochMillis = end.recordedAtEpochMillis,
                usageMilliKwh = usage,
                purchaseMilliKwh = purchasedMilliKwh
            )
        )
    }

    /**
     * Builds intervals only between adjacent readings. Purchases at the opening reading timestamp
     * belong to the interval after that reading; purchases at the closing timestamp do not.
     * This gives same-timestamp events one deterministic interval and avoids double counting.
     */
    fun calculateIntervals(
        readings: List<MeterReading>,
        purchases: List<TokenPurchase>
    ): List<CalculationResult<UsageInterval>> {
        val sorted = readings.sortedBy { it.recordedAtEpochMillis }
        if (sorted.size < 2) return emptyList()

        return sorted.zipWithNext { start, end ->
            calculateIntervalUsage(start, end, purchases)
        }
    }

    fun calculateAverageDailyUsageMilliKwh(
        intervals: List<UsageInterval>
    ): BigDecimal? {
        // A very short interval can produce an unrealistic daily average
        // (for example, 3.5 kWh measured over one minute). Keep it for usage
        // reporting, but exclude it from the daily-rate estimate.
        val validIntervals = intervals.filter {
            it.endEpochMillis - it.startEpochMillis >= MIN_INTERVAL_FOR_DAILY_AVERAGE_MILLIS &&
                it.usageMilliKwh >= 0L
        }
        if (validIntervals.isEmpty()) return null

        val totalUsage = validIntervals.sumOf { it.usageMilliKwh }
        val totalElapsedMillis = validIntervals.sumOf {
            it.endEpochMillis - it.startEpochMillis
        }
        if (totalElapsedMillis <= 0L) return null

        return BigDecimal(totalUsage)
            .multiply(MILLIS_PER_DAY)
            .divide(BigDecimal(totalElapsedMillis), 6, RoundingMode.HALF_UP)
    }

    fun estimateCurrentBalanceMilliKwh(
        latestReading: MeterReading,
        purchasesAfterReading: List<TokenPurchase>,
        averageDailyUsageMilliKwh: BigDecimal?,
        nowEpochMillis: Long
    ): Long? {
        if (nowEpochMillis < latestReading.recordedAtEpochMillis) return null
        if (latestReading.remainingMilliKwh < 0L) return null

        val purchases = purchasesAfterReading.filter {
            it.meterId == latestReading.meterId &&
                it.purchasedAtEpochMillis >= latestReading.recordedAtEpochMillis &&
                it.purchasedAtEpochMillis <= nowEpochMillis
        }
        if (purchases.any { it.receivedMilliKwh < 0L }) return null

        val purchased = purchases.sumOf { it.receivedMilliKwh }
        val elapsedMillis = nowEpochMillis - latestReading.recordedAtEpochMillis
        val estimatedUsage = averageDailyUsageMilliKwh?.let {
            it.multiply(BigDecimal(elapsedMillis))
                .divide(MILLIS_PER_DAY, 0, RoundingMode.HALF_UP)
                .longValueExact()
        } ?: 0L

        return (latestReading.remainingMilliKwh + purchased - estimatedUsage).coerceAtLeast(0L)
    }

    fun calculateRemainingDays(
        balanceMilliKwh: Long,
        averageDailyUsageMilliKwh: BigDecimal?
    ): BigDecimal? {
        if (balanceMilliKwh < 0L) return null
        if (averageDailyUsageMilliKwh == null || averageDailyUsageMilliKwh <= BigDecimal.ZERO) {
            return null
        }
        return BigDecimal(balanceMilliKwh)
            .divide(averageDailyUsageMilliKwh, 1, RoundingMode.HALF_UP)
    }

    /**
     * Returns an indicative energy value in whole Rupiah.
     * It is not a cash/refund value.
     */
    fun calculateRemainingEnergyValueRupiah(
        balanceMilliKwh: Long,
        tariffPerKwhScaled: Long
    ): Long? {
        if (balanceMilliKwh < 0L || tariffPerKwhScaled < 0L) return null
        return BigDecimal(balanceMilliKwh)
            .multiply(BigDecimal(tariffPerKwhScaled))
            .divide(BigDecimal(100_000L), 0, RoundingMode.HALF_UP)
            .longValueExact()
    }

    fun estimateExhaustionDate(
        today: LocalDate,
        remainingDays: BigDecimal
    ): LocalDate {
        val roundedDays = remainingDays.setScale(0, RoundingMode.CEILING).longValueExact()
        return today.plusDays(roundedDays)
    }

    /**
     * The default report attribution is reading-based: an interval is assigned
     * to the calendar month containing its closing reading.
     */
    fun calculateMonthlyUsageMilliKwh(
        intervals: List<UsageInterval>,
        year: Int,
        month: Int,
        zoneId: ZoneId
    ): Long {
        return intervals.filter { interval ->
            val closingDate = Instant.ofEpochMilli(interval.endEpochMillis)
                .atZone(zoneId)
                .toLocalDate()
            closingDate.year == year && closingDate.monthValue == month
        }.sumOf { it.usageMilliKwh }
    }

    fun resolveTariffAt(
        tariffs: List<ElectricityTariff>,
        meterId: String,
        atEpochMillis: Long
    ): ElectricityTariff? = tariffs
        .asSequence()
        .filter {
            it.meterId == meterId && it.effectiveFromEpochMillis <= atEpochMillis
        }
        .maxByOrNull { it.effectiveFromEpochMillis }

    fun calculateMonthlyCostRupiah(
        intervals: List<UsageInterval>,
        tariffs: List<ElectricityTariff>,
        meterId: String,
        year: Int,
        month: Int,
        zoneId: ZoneId
    ): Long? {
        val monthIntervals = intervals.filter { interval ->
            val closingDate = Instant.ofEpochMilli(interval.endEpochMillis)
                .atZone(zoneId)
                .toLocalDate()
            closingDate.year == year && closingDate.monthValue == month
        }
        if (monthIntervals.isEmpty()) return 0L

        var total = BigDecimal.ZERO
        for (interval in monthIntervals) {
            val tariff = resolveTariffAt(tariffs, meterId, interval.endEpochMillis)
                ?: return null
            val intervalCost = BigDecimal(interval.usageMilliKwh)
                .multiply(BigDecimal(tariff.tariffPerKwhScaled))
                .divide(BigDecimal(100_000L), 8, RoundingMode.HALF_UP)
            total = total.add(intervalCost)
        }
        return total.setScale(0, RoundingMode.HALF_UP).longValueExact()
    }

    companion object {
        private val MILLIS_PER_DAY = BigDecimal(86_400_000L)
        private const val MIN_INTERVAL_FOR_DAILY_AVERAGE_MILLIS = 6L * 60L * 60L * 1000L
    }
}
