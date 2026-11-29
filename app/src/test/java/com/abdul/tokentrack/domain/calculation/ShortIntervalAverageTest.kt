package com.abdul.tokentrack.domain.calculation

import com.abdul.tokentrack.domain.model.UsageInterval
import org.junit.Assert.assertNull
import org.junit.Test

class ShortIntervalAverageTest {
    @Test
    fun shortReadingIntervalDoesNotProduceDailyAverage() {
        val interval = UsageInterval(
            meterId = "meter-1",
            startReadingId = "reading-1",
            endReadingId = "reading-2",
            startEpochMillis = 1_000_000L,
            endEpochMillis = 1_060_000L, // one minute
            usageMilliKwh = 3_500L,
            purchaseMilliKwh = 68_500L
        )

        assertNull(TokenCalculationEngine().calculateAverageDailyUsageMilliKwh(listOf(interval)))
    }
}
