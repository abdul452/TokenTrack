package com.abdul.tokentrack.domain.model

data class ElectricityTariff(
    val id: String,
    val meterId: String,
    /**
     * Rupiah per kWh multiplied by 100.
     * Example: Rp1,444.70/kWh is stored as 144470.
     */
    val tariffPerKwhScaled: Long,
    val effectiveFromEpochMillis: Long
)
