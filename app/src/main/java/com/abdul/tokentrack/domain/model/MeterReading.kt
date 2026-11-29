package com.abdul.tokentrack.domain.model

data class MeterReading(
    val id: String,
    val meterId: String,
    val recordedAtEpochMillis: Long,
    val remainingMilliKwh: Long,
    val type: ReadingType = ReadingType.REGULAR
)

enum class ReadingType {
    INITIAL_BALANCE,
    REGULAR
}
