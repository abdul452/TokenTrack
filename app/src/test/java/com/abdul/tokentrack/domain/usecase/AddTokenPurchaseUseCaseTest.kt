package com.abdul.tokentrack.domain.usecase

import com.abdul.tokentrack.data.local.entity.MeterEntity
import com.abdul.tokentrack.domain.model.*
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AddTokenPurchaseUseCaseTest {
    private class FakeRepository : TokenTrackRepository {
        val meters = mutableMapOf<String, MeterEntity>()
        val purchases = mutableListOf<TokenPurchase>()
        override fun observeActiveMeters(): Flow<List<MeterEntity>> = emptyFlow()
        override fun observeReadings(meterId: String): Flow<List<MeterReading>> = emptyFlow()
        override fun observePurchases(meterId: String): Flow<List<TokenPurchase>> = emptyFlow()
        override fun observeTariffs(meterId: String): Flow<List<ElectricityTariff>> = emptyFlow()
        override suspend fun getMeter(meterId: String) = meters[meterId]
        override suspend fun getAllReadings(meterId: String) = emptyList<MeterReading>()
        override suspend fun getPurchasesBetween(meterId: String, after: Long, until: Long) =
            purchases.filter { it.purchasedAtEpochMillis > after && it.purchasedAtEpochMillis <= until }
        override suspend fun insertMeter(meter: MeterEntity) { meters[meter.id] = meter }
        override suspend fun insertReading(reading: MeterReading) = Unit
        override suspend fun insertPurchase(purchase: TokenPurchase) { purchases += purchase }
        override suspend fun insertTariff(tariff: ElectricityTariff) = Unit
    }

    @Test fun recordsNominalAndReceivedEnergyIndependently() = runBlocking {
        val repo = FakeRepository()
        repo.meters["m1"] = MeterEntity("m1", "Rumah", null, 1300, true, 1, 1)
        val result = AddTokenPurchaseUseCase(repo)("m1", 100_000, 137.5, 10)
        assertTrue(result.isSuccess)
        assertEquals(100_000L, repo.purchases.single().purchaseAmountRupiah)
        assertEquals(137_500L, repo.purchases.single().receivedMilliKwh)
    }

    @Test fun rejectsZeroReceivedKwh() = runBlocking {
        val repo = FakeRepository()
        repo.meters["m1"] = MeterEntity("m1", "Rumah", null, 1300, true, 1, 1)
        assertTrue(AddTokenPurchaseUseCase(repo)("m1", 100_000, 0.0).isFailure)
        assertTrue(repo.purchases.isEmpty())
    }
}
