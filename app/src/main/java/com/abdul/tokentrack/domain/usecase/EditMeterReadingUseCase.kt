package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.domain.calculation.TokenCalculationEngine
import com.abdul.tokentrack.domain.model.CalculationResult
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import javax.inject.Inject

class EditMeterReadingUseCase @Inject constructor(
    private val repository: TokenTrackRepository,
    private val engine: TokenCalculationEngine
) {
    suspend operator fun invoke(id: String, balanceKwh: Double, recordedAt: Long): Result<Unit> {
        if (!balanceKwh.isFinite() || balanceKwh < 0.0) {
            return Result.failure(IllegalArgumentException("Saldo kWh tidak valid."))
        }
        val old = repository.getReadingById(id)
            ?: return Result.failure(IllegalArgumentException("Pembacaan tidak ditemukan."))
        val readings = repository.getAllReadings(old.meterId)
        if (readings.any { it.id != id && it.recordedAtEpochMillis == recordedAt }) {
            return Result.failure(IllegalArgumentException("Sudah ada pembacaan pada tanggal tersebut."))
        }
        val updated = old.copy(
            recordedAtEpochMillis = recordedAt,
            remainingMilliKwh = (balanceKwh * 1000.0).toLong()
        )
        val candidate = readings.filterNot { it.id == id } + updated
        val purchases = repository.getPurchasesBetween(old.meterId, Long.MIN_VALUE, Long.MAX_VALUE)
        val invalid = engine.calculateIntervals(candidate, purchases)
            .filterIsInstance<CalculationResult.Invalid>()
        if (invalid.isNotEmpty()) {
            return Result.failure(IllegalArgumentException(
                "Perubahan menghasilkan interval pemakaian tidak valid. Periksa saldo dan tanggal pembacaan yang berdekatan."
            ))
        }
        return runCatching { repository.updateReading(updated) }
    }
}
