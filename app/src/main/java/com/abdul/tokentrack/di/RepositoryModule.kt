package com.abdul.tokentrack.di

import com.abdul.tokentrack.data.repository.TokenTrackRepositoryImpl
import com.abdul.tokentrack.domain.repository.TokenTrackRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTokenTrackRepository(
        implementation: TokenTrackRepositoryImpl
    ): TokenTrackRepository
}
