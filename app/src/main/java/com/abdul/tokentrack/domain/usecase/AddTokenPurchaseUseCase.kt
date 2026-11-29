package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.domain.model.TokenPurchase
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import javax.inject.Inject

class AddTokenPurchaseUseCase @Inject constructor(
    private val repository: TokenTrackRepository
) {
    suspend operator fun invoke(
        meterId: String,
        amountRupiah: Long,
        receivedKwh: Double,
        purchasedAt: Long = System.currentTimeMillis(),
        notes: String? = null
    ): Result<String> {
        if (repository.getMeter(meterId) == null) return Result.failure(IllegalArgumentException("Meter tidak ditemukan."))
        if (amountRupiah <= 0L) return Result.failure(IllegalArgumentException("Nominal pembelian harus lebih dari 0."))
        if (!receivedKwh.isFinite() || receivedKwh <= 0.0) return Result.failure(IllegalArgumentException("kWh yang diterima harus lebih dari 0."))
        val id = java.util.UUID.randomUUID().toString()
        return runCatching {
            repository.insertPurchase(
                TokenPurchase(
                    id = id,
                    meterId = meterId,
                    purchasedAtEpochMillis = purchasedAt,
                    purchaseAmountRupiah = amountRupiah,
                    receivedMilliKwh = (receivedKwh * 1000.0).toLong(),
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                    createdAtEpochMillis = System.currentTimeMillis()
                )
            )
            id
        }
    }
}
