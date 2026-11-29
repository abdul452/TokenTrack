package com.abdul.tokentrack.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "meter_readings",
    foreignKeys = [ForeignKey(
        entity = MeterEntity::class,
        parentColumns = ["id"],
        childColumns = ["meterId"],
        onDelete = ForeignKey.RESTRICT
    )],
    indices = [Index(value = ["meterId", "recordedAtEpochMillis"])]
)
data class MeterReadingEntity(
    @PrimaryKey val id: String,
    val meterId: String,
    val recordedAtEpochMillis: Long,
    val remainingMilliKwh: Long,
    val readingType: String,
    val source: String,
    val ocrRawText: String?,
    val ocrConfidence: Float?,
    val photoReference: String?,
    val notes: String?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val deletedAtEpochMillis: Long? = null
)
