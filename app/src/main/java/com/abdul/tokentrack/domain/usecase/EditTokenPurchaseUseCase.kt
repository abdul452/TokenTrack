package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.domain.model.TokenPurchase
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import javax.inject.Inject

class EditTokenPurchaseUseCase @Inject constructor(
    private val repository: TokenTrackRepository
) {
    suspend operator fun invoke(
        id: String,
        amountRupiah: Long,
        receivedKwh: Double,
        purchasedAt: Long,
        notes: String?
    ): Result<Unit> {
        if (amountRupiah <= 0L) return Result.failure(IllegalArgumentException("Nominal harus lebih dari 0."))
        if (!receivedKwh.isFinite() || receivedKwh <= 0.0) return Result.failure(IllegalArgumentException("kWh harus lebih dari 0."))
        val old = repository.getPurchaseById(id)
            ?: return Result.failure(IllegalArgumentException("Pembelian tidak ditemukan."))
        val readings = repository.getAllReadings(old.meterId)
        val previous = readings.filter { it.recordedAtEpochMillis < purchasedAt }.maxByOrNull { it.recordedAtEpochMillis }
        val next = readings.filter { it.recordedAtEpochMillis >= purchasedAt }.minByOrNull { it.recordedAtEpochMillis }
        if (previous == null && readings.isNotEmpty()) {
            return Result.failure(IllegalArgumentException("Tanggal pembelian tidak boleh sebelum pembacaan meter pertama."))
        }
        if (next == null && readings.isNotEmpty()) {
            return Result.failure(IllegalArgumentException("Tanggal pembelian harus berada sebelum atau pada pembacaan meter berikutnya."))
        }
        return runCatching {
            repository.updatePurchase(old.copy(
                purchasedAtEpochMillis = purchasedAt,
                purchaseAmountRupiah = amountRupiah,
                receivedMilliKwh = (receivedKwh * 1000.0).toLong(),
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            ))
        }
    }
}
