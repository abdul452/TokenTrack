package com.abdul.tokentrack.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "token_purchases",
    foreignKeys = [ForeignKey(
        entity = MeterEntity::class,
        parentColumns = ["id"],
        childColumns = ["meterId"],
        onDelete = ForeignKey.RESTRICT
    )],
    indices = [Index(value = ["meterId", "purchasedAtEpochMillis"])]
)
data class TokenPurchaseEntity(
    @PrimaryKey val id: String,
    val meterId: String,
    val purchasedAtEpochMillis: Long,
    val purchaseAmountRupiah: Long,
    val receivedMilliKwh: Long,
    val promoDescription: String?,
    val notes: String?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val deletedAtEpochMillis: Long? = null
)
