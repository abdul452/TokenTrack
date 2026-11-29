package com.abdul.tokentrack.domain.model

data class UsageInterval(
    val meterId: String,
    val startReadingId: String,
    val endReadingId: String,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val usageMilliKwh: Long,
    val purchaseMilliKwh: Long
)
