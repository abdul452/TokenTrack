package com.abdul.tokentrack.di

import com.abdul.tokentrack.domain.calculation.TokenCalculationEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CalculationModule {
    @Provides
    @Singleton
    fun provideTokenCalculationEngine() = TokenCalculationEngine()
}
