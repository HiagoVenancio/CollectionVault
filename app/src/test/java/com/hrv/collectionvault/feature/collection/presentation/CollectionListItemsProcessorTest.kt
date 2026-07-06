package com.hrv.collectionvault.feature.collection.presentation

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import org.junit.Assert.assertEquals
import org.junit.Test

class CollectionListItemsProcessorTest {

    private val processor = CollectionListItemsProcessor()

    @Test
    fun `process should return all items when query and category are empty`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "",
            selectedCategory = null,
            sortOption = CollectionSortOption.NEWEST
        )

        assertEquals(
            listOf(4L, 3L, 2L, 1L),
            result.items.map { item -> item.id }
        )
    }

    @Test
    fun `process should filter items by name`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "playstation",
            selectedCategory = null,
            sortOption = CollectionSortOption.NEWEST
        )

        assertEquals(
            listOf("PlayStation 5"),
            result.items.map { item -> item.name }
        )
    }

    @Test
    fun `process should filter items by category`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "",
            selectedCategory = "Console",
            sortOption = CollectionSortOption.NEWEST
        )

        assertEquals(
            listOf("Steam Deck", "Nintendo Switch", "PlayStation 5"),
            result.items.map { item -> item.name }
        )
    }

    @Test
    fun `process should filter items by description`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "portátil",
            selectedCategory = null,
            sortOption = CollectionSortOption.NEWEST
        )

        assertEquals(
            listOf("Steam Deck", "Nintendo Switch"),
            result.items.map { item -> item.name }
        )
    }

    @Test
    fun `process should filter by query and category together`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "portátil",
            selectedCategory = "Console",
            sortOption = CollectionSortOption.NEWEST
        )

        assertEquals(
            listOf("Steam Deck", "Nintendo Switch"),
            result.items.map { item -> item.name }
        )
    }

    @Test
    fun `process should sort by oldest`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "",
            selectedCategory = null,
            sortOption = CollectionSortOption.OLDEST
        )

        assertEquals(
            listOf(1L, 2L, 3L, 4L),
            result.items.map { item -> item.id }
        )
    }

    @Test
    fun `process should sort by name ascending`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "",
            selectedCategory = null,
            sortOption = CollectionSortOption.NAME_ASC
        )

        assertEquals(
            listOf(
                "Funko Darth Vader",
                "Nintendo Switch",
                "PlayStation 5",
                "Steam Deck"
            ),
            result.items.map { item -> item.name }
        )
    }

    @Test
    fun `process should sort by name descending`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "",
            selectedCategory = null,
            sortOption = CollectionSortOption.NAME_DESC
        )

        assertEquals(
            listOf(
                "Steam Deck",
                "PlayStation 5",
                "Nintendo Switch",
                "Funko Darth Vader"
            ),
            result.items.map { item -> item.name }
        )
    }

    @Test
    fun `process should sort by category ascending`() {
        val items = createItems()

        val result = processor.process(
            items = items,
            query = "",
            selectedCategory = null,
            sortOption = CollectionSortOption.CATEGORY_ASC
        )

        assertEquals(
            listOf(
                "Console",
                "Console",
                "Console",
                "Funko"
            ),
            result.items.map { item -> item.category }
        )
    }

    @Test
    fun `process should extract unique sorted categories`() {
        val items = listOf(
            CollectibleItem(
                id = 1L,
                name = "PlayStation 5",
                category = "Console",
                description = "Console da Sony"
            ),
            CollectibleItem(
                id = 2L,
                name = "Nintendo Switch",
                category = " console ",
                description = "Console portátil"
            ),
            CollectibleItem(
                id = 3L,
                name = "Funko Darth Vader",
                category = "Funko",
                description = "Colecionável"
            )
        )

        val result = processor.process(
            items = items,
            query = "",
            selectedCategory = null,
            sortOption = CollectionSortOption.NEWEST
        )

        assertEquals(
            listOf("Console", "Funko"),
            result.availableCategories
        )
    }

    private fun createItems(): List<CollectibleItem> {
        return listOf(
            CollectibleItem(
                id = 1L,
                name = "PlayStation 5",
                category = "Console",
                description = "Console da Sony"
            ),
            CollectibleItem(
                id = 2L,
                name = "Nintendo Switch",
                category = "Console",
                description = "Console portátil da Nintendo"
            ),
            CollectibleItem(
                id = 3L,
                name = "Funko Darth Vader",
                category = "Funko",
                description = "Colecionável de Star Wars"
            ),
            CollectibleItem(
                id = 4L,
                name = "Steam Deck",
                category = "Console",
                description = "PC portátil da Valve"
            )
        )
    }
}