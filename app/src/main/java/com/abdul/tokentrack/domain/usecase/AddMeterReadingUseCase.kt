package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.domain.model.MeterReading
import com.abdul.tokentrack.domain.model.ReadingType
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import javax.inject.Inject

class AddMeterReadingUseCase @Inject constructor(
    private val repository: TokenTrackRepository
) {
    suspend operator fun invoke(meterId: String, balanceKwh: Double, recordedAt: Long = System.currentTimeMillis()): Result<String> {
        if (repository.getMeter(meterId) == null) return Result.failure(IllegalArgumentException("Meter tidak ditemukan."))
        if (!balanceKwh.isFinite() || balanceKwh < 0.0) return Result.failure(IllegalArgumentException("Saldo kWh tidak valid."))
        val readings = repository.getAllReadings(meterId)
        if (readings.any { it.recordedAtEpochMillis == recordedAt }) {
            return Result.failure(IllegalArgumentException("Sudah ada pembacaan pada waktu tersebut."))
        }
        if (readings.isNotEmpty() && recordedAt <= readings.maxOf { it.recordedAtEpochMillis }) {
            return Result.failure(IllegalArgumentException("Pembacaan baru harus lebih akhir dari pembacaan terakhir."))
        }
        val id = java.util.UUID.randomUUID().toString()
        return runCatching {
            repository.insertReading(MeterReading(id, meterId, recordedAt,
                (balanceKwh * 1000.0).toLong(), ReadingType.REGULAR))
            id
        }
    }
}
