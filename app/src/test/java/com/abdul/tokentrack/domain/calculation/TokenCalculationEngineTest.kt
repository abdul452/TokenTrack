package com.abdul.tokentrack.domain.calculation

import com.abdul.tokentrack.domain.model.CalculationResult
import com.abdul.tokentrack.domain.model.ElectricityTariff
import com.abdul.tokentrack.domain.model.MeterReading
import com.abdul.tokentrack.domain.model.ReadingType
import com.abdul.tokentrack.domain.model.TokenPurchase
import com.abdul.tokentrack.domain.model.UsageInterval
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenCalculationEngineTest {
    private val engine = TokenCalculationEngine()
    private val zone = ZoneId.of("Asia/Jakarta")

    @Test
    fun february2025SpreadsheetExample_calculatesUsageOf10_57Kwh() {
        val start = reading("start", "meter-1", "2025-02-08T00:00:00+07:00", 1_496_930)
        val end = reading("end", "meter-1", "2025-02-16T00:00:00+07:00", 3_030_860)
        val purchases = listOf(
            purchase("p1", "2025-02-09T08:00:00+07:00", 133_200),
            purchase("p2", "2025-02-09T08:01:00+07:00", 665_600),
            purchase("p3", "2025-02-09T08:02:00+07:00", 665_600),
            purchase("p4", "2025-02-09T08:03:00+07:00", 26_700),
            purchase("p5", "2025-02-09T08:04:00+07:00", 26_700),
            purchase("p6", "2025-02-09T08:05:00+07:00", 26_700)
        )

        val result = engine.calculateIntervalUsage(start, end, purchases)

        assertTrue(result is CalculationResult.Success)
        val interval = (result as CalculationResult.Success).value
        assertEquals(1_544_500L, interval.purchaseMilliKwh)
        assertEquals(10_570L, interval.usageMilliKwh)
    }

    @Test
    fun octoberNovemberSpreadsheetExample_calculatesUsageOf70_68Kwh() {
        val start = reading("start", "meter-1", "2026-10-03T00:00:00+07:00", 1_782_880)
        val end = reading("end", "meter-1", "2026-11-01T00:00:00+07:00", 1_712_200)

        val result = engine.calculateIntervalUsage(start, end, emptyList())

        assertTrue(result is CalculationResult.Success)
        assertEquals(70_680L, (result as CalculationResult.Success).value.usageMilliKwh)
    }

    @Test
    fun intervalIgnoresPurchasesOutsideItsTimeWindow() {
        val start = reading("start", "meter-1", "2025-01-01T00:00:00+07:00", 100_000)
        val end = reading("end", "meter-1", "2025-01-02T00:00:00+07:00", 120_000)
        val purchases = listOf(
            purchase("before", "2024-12-31T23:00:00+07:00", 50_000),
            purchase("inside", "2025-01-01T12:00:00+07:00", 30_000),
            purchase("after", "2025-01-03T00:00:00+07:00", 50_000)
        )

        val result = engine.calculateIntervalUsage(start, end, purchases)

        assertEquals(10_000L, (result as CalculationResult.Success).value.usageMilliKwh)
    }

    @Test
    fun negativeUsageIsReturnedAsAnomaly() {
        val start = reading("start", "meter-1", "2025-01-01T00:00:00+07:00", 100_000)
        val end = reading("end", "meter-1", "2025-01-02T00:00:00+07:00", 110_000)

        val result = engine.calculateIntervalUsage(start, end, emptyList())

        assertTrue(result is CalculationResult.Invalid)
    }

    @Test
    fun averageDailyUsageUsesTotalElapsedTime() {
        val interval = UsageInterval(
            meterId = "meter-1",
            startReadingId = "a",
            endReadingId = "b",
            startEpochMillis = 0L,
            endEpochMillis = 2L * 86_400_000L,
            usageMilliKwh = 20_000L,
            purchaseMilliKwh = 0L
        )

        assertEquals(
            BigDecimal("10000.000000"),
            engine.calculateAverageDailyUsageMilliKwh(listOf(interval))
        )
    }

    @Test
    fun remainingEnergyValueUsesScaledTariff() {
        // 600 kWh * Rp1,444.70 = Rp866,820
        assertEquals(
            866_820L,
            engine.calculateRemainingEnergyValueRupiah(
                balanceMilliKwh = 600_000L,
                tariffPerKwhScaled = 144_470L
            )
        )
    }

    @Test
    fun remainingDaysIsUnavailableWithoutUsageHistory() {
        assertNull(engine.calculateRemainingDays(600_000L, null))
        assertNull(engine.calculateRemainingDays(600_000L, BigDecimal.ZERO))
    }

    @Test
    fun readingBasedMonthlyUsageBelongsToClosingReadingMonth() {
        val interval = UsageInterval(
            meterId = "meter-1",
            startReadingId = "a",
            endReadingId = "b",
            startEpochMillis = java.time.Instant.parse("2026-10-29T17:00:00Z").toEpochMilli(),
            endEpochMillis = java.time.Instant.parse("2026-11-01T00:00:00Z").toEpochMilli(),
            usageMilliKwh = 7_490L,
            purchaseMilliKwh = 0L
        )

        assertEquals(7_490L, engine.calculateMonthlyUsageMilliKwh(listOf(interval), 2026, 11, zone))
        assertEquals(0L, engine.calculateMonthlyUsageMilliKwh(listOf(interval), 2026, 10, zone))
    }

    @Test
    fun tariffResolverUsesLatestEffectiveTariff() {
        val tariffs = listOf(
            ElectricityTariff("old", "meter-1", 144_470L, 1_000L),
            ElectricityTariff("new", "meter-1", 1_700_000L, 2_000L)
        )

        assertEquals("new", engine.resolveTariffAt(tariffs, "meter-1", 2_500L)?.id)
        assertEquals("old", engine.resolveTariffAt(tariffs, "meter-1", 1_500L)?.id)
    }


    @Test
    fun purchaseAtSameTimestampAsInitialReadingIsAddedToProjectedBalance() {
        val start = reading("start", "meter-1", "2025-01-01T00:00:00+07:00", 49_850)
        val sameTimestampPurchase = purchase("p1", "2025-01-01T00:00:00+07:00", 26_700)

        val projected = engine.estimateCurrentBalanceMilliKwh(
            latestReading = start,
            purchasesAfterReading = listOf(sameTimestampPurchase),
            averageDailyUsageMilliKwh = null,
            nowEpochMillis = start.recordedAtEpochMillis
        )

        assertEquals(76_550L, projected)
    }

    @Test
    fun purchasesAtOpeningTimestampAreCountedOnceInFollowingInterval() {
        val start = reading("start", "meter-1", "2025-01-01T00:00:00+07:00", 49_850)
        val end = reading("end", "meter-1", "2025-01-02T00:00:00+07:00", 70_000)
        val purchases = listOf(
            purchase("same-time", "2025-01-01T00:00:00+07:00", 26_700),
            purchase("at-closing-time", "2025-01-02T00:00:00+07:00", 10_000)
        )

        val result = engine.calculateIntervalUsage(start, end, purchases)

        assertTrue(result is CalculationResult.Success)
        val interval = (result as CalculationResult.Success).value
        assertEquals(26_700L, interval.purchaseMilliKwh)
        assertEquals(6_550L, interval.usageMilliKwh)
    }

    private fun reading(
        id: String,
        meterId: String,
        isoDate: String,
        milliKwh: Long
    ) = MeterReading(
        id = id,
        meterId = meterId,
        recordedAtEpochMillis = java.time.OffsetDateTime.parse(isoDate).toInstant().toEpochMilli(),
        remainingMilliKwh = milliKwh,
        type = if (id == "start") ReadingType.INITIAL_BALANCE else ReadingType.REGULAR
    )

    private fun purchase(id: String, isoDate: String, milliKwh: Long) = TokenPurchase(
        id = id,
        meterId = "meter-1",
        purchasedAtEpochMillis = java.time.OffsetDateTime.parse(isoDate).toInstant().toEpochMilli(),
        purchaseAmountRupiah = 100_000L,
        receivedMilliKwh = milliKwh
    )
}
