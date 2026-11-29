package com.abdul.tokentrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.abdul.tokentrack.data.local.entity.ElectricityTariffEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ElectricityTariffDao {
    @Query("SELECT * FROM electricity_tariffs WHERE meterId = :meterId ORDER BY effectiveFromEpochMillis DESC")
    fun observeByMeter(meterId: String): Flow<List<ElectricityTariffEntity>>

    @Query("SELECT * FROM electricity_tariffs WHERE meterId = :meterId AND effectiveFromEpochMillis <= :at ORDER BY effectiveFromEpochMillis DESC LIMIT 1")
    suspend fun getAt(meterId: String, at: Long): ElectricityTariffEntity?

    @Query("SELECT * FROM electricity_tariffs ORDER BY effectiveFromEpochMillis ASC")
    suspend fun getAllForBackup(): List<ElectricityTariffEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(tariffs: List<ElectricityTariffEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(tariff: ElectricityTariffEntity)
}
