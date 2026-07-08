package com.hrv.collectionvault.feature.collection.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hrv.collectionvault.core.database.CollectionVaultDatabase
import com.hrv.collectionvault.feature.collection.data.local.entity.CollectibleItemEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CollectibleItemDaoTest {

    private lateinit var database: CollectionVaultDatabase

    private lateinit var dao: CollectibleItemDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            CollectionVaultDatabase::class.java
        )
            // NOVO:
            // Aceitável em teste para simplificar.
            // Em produção, não usamos allowMainThreadQueries().
            //.allowMainThreadQueries()
            .build()

        dao = database.collectibleItemDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertItem_shouldSaveItemAndReturnGeneratedId() = runBlocking {
        val item = CollectibleItemEntity(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony"
        )

        val generatedId = dao.insertItem(
            item = item
        )

        val savedItem = dao.getItemById(
            id = generatedId
        )

        assertEquals(
            generatedId,
            savedItem?.id
        )

        assertEquals(
            "PlayStation 5",
            savedItem?.name
        )

        assertEquals(
            "Console",
            savedItem?.category
        )

        assertEquals(
            "Console da Sony",
            savedItem?.description
        )
    }

    @Test
    fun observeItems_shouldReturnItemsOrderedByDescendingId() = runBlocking {
        val firstItemId = dao.insertItem(
            item = CollectibleItemEntity(
                name = "PlayStation 5",
                category = "Console",
                description = "Console da Sony"
            )
        )

        val secondItemId = dao.insertItem(
            item = CollectibleItemEntity(
                name = "Nintendo Switch",
                category = "Console",
                description = "Console portátil"
            )
        )

        val items = dao.observeItems().first()

        assertEquals(
            listOf(secondItemId, firstItemId),
            items.map { item ->
                item.id
            }
        )
    }

    @Test
    fun getItemById_shouldReturnNullWhenItemDoesNotExist() = runBlocking {
        val item = dao.getItemById(
            id = 999L
        )

        assertNull(item)
    }

    @Test
    fun updateItem_shouldUpdateExistingItem() = runBlocking {
        val generatedId = dao.insertItem(
            item = CollectibleItemEntity(
                name = "PlayStation 4",
                category = "Console",
                description = "Console antigo"
            )
        )

        val affectedRows = dao.updateItem(
            item = CollectibleItemEntity(
                id = generatedId,
                name = "PlayStation 5",
                category = "Console",
                description = "Console atualizado"
            )
        )

        val updatedItem = dao.getItemById(
            id = generatedId
        )

        assertEquals(
            1,
            affectedRows
        )

        assertEquals(
            "PlayStation 5",
            updatedItem?.name
        )

        assertEquals(
            "Console atualizado",
            updatedItem?.description
        )
    }

    @Test
    fun deleteItemById_shouldRemoveItem() = runBlocking {
        val generatedId = dao.insertItem(
            item = CollectibleItemEntity(
                name = "Steam Deck",
                category = "Console",
                description = "PC portátil da Valve"
            )
        )

        dao.deleteItemById(
            id = generatedId
        )

        val deletedItem = dao.getItemById(
            id = generatedId
        )

        assertNull(deletedItem)
    }
}