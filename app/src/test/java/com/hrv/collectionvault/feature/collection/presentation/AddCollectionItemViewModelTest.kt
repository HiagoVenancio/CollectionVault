package com.hrv.collectionvault.feature.collection.presentation

import com.hrv.collectionvault.feature.collection.domain.usecase.AddCollectionItemUseCase
import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import com.hrv.collectionvault.feature.collection.testing.TestCollectionImageStorage
import com.hrv.collectionvault.feature.collection.testing.TestCollectionRepository
import com.hrv.collectionvault.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddCollectionItemViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial state should be empty`() = runTest {
        val viewModel = createViewModel()

        val state = viewModel.uiState.value

        assertEquals(
            "",
            state.name
        )

        assertEquals(
            "",
            state.category
        )

        assertEquals(
            "",
            state.description
        )

        assertEquals(
            null,
            state.selectedImageUri
        )

        assertEquals(
            null,
            state.displayedImageUri
        )

        assertFalse(state.isSaving)
    }

    @Test
    fun `onNameChange should update name and clear name error`() = runTest {
        val viewModel = createViewModel()

        viewModel.onNameChange("PlayStation 5")

        val state = viewModel.uiState.value

        assertEquals(
            "PlayStation 5",
            state.name
        )

        assertEquals(
            null,
            state.nameError
        )
    }

    @Test
    fun `onCategoryChange should update category and clear category error`() = runTest {
        val viewModel = createViewModel()

        viewModel.onCategoryChange("Console")

        val state = viewModel.uiState.value

        assertEquals(
            "Console",
            state.category
        )

        assertEquals(
            null,
            state.categoryError
        )
    }

    @Test
    fun `onDescriptionChange should update description and clear description error`() = runTest {
        val viewModel = createViewModel()

        viewModel.onDescriptionChange("Console da Sony")

        val state = viewModel.uiState.value

        assertEquals(
            "Console da Sony",
            state.description
        )

        assertEquals(
            null,
            state.descriptionError
        )
    }

    @Test
    fun `onImageSelected should update selected image`() = runTest {
        val viewModel = createViewModel()

        viewModel.onImageSelected(
            imageUri = "content://image/ps5"
        )

        val state = viewModel.uiState.value

        assertEquals(
            "content://image/ps5",
            state.selectedImageUri
        )

        assertEquals(
            "content://image/ps5",
            state.displayedImageUri
        )
    }

    @Test
    fun `onRemoveImageClick should clear selected image`() = runTest {
        val viewModel = createViewModel()

        viewModel.onImageSelected(
            imageUri = "content://image/ps5"
        )

        viewModel.onRemoveImageClick()

        val state = viewModel.uiState.value

        assertEquals(
            null,
            state.selectedImageUri
        )

        assertEquals(
            null,
            state.displayedImageUri
        )
    }

    @Test
    fun `onSaveClick should emit NavigateBack when item is added successfully without image`() =
        runTest {
            val repository = TestCollectionRepository()

            val viewModel = createViewModel(
                repository = repository
            )

            viewModel.onNameChange("PlayStation 5")
            viewModel.onCategoryChange("Console")
            viewModel.onDescriptionChange("Console da Sony")

            val eventDeferred = async {
                viewModel.events.first()
            }

            // NOVO:
            // Garante que o coletor do SharedFlow já começou antes de emitir o evento.
            runCurrent()

            viewModel.onSaveClick()

            advanceUntilIdle()

            val event = eventDeferred.await()

            assertEquals(
                AddCollectionItemUiEvent.NavigateBack,
                event
            )

            val state = viewModel.uiState.value

            assertFalse(state.isSaving)

            val savedItems = repository.currentItems()

            assertEquals(
                1,
                savedItems.size
            )

            assertEquals(
                "PlayStation 5",
                savedItems.first().name
            )

            assertEquals(
                null,
                savedItems.first().imageUri
            )
        }

    @Test
    fun `onSaveClick should emit NavigateBack when item is added successfully with image`() =
        runTest {
            val repository = TestCollectionRepository()

            val imageStorage = TestCollectionImageStorage()

            val viewModel = createViewModel(
                repository = repository,
                imageStorage = imageStorage
            )

            viewModel.onNameChange("PlayStation 5")
            viewModel.onCategoryChange("Console")
            viewModel.onDescriptionChange("Console da Sony")
            viewModel.onImageSelected("content://image/ps5")

            val eventDeferred = async {
                viewModel.events.first()
            }

            // NOVO:
            // Garante que o coletor do SharedFlow está ativo antes do evento.
            runCurrent()

            viewModel.onSaveClick()

            advanceUntilIdle()

            val event = eventDeferred.await()

            assertEquals(
                AddCollectionItemUiEvent.NavigateBack,
                event
            )

            val state = viewModel.uiState.value

            assertFalse(state.isSaving)

            val savedItems = repository.currentItems()

            assertEquals(
                1,
                savedItems.size
            )

            assertEquals(
                "file://internal/image-1.jpg",
                savedItems.first().imageUri
            )

            assertEquals(
                listOf("content://image/ps5"),
                imageStorage.savedImages
            )

            assertEquals(
                emptyList<String>(),
                imageStorage.deletedImages
            )
        }

    @Test
    fun `onSaveClick should show field errors when validation fails`() = runTest {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val viewModel = createViewModel(
            repository = repository,
            imageStorage = imageStorage
        )

        viewModel.onNameChange("")
        viewModel.onCategoryChange("Console")
        viewModel.onDescriptionChange("Console da Sony")
        viewModel.onImageSelected("content://image/ps5")

        viewModel.onSaveClick()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertEquals(
            "Informe o nome do item.",
            state.nameError
        )

        assertEquals(
            emptyList<Any>(),
            repository.currentItems()
        )

        // NOVO:
        // Validação acontece antes de tentar salvar imagem.
        assertEquals(
            emptyList<String>(),
            imageStorage.savedImages
        )

        assertEquals(
            emptyList<String>(),
            imageStorage.deletedImages
        )
    }

    @Test
    fun `onSaveClick should emit ShowMessage when image save fails`() = runTest {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage().apply {
            shouldFailOnSave = true
        }

        val viewModel = createViewModel(
            repository = repository,
            imageStorage = imageStorage
        )

        val events = mutableListOf<AddCollectionItemUiEvent>()

        // CORRIGIDO:
        // Coletamos o SharedFlow durante todo o teste.
        // backgroundScope é cancelado automaticamente no fim do runTest.
        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.events.collect { event ->
                events.add(event)
            }
        }

        runCurrent()

        viewModel.onNameChange("PlayStation 5")
        viewModel.onCategoryChange("Console")
        viewModel.onDescriptionChange("Console da Sony")
        viewModel.onImageSelected("content://image/ps5")

        viewModel.onSaveClick()

        advanceUntilIdle()

        assertEquals(
            listOf(
                AddCollectionItemUiEvent.ShowMessage(
                    message = "Não foi possível salvar a imagem."
                )
            ),
            events
        )

        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertEquals(
            "content://image/ps5",
            state.selectedImageUri
        )

        assertEquals(
            "content://image/ps5",
            state.displayedImageUri
        )

        assertEquals(
            emptyList<Any>(),
            repository.currentItems()
        )

        assertEquals(
            listOf("content://image/ps5"),
            imageStorage.savedImages
        )

        assertEquals(
            emptyList<String>(),
            imageStorage.deletedImages
        )
    }

    @Test
    fun `onSaveClick should not save twice when already saving`() = runTest {
        val repository = TestCollectionRepository()

        val viewModel = createViewModel(
            repository = repository
        )

        viewModel.onNameChange("PlayStation 5")
        viewModel.onCategoryChange("Console")
        viewModel.onDescriptionChange("Console da Sony")

        viewModel.onSaveClick()
        viewModel.onSaveClick()

        advanceUntilIdle()

        val savedItems = repository.currentItems()

        assertEquals(
            1,
            savedItems.size
        )
    }

    private fun createViewModel(
        repository: TestCollectionRepository = TestCollectionRepository(),
        imageStorage: TestCollectionImageStorage = TestCollectionImageStorage()
    ): AddCollectionItemViewModel {
        return AddCollectionItemViewModel(
            addCollectionItemUseCase = AddCollectionItemUseCase(
                collectionRepository = repository,
                collectionImageStorage = imageStorage,
                collectionItemValidator = CollectionItemValidator()
            )
        )
    }
}