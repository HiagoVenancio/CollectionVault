package com.hrv.collectionvault.feature.collection.testing

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class TestCollectionRepository : CollectionRepository {

    private val items = MutableStateFlow<List<CollectibleItem>>(
        emptyList()
    )

    fun setItems(newItems: List<CollectibleItem>) {
        items.value = newItems
    }

    fun currentItems(): List<CollectibleItem> {
        return items.value
    }

    override fun getItems(): Flow<List<CollectibleItem>> {
        return items
    }

    override fun observeItemById(id: Long): Flow<CollectibleItem?> {
        return items.map { currentItems ->
            currentItems.firstOrNull { item ->
                item.id == id
            }
        }
    }

    override suspend fun getItemById(id: Long): CollectibleItem? {
        return items.value.firstOrNull { item ->
            item.id == id
        }
    }

    override suspend fun addItem(
        name: String,
        category: String,
        description: String,
        imageUri: String?
    ): CollectibleItem {
        val nextId = items.value.maxOfOrNull { item ->
            item.id
        }?.plus(1L) ?: 1L

        val newItem = CollectibleItem(
            id = nextId,
            name = name,
            category = category,
            description = description,
            imageUri = imageUri
        )

        items.value = items.value + newItem

        return newItem
    }

    override suspend fun deleteItemById(id: Long) {
        items.value = items.value.filterNot { item ->
            item.id == id
        }
    }

    override suspend fun updateItem(
        item: CollectibleItem
    ): CollectibleItem? {
        val itemExists = items.value.any { currentItem ->
            currentItem.id == item.id
        }

        if (!itemExists) {
            return null
        }

        items.value = items.value.map { currentItem ->
            if (currentItem.id == item.id) {
                item
            } else {
                currentItem
            }
        }

        return item
    }
}