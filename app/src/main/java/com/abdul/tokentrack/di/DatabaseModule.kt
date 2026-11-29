package com.abdul.tokentrack.di

import android.content.Context
import androidx.room.Room
import com.abdul.tokentrack.data.local.MIGRATION_1_2
import com.abdul.tokentrack.data.local.dao.ElectricityTariffDao
import com.abdul.tokentrack.data.local.dao.MeterDao
import com.abdul.tokentrack.data.local.dao.MeterReadingDao
import com.abdul.tokentrack.data.local.dao.TokenPurchaseDao
import com.abdul.tokentrack.data.local.MIGRATION_2_3
import com.abdul.tokentrack.data.local.TokenTrackDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TokenTrackDatabase =
        Room.databaseBuilder(context, TokenTrackDatabase::class.java, TokenTrackDatabase.DATABASE_NAME)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    @Provides fun provideMeterDao(database: TokenTrackDatabase): MeterDao = database.meterDao()
    @Provides fun provideMeterReadingDao(database: TokenTrackDatabase): MeterReadingDao = database.meterReadingDao()
    @Provides fun provideTokenPurchaseDao(database: TokenTrackDatabase): TokenPurchaseDao = database.tokenPurchaseDao()
    @Provides fun provideElectricityTariffDao(database: TokenTrackDatabase): ElectricityTariffDao = database.electricityTariffDao()
}
