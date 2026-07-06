package com.hrv.collectionvault.core.di

import com.hrv.collectionvault.feature.collection.data.repository.FakeCollectionRepository
import com.hrv.collectionvault.feature.collection.data.repository.RoomCollectionRepository
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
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
    abstract fun bindCollectionRepository(
        roomCollectionRepository: RoomCollectionRepository
    ): CollectionRepository
}