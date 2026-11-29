package com.abdul.tokentrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.abdul.tokentrack.data.local.dao.ElectricityTariffDao
import com.abdul.tokentrack.data.local.dao.MeterDao
import com.abdul.tokentrack.data.local.dao.MeterReadingDao
import com.abdul.tokentrack.data.local.dao.TokenPurchaseDao
import com.abdul.tokentrack.data.local.entity.ElectricityTariffEntity
import com.abdul.tokentrack.data.local.entity.MeterEntity
import com.abdul.tokentrack.data.local.entity.MeterReadingEntity
import com.abdul.tokentrack.data.local.entity.TokenPurchaseEntity

@Database(
    entities = [
        MeterEntity::class,
        MeterReadingEntity::class,
        TokenPurchaseEntity::class,
        ElectricityTariffEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class TokenTrackDatabase : RoomDatabase() {
    abstract fun meterDao(): MeterDao
    abstract fun meterReadingDao(): MeterReadingDao
    abstract fun tokenPurchaseDao(): TokenPurchaseDao
    abstract fun electricityTariffDao(): ElectricityTariffDao

    companion object {
        const val DATABASE_NAME = "tokentrack.db"
    }
}
