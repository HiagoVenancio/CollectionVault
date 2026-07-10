package com.hrv.collectionvault.feature.collection.data.repository

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

private const val SHOULD_SIMULATE_ERROR = false

class FakeCollectionRepository @Inject constructor() : CollectionRepository {

    private val items = MutableStateFlow(
        listOf(
            CollectibleItem(
                id = 1,
                name = "PlayStation 5",
                category = "Console",
                description = "Console principal da coleção."
            ),
            CollectibleItem(
                id = 2,
                name = "Nintendo Switch",
                category = "Console",
                description = "Console híbrido da Nintendo."
            ),
            CollectibleItem(
                id = 3,
                name = "Steam Deck",
                category = "Portátil",
                description = "PC portátil focado em jogos."
            )
        )
    )

    override fun getItems(): Flow<List<CollectibleItem>> {
        return items.onStart {
            delay(800)

            if (SHOULD_SIMULATE_ERROR) {
                error("Erro simulado ao carregar coleções")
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
        delay(400)

        val currentItems = items.value

        val nextId = currentItems.maxOfOrNull { item ->
            item.id
        }?.plus(1) ?: 1L

        val newItem = CollectibleItem(
            id = nextId,
            name = name,
            category = category,
            description = description
        )

        items.value = currentItems + newItem

        return newItem
    }

    override suspend fun deleteItemById(id: Long) {
        items.value = items.value.filterNot {
            it.id == id
        }
    }

    override suspend fun updateItem(
        item: CollectibleItem
    ): CollectibleItem? {
        val currentItems = items.value

        val itemExists = currentItems.any { currentItem ->
            currentItem.id == item.id
        }

        if (!itemExists) {
            return null
        }

        items.value = currentItems.map { currentItem ->
            if (currentItem.id == item.id) {
                item
            } else {
                currentItem
            }
        }

        return item
    }

    override fun observeItemById(id: Long): Flow<CollectibleItem?> {
        return items.map { currentItems ->
            currentItems.firstOrNull { item ->
                item.id == id
            }
        }
    }
}