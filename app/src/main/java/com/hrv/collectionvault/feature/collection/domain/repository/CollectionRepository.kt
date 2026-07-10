package com.hrv.collectionvault.feature.collection.domain.repository

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import kotlinx.coroutines.flow.Flow

interface CollectionRepository {

    fun getItems(): Flow<List<CollectibleItem>>

    suspend fun getItemById(id: Long): CollectibleItem?

    suspend fun addItem(
        name: String,
        category: String,
        description: String,
        imageUri: String? = null
    ): CollectibleItem

    suspend fun deleteItemById(id: Long)

    suspend fun updateItem(
        item: CollectibleItem
    ): CollectibleItem?

    fun observeItemById(id: Long): Flow<CollectibleItem?>
}