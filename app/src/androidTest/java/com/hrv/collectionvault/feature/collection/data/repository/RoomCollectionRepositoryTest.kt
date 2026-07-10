package com.hrv.collectionvault.feature.collection.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hrv.collectionvault.core.database.CollectionVaultDatabase
import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomCollectionRepositoryTest {

    private lateinit var database: CollectionVaultDatabase

    private lateinit var repository: RoomCollectionRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            CollectionVaultDatabase::class.java
        ).build()

        repository = RoomCollectionRepository(
            collectibleItemDao = database.collectibleItemDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addItem_shouldPersistItemAndReturnDomainItemWithGeneratedId() = runBlocking {
        val item = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony"
        )

        assertEquals(
            1L,
            item.id
        )

        assertEquals(
            "PlayStation 5",
            item.name
        )

        assertEquals(
            "Console",
            item.category
        )

        assertEquals(
            "Console da Sony",
            item.description
        )

        val savedItem = repository.getItemById(
            id = item.id
        )

        assertEquals(
            item,
            savedItem
        )
    }

    @Test
    fun getItems_shouldReturnItemsOrderedByNewestFirst() = runBlocking {
        val firstItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony"
        )

        val secondItem = repository.addItem(
            name = "Nintendo Switch",
            category = "Console",
            description = "Console portátil"
        )

        val items = repository.getItems().first()

        assertEquals(
            listOf(
                secondItem.id,
                firstItem.id
            ),
            items.map { item ->
                item.id
            }
        )
    }

    @Test
    fun getItemById_shouldReturnItemWhenItemExists() = runBlocking {
        val item = repository.addItem(
            name = "Steam Deck",
            category = "Console",
            description = "PC portátil da Valve"
        )

        val result = repository.getItemById(
            id = item.id
        )

        assertEquals(
            item,
            result
        )
    }

    @Test
    fun getItemById_shouldReturnNullWhenItemDoesNotExist() = runBlocking {
        val result = repository.getItemById(
            id = 999L
        )

        assertNull(result)
    }

    @Test
    fun observeItemById_shouldReturnItemWhenItemExists() = runBlocking {
        val item = repository.addItem(
            name = "Funko Darth Vader",
            category = "Funko",
            description = "Colecionável de Star Wars"
        )

        val observedItem = repository.observeItemById(
            id = item.id
        ).first()

        assertEquals(
            item,
            observedItem
        )
    }

    @Test
    fun updateItem_shouldUpdateExistingItemAndReturnUpdatedItem() = runBlocking {
        val item = repository.addItem(
            name = "PlayStation 4",
            category = "Console",
            description = "Console antigo"
        )

        val updatedItem = repository.updateItem(
            item = CollectibleItem(
                id = item.id,
                name = "PlayStation 5",
                category = "Console",
                description = "Console atualizado"
            )
        )

        assertEquals(
            "PlayStation 5",
            updatedItem?.name
        )

        assertEquals(
            "Console atualizado",
            updatedItem?.description
        )

        val savedItem = repository.getItemById(
            id = item.id
        )

        assertEquals(
            updatedItem,
            savedItem
        )
    }

    @Test
    fun updateItem_shouldReturnNullWhenItemDoesNotExist() = runBlocking {
        val result = repository.updateItem(
            item = CollectibleItem(
                id = 999L,
                name = "Nintendo Switch",
                category = "Console",
                description = "Console da Nintendo"
            )
        )

        assertNull(result)
    }

    @Test
    fun deleteItemById_shouldRemoveItem() = runBlocking {
        val item = repository.addItem(
            name = "Steam Deck",
            category = "Console",
            description = "PC portátil da Valve"
        )

        repository.deleteItemById(
            id = item.id
        )

        val deletedItem = repository.getItemById(
            id = item.id
        )

        assertNull(deletedItem)
    }

    @Test
    fun addItem_shouldPersistImageUriWhenProvided() = runBlocking {
        val item = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "content://image/ps5"
        )

        val savedItem = repository.getItemById(
            id = item.id
        )

        assertEquals(
            "content://image/ps5",
            savedItem?.imageUri
        )
    }

    @Test
    fun updateItem_shouldUpdateImageUri() = runBlocking {
        val item = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = null
        )

        val updatedItem = repository.updateItem(
            item = item.copy(
                imageUri = "content://image/ps5"
            )
        )

        assertEquals(
            "content://image/ps5",
            updatedItem?.imageUri
        )

        val savedItem = repository.getItemById(
            id = item.id
        )

        assertEquals(
            "content://image/ps5",
            savedItem?.imageUri
        )
    }
}