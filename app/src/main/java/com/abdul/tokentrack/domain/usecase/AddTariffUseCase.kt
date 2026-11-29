package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.domain.model.ElectricityTariff
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import javax.inject.Inject

class AddTariffUseCase @Inject constructor(
    private val repository: TokenTrackRepository
) {
    suspend operator fun invoke(
        meterId: String,
        tariffRupiah: String,
        effectiveFromEpochMillis: Long
    ): Result<String> {
        val amount = tariffRupiah.replace(",", ".").toBigDecimalOrNull()
            ?: return Result.failure(IllegalArgumentException("Tarif harus berupa angka yang valid."))
        if (amount <= java.math.BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Tarif harus lebih besar dari nol."))
        }
        if (repository.getMeter(meterId) == null) {
            return Result.failure(IllegalArgumentException("Meter tidak ditemukan."))
        }
        val scaled = runCatching {
            amount.multiply(java.math.BigDecimal(100))
                .setScale(0, java.math.RoundingMode.HALF_UP).longValueExact()
        }.getOrElse {
            return Result.failure(IllegalArgumentException("Nilai tarif terlalu besar."))
        }
        val id = java.util.UUID.randomUUID().toString()
        return runCatching {
            repository.insertTariff(ElectricityTariff(id, meterId, scaled, effectiveFromEpochMillis))
            id
        }
    }
}
