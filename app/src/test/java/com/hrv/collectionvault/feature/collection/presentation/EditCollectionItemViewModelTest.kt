package com.hrv.collectionvault.feature.collection.presentation

import androidx.lifecycle.SavedStateHandle
import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.usecase.GetCollectionItemByIdUseCase
import com.hrv.collectionvault.feature.collection.domain.usecase.UpdateCollectionItemUseCase
import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import com.hrv.collectionvault.feature.collection.testing.TestCollectionImageStorage
import com.hrv.collectionvault.feature.collection.testing.TestCollectionRepository
import com.hrv.collectionvault.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditCollectionItemViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `init should load item and fill ui state`() = runTest {
        val repository = TestCollectionRepository()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)

        assertEquals(
            "PlayStation 5",
            state.name
        )

        assertEquals(
            "Console",
            state.category
        )

        assertEquals(
            "Console da Sony",
            state.description
        )

        assertEquals(
            "file://old-image.jpg",
            state.originalImageUri
        )

        assertEquals(
            null,
            state.selectedImageUri
        )

        assertFalse(state.isImageRemoved)

        assertEquals(
            "file://old-image.jpg",
            state.displayedImageUri
        )
    }

    @Test
    fun `onImageSelected should update selectedImageUri and clear image removed flag`() = runTest {
        val repository = TestCollectionRepository()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository
        )

        advanceUntilIdle()

        viewModel.onImageSelected(
            imageUri = "content://new-image"
        )

        val state = viewModel.uiState.value

        assertEquals(
            "file://old-image.jpg",
            state.originalImageUri
        )

        assertEquals(
            "content://new-image",
            state.selectedImageUri
        )

        assertFalse(state.isImageRemoved)

        assertEquals(
            "content://new-image",
            state.displayedImageUri
        )
    }

    @Test
    fun `onRemoveImageClick should clear selected image and mark image as removed`() = runTest {
        val repository = TestCollectionRepository()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository
        )

        advanceUntilIdle()

        viewModel.onImageSelected(
            imageUri = "content://new-image"
        )

        viewModel.onRemoveImageClick()

        val state = viewModel.uiState.value

        assertEquals(
            "file://old-image.jpg",
            state.originalImageUri
        )

        assertEquals(
            null,
            state.selectedImageUri
        )

        assertTrue(state.isImageRemoved)

        assertEquals(
            null,
            state.displayedImageUri
        )
    }

    @Test
    fun `onSaveClick should emit NavigateBack when update succeeds`() = runTest {
        val repository = TestCollectionRepository()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository
        )

        advanceUntilIdle()

        val eventDeferred = async {
            viewModel.events.first()
        }

        viewModel.onNameChange("PlayStation 5 Updated")

        viewModel.onSaveClick()

        advanceUntilIdle()

        val event = eventDeferred.await()

        assertEquals(
            EditCollectionItemUiEvent.NavigateBack,
            event
        )

        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertEquals(
            "file://old-image.jpg",
            state.originalImageUri
        )

        assertEquals(
            null,
            state.selectedImageUri
        )

        assertFalse(state.isImageRemoved)

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            "PlayStation 5 Updated",
            savedItem?.name
        )
    }

    @Test
    fun `onSaveClick should update image state when selected image is saved successfully`() = runTest {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository,
            imageStorage = imageStorage
        )

        advanceUntilIdle()

        val eventDeferred = async {
            viewModel.events.first()
        }

        viewModel.onImageSelected(
            imageUri = "content://new-image"
        )

        viewModel.onSaveClick()

        advanceUntilIdle()

        val event = eventDeferred.await()

        assertEquals(
            EditCollectionItemUiEvent.NavigateBack,
            event
        )

        val state = viewModel.uiState.value

        assertEquals(
            "file://internal/image-1.jpg",
            state.originalImageUri
        )

        assertEquals(
            null,
            state.selectedImageUri
        )

        assertFalse(state.isImageRemoved)

        assertEquals(
            "file://internal/image-1.jpg",
            state.displayedImageUri
        )
    }

    @Test
    fun `onSaveClick should show field errors when validation fails`() = runTest {
        val repository = TestCollectionRepository()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository
        )

        advanceUntilIdle()

        viewModel.onNameChange("")

        viewModel.onSaveClick()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertEquals(
            "Informe o nome do item.",
            state.nameError
        )

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            "PlayStation 5",
            savedItem?.name
        )

        assertEquals(
            "file://old-image.jpg",
            savedItem?.imageUri
        )
    }

    @Test
    fun `onSaveClick should emit ShowMessage when image save fails`() = runTest {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage().apply {
            shouldFailOnSave = true
        }

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository,
            imageStorage = imageStorage
        )

        advanceUntilIdle()

        val eventDeferred = async {
            viewModel.events.first()
        }

        viewModel.onImageSelected(
            imageUri = "content://new-image"
        )

        viewModel.onSaveClick()

        advanceUntilIdle()

        val event = eventDeferred.await()

        assertEquals(
            EditCollectionItemUiEvent.ShowMessage(
                message = "Não foi possível salvar a imagem."
            ),
            event
        )

        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertEquals(
            "content://new-image",
            state.selectedImageUri
        )

        assertEquals(
            "content://new-image",
            state.displayedImageUri
        )

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            "file://old-image.jpg",
            savedItem?.imageUri
        )
    }

    @Test
    fun `onSaveClick should set errorMessage when item is not found during update`() = runTest {
        val repository = TestCollectionRepository()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository
        )

        advanceUntilIdle()

        repository.deleteItemById(
            id = existingItem.id
        )

        viewModel.onSaveClick()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertEquals(
            "Item não encontrado.",
            state.errorMessage
        )
    }

    @Test
    fun `onSaveClick should not update twice when already saving`() = runTest {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val viewModel = createViewModel(
            itemId = existingItem.id,
            repository = repository,
            imageStorage = imageStorage
        )

        advanceUntilIdle()

        viewModel.onImageSelected(
            imageUri = "content://new-image"
        )

        viewModel.onSaveClick()
        viewModel.onSaveClick()

        advanceUntilIdle()

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            "file://internal/image-1.jpg",
            savedItem?.imageUri
        )

        // CORRIGIDO:
        // Se o duplo clique passasse, o storage salvaria a imagem duas vezes.
        assertEquals(
            listOf("content://new-image"),
            imageStorage.savedImages
        )

        assertEquals(
            listOf("file://old-image.jpg"),
            imageStorage.deletedImages
        )

        val state = viewModel.uiState.value

        assertFalse(state.isSaving)

        assertEquals(
            "file://internal/image-1.jpg",
            state.originalImageUri
        )

        assertEquals(
            null,
            state.selectedImageUri
        )

        assertFalse(state.isImageRemoved)
    }

    private fun createViewModel(
        itemId: Long,
        repository: TestCollectionRepository,
        imageStorage: TestCollectionImageStorage = TestCollectionImageStorage()
    ): EditCollectionItemViewModel {
        return EditCollectionItemViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf(
                    "itemId" to itemId
                )
            ),
            getCollectionItemByIdUseCase = GetCollectionItemByIdUseCase(
                collectionRepository = repository
            ),
            updateCollectionItemUseCase = UpdateCollectionItemUseCase(
                collectionRepository = repository,
                collectionImageStorage = imageStorage,
                collectionItemValidator = CollectionItemValidator()
            )
        )
    }
}