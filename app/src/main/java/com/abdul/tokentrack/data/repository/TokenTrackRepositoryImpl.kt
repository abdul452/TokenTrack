package com.abdul.tokentrack.data.repository

import com.abdul.tokentrack.data.local.dao.ElectricityTariffDao
import com.abdul.tokentrack.data.local.dao.MeterDao
import com.abdul.tokentrack.data.local.dao.MeterReadingDao
import com.abdul.tokentrack.data.local.dao.TokenPurchaseDao
import com.abdul.tokentrack.data.local.entity.*
import com.abdul.tokentrack.domain.model.*
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TokenTrackRepositoryImpl @Inject constructor(
    private val meterDao: MeterDao,
    private val readingDao: MeterReadingDao,
    private val purchaseDao: TokenPurchaseDao,
    private val tariffDao: ElectricityTariffDao
) : TokenTrackRepository {

    override fun observeActiveMeters() = meterDao.observeActiveMeters()

    override fun observeReadings(meterId: String): Flow<List<MeterReading>> =
        readingDao.observeByMeter(meterId).map { rows -> rows.map { it.toDomain() } }

    override fun observePurchases(meterId: String): Flow<List<TokenPurchase>> =
        purchaseDao.observeByMeter(meterId).map { rows -> rows.map { it.toDomain() } }

    override fun observeTariffs(meterId: String): Flow<List<ElectricityTariff>> =
        tariffDao.observeByMeter(meterId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getMeter(meterId: String) = meterDao.getById(meterId)

    override suspend fun getReadingById(id: String) =
        readingDao.getById(id)?.toDomain()

    override suspend fun getPurchaseById(id: String) =
        purchaseDao.getById(id)?.toDomain()

    override suspend fun updateReading(reading: MeterReading) {
        val old = readingDao.getById(reading.id) ?: error("Pembacaan tidak ditemukan.")
        readingDao.update(old.copy(
            recordedAtEpochMillis = reading.recordedAtEpochMillis,
            remainingMilliKwh = reading.remainingMilliKwh,
            readingType = reading.type.name,
            updatedAtEpochMillis = System.currentTimeMillis()
        ))
    }

    override suspend fun updatePurchase(purchase: TokenPurchase) {
        val old = purchaseDao.getById(purchase.id) ?: error("Pembelian tidak ditemukan.")
        purchaseDao.update(old.copy(
            purchasedAtEpochMillis = purchase.purchasedAtEpochMillis,
            purchaseAmountRupiah = purchase.purchaseAmountRupiah,
            receivedMilliKwh = purchase.receivedMilliKwh,
            notes = purchase.notes,
            updatedAtEpochMillis = System.currentTimeMillis()
        ))
    }

    override suspend fun softDeleteReading(id: String, deletedAt: Long) =
        readingDao.softDelete(id, deletedAt)

    override suspend fun softDeletePurchase(id: String, deletedAt: Long) =
        purchaseDao.softDelete(id, deletedAt)

    override suspend fun getAllReadings(meterId: String) =
        readingDao.getAllByMeter(meterId).map { it.toDomain() }

    override suspend fun getPurchasesBetween(meterId: String, after: Long, until: Long) =
        purchaseDao.getBetween(meterId, after, until).map { it.toDomain() }

    override suspend fun insertMeter(meter: MeterEntity) = meterDao.insert(meter)

    override suspend fun insertReading(reading: MeterReading) {
        readingDao.insert(
            MeterReadingEntity(
                id = reading.id,
                meterId = reading.meterId,
                recordedAtEpochMillis = reading.recordedAtEpochMillis,
                remainingMilliKwh = reading.remainingMilliKwh,
                readingType = reading.type.name,
                source = "MANUAL",
                ocrRawText = null,
                ocrConfidence = null,
                photoReference = null,
                notes = null,
                createdAtEpochMillis = reading.recordedAtEpochMillis,
                updatedAtEpochMillis = reading.recordedAtEpochMillis
            )
        )
    }

    override suspend fun insertPurchase(purchase: TokenPurchase) {
        purchaseDao.insert(
            TokenPurchaseEntity(
                id = purchase.id,
                meterId = purchase.meterId,
                purchasedAtEpochMillis = purchase.purchasedAtEpochMillis,
                purchaseAmountRupiah = purchase.purchaseAmountRupiah,
                receivedMilliKwh = purchase.receivedMilliKwh,
                promoDescription = null,
                notes = purchase.notes,
                createdAtEpochMillis = purchase.createdAtEpochMillis,
                updatedAtEpochMillis = purchase.createdAtEpochMillis
            )
        )
    }

    override suspend fun insertTariff(tariff: ElectricityTariff) {
        tariffDao.insert(
            ElectricityTariffEntity(
                id = tariff.id,
                meterId = tariff.meterId,
                tariffPerKwhScaled = tariff.tariffPerKwhScaled,
                effectiveFromEpochMillis = tariff.effectiveFromEpochMillis,
                createdAtEpochMillis = tariff.effectiveFromEpochMillis
            )
        )
    }

    private fun MeterReadingEntity.toDomain() = MeterReading(
        id = id,
        meterId = meterId,
        recordedAtEpochMillis = recordedAtEpochMillis,
        remainingMilliKwh = remainingMilliKwh,
        type = runCatching { ReadingType.valueOf(readingType) }.getOrDefault(ReadingType.REGULAR)
    )

    private fun TokenPurchaseEntity.toDomain() = TokenPurchase(
        id = id,
        meterId = meterId,
        purchasedAtEpochMillis = purchasedAtEpochMillis,
        purchaseAmountRupiah = purchaseAmountRupiah,
        receivedMilliKwh = receivedMilliKwh,
        notes = notes,
        createdAtEpochMillis = createdAtEpochMillis
    )

    private fun ElectricityTariffEntity.toDomain() = ElectricityTariff(
        id = id,
        meterId = meterId,
        tariffPerKwhScaled = tariffPerKwhScaled,
        effectiveFromEpochMillis = effectiveFromEpochMillis
    )
}
