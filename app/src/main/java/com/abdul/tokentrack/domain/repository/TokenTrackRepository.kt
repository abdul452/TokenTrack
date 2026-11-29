package com.abdul.tokentrack.domain.repository

import com.abdul.tokentrack.data.local.entity.MeterEntity
import com.abdul.tokentrack.domain.model.ElectricityTariff
import com.abdul.tokentrack.domain.model.MeterReading
import com.abdul.tokentrack.domain.model.TokenPurchase
import kotlinx.coroutines.flow.Flow

interface TokenTrackRepository {
    fun observeActiveMeters(): Flow<List<MeterEntity>>
    fun observeReadings(meterId: String): Flow<List<MeterReading>>
    fun observePurchases(meterId: String): Flow<List<TokenPurchase>>
    fun observeTariffs(meterId: String): Flow<List<ElectricityTariff>>
    suspend fun getMeter(meterId: String): MeterEntity?
    suspend fun getAllReadings(meterId: String): List<MeterReading>
    suspend fun getPurchasesBetween(meterId: String, after: Long, until: Long): List<TokenPurchase>
    suspend fun getReadingById(id: String): MeterReading? = null
    suspend fun getPurchaseById(id: String): TokenPurchase? = null
    suspend fun updateReading(reading: MeterReading) {
        throw UnsupportedOperationException("Update reading is not implemented by this repository.")
    }
    suspend fun updatePurchase(purchase: TokenPurchase) {
        throw UnsupportedOperationException("Update purchase is not implemented by this repository.")
    }
    suspend fun softDeleteReading(id: String, deletedAt: Long) {
        throw UnsupportedOperationException("Soft delete reading is not implemented by this repository.")
    }
    suspend fun softDeletePurchase(id: String, deletedAt: Long) {
        throw UnsupportedOperationException("Soft delete purchase is not implemented by this repository.")
    }
    suspend fun insertMeter(meter: MeterEntity)
    suspend fun insertReading(reading: MeterReading)
    suspend fun insertPurchase(purchase: TokenPurchase)
    suspend fun insertTariff(tariff: ElectricityTariff)
}
