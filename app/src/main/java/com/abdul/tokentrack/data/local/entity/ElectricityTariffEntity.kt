package com.abdul.tokentrack.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "electricity_tariffs",
    foreignKeys = [
        ForeignKey(
            entity = MeterEntity::class,
            parentColumns = ["id"],
            childColumns = ["meterId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["meterId", "effectiveFromEpochMillis"], unique = true)]
)
data class ElectricityTariffEntity(
    @PrimaryKey val id: String,
    val meterId: String,
    val tariffPerKwhScaled: Long,
    val effectiveFromEpochMillis: Long,
    val createdAtEpochMillis: Long
)
