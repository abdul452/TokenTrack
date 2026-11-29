package com.abdul.tokentrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.abdul.tokentrack.data.local.entity.MeterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MeterDao {
    @Query("SELECT * FROM meters WHERE isActive = 1 ORDER BY name")
    fun observeActiveMeters(): Flow<List<MeterEntity>>

    @Query("SELECT * FROM meters WHERE id = :meterId LIMIT 1")
    suspend fun getById(meterId: String): MeterEntity?

    @Query("SELECT * FROM meters ORDER BY name")
    suspend fun getAllForBackup(): List<MeterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(meters: List<MeterEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(meter: MeterEntity)

    @Query("UPDATE meters SET isActive = 0, updatedAtEpochMillis = :updatedAt WHERE id = :meterId")
    suspend fun deactivate(meterId: String, updatedAt: Long)
}
