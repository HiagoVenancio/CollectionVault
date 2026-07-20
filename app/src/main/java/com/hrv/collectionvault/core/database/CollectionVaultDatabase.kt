package com.hrv.collectionvault.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hrv.collectionvault.feature.collection.data.local.dao.CollectibleItemDao
import com.hrv.collectionvault.feature.collection.data.local.entity.CollectibleItemEntity

// exportSchema = false por enquanto para evitar exigir configuração de exportação de schema.
// Em projeto profissional publicado, podemos ativar exportSchema depois.
@Database(
    entities = [
        CollectibleItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CollectionVaultDatabase : RoomDatabase() {

    // NOVO:
    // Expõe o DAO de itens colecionáveis.
    abstract fun collectibleItemDao(): CollectibleItemDao
}