package com.hrv.collectionvault.feature.collection.presentation

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.usecase.GetCollectionItemsUseCase
import com.hrv.collectionvault.feature.collection.testing.TestCollectionRepository
import com.hrv.collectionvault.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `init should load items sorted by newest`() = runTest {
        val viewModel = createViewModel(
            items = createItems()
        )

        // NOVO:
        // Necessário por causa do debounce inicial da busca.
        advanceTimeBy(300)
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)

        assertEquals(
            listOf(4L, 3L, 2L, 1L),
            state.items.map { item ->
                item.id
            }
        )
    }

    @Test
    fun `onSearchQueryChange should filter items by query after debounce`() = runTest {
        val viewModel = createViewModel(
            items = createItems()
        )

        advanceTimeBy(300)
        advanceUntilIdle()

        viewModel.onSearchQueryChange("steam")

        // NOVO:
        // Como a busca usa debounce(300), precisamos avançar 300ms.
        advanceTimeBy(300)
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(
            "steam",
            state.searchQuery
        )

        assertEquals(
            listOf("Steam Deck"),
            state.items.map { item ->
                item.name
            }
        )
    }

    @Test
    fun `onCategorySelected should filter items by selected category`() = runTest {
        val viewModel = createViewModel(
            items = createItems()
        )

        advanceTimeBy(300)
        advanceUntilIdle()

        viewModel.onCategorySelected("Funko")

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(
            "Funko",
            state.selectedCategory
        )

        assertEquals(
            listOf("Funko Darth Vader"),
            state.items.map { item ->
                item.name
            }
        )
    }

    @Test
    fun `onCategorySelected should clear category when clicking same category again`() = runTest {
        val viewModel = createViewModel(
            items = createItems()
        )

        advanceTimeBy(300)
        advanceUntilIdle()

        viewModel.onCategorySelected("Console")
        advanceUntilIdle()

        viewModel.onCategorySelected("Console")
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(
            null,
            state.selectedCategory
        )

        assertEquals(
            listOf(4L, 3L, 2L, 1L),
            state.items.map { item ->
                item.id
            }
        )
    }

    @Test
    fun `onSortOptionSelected should sort items by name ascending`() = runTest {
        val viewModel = createViewModel(
            items = createItems()
        )

        advanceTimeBy(300)
        advanceUntilIdle()

        viewModel.onSortOptionSelected(
            CollectionSortOption.NAME_ASC
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(
            CollectionSortOption.NAME_ASC,
            state.selectedSortOption
        )

        assertEquals(
            listOf(
                "Funko Darth Vader",
                "Nintendo Switch",
                "PlayStation 5",
                "Steam Deck"
            ),
            state.items.map { item ->
                item.name
            }
        )
    }

    @Test
    fun `search category and sort should work together`() = runTest {
        val viewModel = createViewModel(
            items = createItems()
        )

        advanceTimeBy(300)
        advanceUntilIdle()

        viewModel.onSearchQueryChange("console")
        advanceTimeBy(300)
        advanceUntilIdle()

        viewModel.onCategorySelected("Console")
        advanceUntilIdle()

        viewModel.onSortOptionSelected(
            CollectionSortOption.NAME_ASC
        )
        runCurrent()

        val state = viewModel.uiState.value

        assertEquals(
            "console",
            state.searchQuery
        )

        assertEquals(
            "Console",
            state.selectedCategory
        )

        assertEquals(
            CollectionSortOption.NAME_ASC,
            state.selectedSortOption
        )

        assertEquals(
            listOf(
                "Nintendo Switch",
                "PlayStation 5"
            ),
            state.items.map { item ->
                item.name
            }
        )
    }

    private fun createViewModel(
        items: List<CollectibleItem>
    ): CollectionListViewModel {
        val repository = TestCollectionRepository()

        repository.setItems(
            newItems = items
        )

        return CollectionListViewModel(
            getCollectionItemsUseCase = GetCollectionItemsUseCase(
                collectionRepository = repository
            ),
            collectionListItemsProcessor = CollectionListItemsProcessor()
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
                category = "Portátil",
                description = "PC portátil da Valve"
            )
        )
    }
}