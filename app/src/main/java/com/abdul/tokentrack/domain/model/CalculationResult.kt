package com.abdul.tokentrack.domain.model

sealed interface CalculationResult<out T> {
    data class Success<T>(val value: T) : CalculationResult<T>
    data class Invalid(val reason: String) : CalculationResult<Nothing>
}
