package com.abdul.tokentrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.abdul.tokentrack.data.local.entity.MeterReadingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MeterReadingDao {
    @Query("SELECT * FROM meter_readings WHERE meterId = :meterId AND deletedAtEpochMillis IS NULL ORDER BY recordedAtEpochMillis DESC")
    fun observeByMeter(meterId: String): Flow<List<MeterReadingEntity>>

    @Query("SELECT * FROM meter_readings WHERE meterId = :meterId AND deletedAtEpochMillis IS NULL ORDER BY recordedAtEpochMillis ASC")
    suspend fun getAllByMeter(meterId: String): List<MeterReadingEntity>

    @Query("SELECT * FROM meter_readings WHERE id = :id AND deletedAtEpochMillis IS NULL LIMIT 1")
    suspend fun getById(id: String): MeterReadingEntity?

    @Query("SELECT * FROM meter_readings ORDER BY recordedAtEpochMillis ASC")
    suspend fun getAllForBackup(): List<MeterReadingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(readings: List<MeterReadingEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(reading: MeterReadingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(reading: MeterReadingEntity)

    @Query("UPDATE meter_readings SET deletedAtEpochMillis = :deletedAt, updatedAtEpochMillis = :deletedAt WHERE id = :id AND deletedAtEpochMillis IS NULL")
    suspend fun softDelete(id: String, deletedAt: Long)
}
