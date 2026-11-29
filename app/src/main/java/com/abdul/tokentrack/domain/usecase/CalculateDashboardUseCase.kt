package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.domain.calculation.TokenCalculationEngine
import com.abdul.tokentrack.domain.model.CalculationResult
import com.abdul.tokentrack.domain.model.UsageInterval
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import java.math.BigDecimal
import javax.inject.Inject

data class DashboardSummary(
    val actualBalanceKwh: BigDecimal?,
    val projectedBalanceKwh: BigDecimal?,
    val averageDailyUsageKwh: BigDecimal?,
    val remainingDays: BigDecimal?,
    val usageIntervals: List<UsageInterval>,
    val anomalyCount: Int
)

class CalculateDashboardUseCase @Inject constructor(
    private val repository: TokenTrackRepository,
    private val engine: TokenCalculationEngine
) {
    suspend operator fun invoke(meterId: String, now: Long = System.currentTimeMillis()): DashboardSummary {
        val readings = repository.getAllReadings(meterId)
        val purchases = repository.getPurchasesBetween(meterId, Long.MIN_VALUE, now)
        val validIntervals = engine.calculateIntervals(readings, purchases).mapNotNull {
            (it as? CalculationResult.Success)?.value
        }
        val anomalyCount = engine.calculateIntervals(readings, purchases).count { it is CalculationResult.Invalid }
        val average = engine.calculateAverageDailyUsageMilliKwh(validIntervals)
        val latest = readings.maxByOrNull { it.recordedAtEpochMillis }
        val actual = latest?.let { BigDecimal(it.remainingMilliKwh).divide(BigDecimal(1000)) }
        val purchasesAfter = latest?.let {
            repository.getPurchasesBetween(meterId, it.recordedAtEpochMillis, now)
        }.orEmpty()
        val projectedMilli = latest?.let {
            engine.estimateCurrentBalanceMilliKwh(it, purchasesAfter, average, now)
        }
        val projected = projectedMilli?.let { BigDecimal(it).divide(BigDecimal(1000)) }
        val days = projectedMilli?.let { engine.calculateRemainingDays(it, average) }
        return DashboardSummary(
            actualBalanceKwh = actual,
            projectedBalanceKwh = projected,
            averageDailyUsageKwh = average?.divide(BigDecimal(1000)),
            remainingDays = days,
            usageIntervals = validIntervals,
            anomalyCount = anomalyCount
        )
    }
}
