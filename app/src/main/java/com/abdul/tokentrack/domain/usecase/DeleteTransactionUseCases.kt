package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import javax.inject.Inject

class DeleteTokenPurchaseUseCase @Inject constructor(
    private val repository: TokenTrackRepository
) {
    suspend operator fun invoke(id: String): Result<Unit> {
        if (repository.getPurchaseById(id) == null) {
            return Result.failure(IllegalArgumentException("Pembelian tidak ditemukan."))
        }
        return runCatching { repository.softDeletePurchase(id, System.currentTimeMillis()) }
    }
}

class DeleteMeterReadingUseCase @Inject constructor(
    private val repository: TokenTrackRepository,
    private val engine: com.abdul.tokentrack.domain.calculation.TokenCalculationEngine
) {
    suspend operator fun invoke(id: String): Result<Unit> {
        val reading = repository.getReadingById(id)
            ?: return Result.failure(IllegalArgumentException("Pembacaan tidak ditemukan."))
        val readings = repository.getAllReadings(reading.meterId)
        if (readings.size <= 1 || reading.type.name == "INITIAL_BALANCE") {
            return Result.failure(IllegalArgumentException("Saldo awal atau satu-satunya pembacaan tidak dapat dihapus."))
        }
        val candidate = readings.filterNot { it.id == id }
        val purchases = repository.getPurchasesBetween(reading.meterId, Long.MIN_VALUE, Long.MAX_VALUE)
        val invalid = engine.calculateIntervals(candidate, purchases)
            .filterIsInstance<com.abdul.tokentrack.domain.model.CalculationResult.Invalid>()
        if (invalid.isNotEmpty()) {
            return Result.failure(IllegalArgumentException("Penghapusan menghasilkan interval pemakaian tidak valid."))
        }
        return runCatching { repository.softDeleteReading(id, System.currentTimeMillis()) }
    }
}
