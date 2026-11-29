package com.abdul.tokentrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.abdul.tokentrack.data.local.entity.TokenPurchaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TokenPurchaseDao {
    @Query("SELECT * FROM token_purchases WHERE meterId = :meterId AND deletedAtEpochMillis IS NULL ORDER BY purchasedAtEpochMillis DESC")
    fun observeByMeter(meterId: String): Flow<List<TokenPurchaseEntity>>

    @Query("SELECT * FROM token_purchases WHERE meterId = :meterId AND deletedAtEpochMillis IS NULL AND purchasedAtEpochMillis >= :after AND purchasedAtEpochMillis <= :until ORDER BY purchasedAtEpochMillis ASC")
    suspend fun getBetween(meterId: String, after: Long, until: Long): List<TokenPurchaseEntity>

    @Query("SELECT * FROM token_purchases WHERE id = :id AND deletedAtEpochMillis IS NULL LIMIT 1")
    suspend fun getById(id: String): TokenPurchaseEntity?

    @Query("SELECT * FROM token_purchases ORDER BY purchasedAtEpochMillis ASC")
    suspend fun getAllForBackup(): List<TokenPurchaseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForRestore(purchases: List<TokenPurchaseEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(purchase: TokenPurchaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(purchase: TokenPurchaseEntity)

    @Query("UPDATE token_purchases SET deletedAtEpochMillis = :deletedAt, updatedAtEpochMillis = :deletedAt WHERE id = :id AND deletedAtEpochMillis IS NULL")
    suspend fun softDelete(id: String, deletedAt: Long)
}
