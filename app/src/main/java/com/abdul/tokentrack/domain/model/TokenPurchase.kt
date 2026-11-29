package com.abdul.tokentrack.domain.model

data class TokenPurchase(
    val id: String,
    val meterId: String,
    val purchasedAtEpochMillis: Long,
    val purchaseAmountRupiah: Long,
    val receivedMilliKwh: Long,
    val notes: String? = null,
    val createdAtEpochMillis: Long = purchasedAtEpochMillis
)
