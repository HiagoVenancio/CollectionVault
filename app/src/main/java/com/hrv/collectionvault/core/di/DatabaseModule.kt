package com.hrv.collectionvault.core.di

import android.content.Context
import androidx.room.Room
import com.hrv.collectionvault.core.database.CollectionVaultDatabase
import com.hrv.collectionvault.core.database.MIGRATION_1_2
import com.hrv.collectionvault.feature.collection.data.local.dao.CollectibleItemDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // NOVO:
    // Cria uma única instância do banco para o app inteiro.
    @Provides
    @Singleton
    fun provideCollectionVaultDatabase(
        @ApplicationContext context: Context
    ): CollectionVaultDatabase {
        return Room.databaseBuilder(
            context,
            CollectionVaultDatabase::class.java,
            "collection_vault.db"
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    // NOVO:
    // Expõe o DAO para ser injetado em repositories.
    @Provides
    fun provideCollectibleItemDao(
        database: CollectionVaultDatabase
    ): CollectibleItemDao {
        return database.collectibleItemDao()
    }
}