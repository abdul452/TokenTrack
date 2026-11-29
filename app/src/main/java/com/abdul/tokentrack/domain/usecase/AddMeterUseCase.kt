package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.data.local.entity.MeterEntity
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import javax.inject.Inject

class AddMeterUseCase @Inject constructor(
    private val repository: TokenTrackRepository
) {
    suspend operator fun invoke(
        name: String,
        location: String? = null,
        powerCapacityVa: Int? = null,
        now: Long = System.currentTimeMillis()
    ): Result<String> {
        if (name.isBlank()) return Result.failure(IllegalArgumentException("Nama meter wajib diisi."))
        if (powerCapacityVa != null && powerCapacityVa <= 0) {
            return Result.failure(IllegalArgumentException("Daya listrik harus lebih dari 0 VA."))
        }
        val id = java.util.UUID.randomUUID().toString()
        return runCatching {
            repository.insertMeter(
                MeterEntity(id, name.trim(), location?.trim()?.takeIf { it.isNotEmpty() },
                    powerCapacityVa, true, now, now)
            )
            id
        }
    }
}
