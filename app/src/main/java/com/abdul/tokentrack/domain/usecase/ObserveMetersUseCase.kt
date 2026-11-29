package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import javax.inject.Inject

class ObserveMetersUseCase @Inject constructor(private val repository: TokenTrackRepository) {
    operator fun invoke() = repository.observeActiveMeters()
}
