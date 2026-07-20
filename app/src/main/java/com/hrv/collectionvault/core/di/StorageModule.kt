package com.hrv.collectionvault.core.di

import com.hrv.collectionvault.feature.collection.data.storage.LocalCollectionImageStorage
import com.hrv.collectionvault.feature.collection.domain.storage.CollectionImageStorage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageModule {

    @Binds
    @Singleton
    abstract fun bindCollectionImageStorage(
        localCollectionImageStorage: LocalCollectionImageStorage
    ): CollectionImageStorage
}