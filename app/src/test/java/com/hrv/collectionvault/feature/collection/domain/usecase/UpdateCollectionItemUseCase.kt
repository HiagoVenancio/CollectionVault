package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import com.hrv.collectionvault.feature.collection.testing.TestCollectionImageStorage
import com.hrv.collectionvault.feature.collection.testing.TestCollectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class UpdateCollectionItemUseCaseTest {

    @Test
    fun `invoke should keep original image when no new image is selected and image is not removed`() = runBlocking {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            id = existingItem.id,
            name = "PlayStation 5 Updated",
            category = "Console",
            description = "Console atualizado",
            originalImageUri = existingItem.imageUri,
            selectedImageUri = null,
            isImageRemoved = false
        )

        assertTrue(
            result is UpdateCollectionItemResult.Success
        )

        val successResult = result as UpdateCollectionItemResult.Success

        assertEquals(
            "file://old-image.jpg",
            successResult.item.imageUri
        )

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            "PlayStation 5 Updated",
            savedItem?.name
        )

        assertEquals(
            "file://old-image.jpg",
            savedItem?.imageUri
        )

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
    fun `invoke should save selected image and delete original image after successful update`() = runBlocking {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            id = existingItem.id,
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            originalImageUri = existingItem.imageUri,
            selectedImageUri = "content://new-image",
            isImageRemoved = false
        )

        assertTrue(
            result is UpdateCollectionItemResult.Success
        )

        val successResult = result as UpdateCollectionItemResult.Success

        assertEquals(
            "file://internal/image-1.jpg",
            successResult.item.imageUri
        )

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            "file://internal/image-1.jpg",
            savedItem?.imageUri
        )

        assertEquals(
            listOf("content://new-image"),
            imageStorage.savedImages
        )

        assertEquals(
            listOf("file://old-image.jpg"),
            imageStorage.deletedImages
        )
    }

    @Test
    fun `invoke should remove image and delete original image after successful update`() = runBlocking {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            id = existingItem.id,
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            originalImageUri = existingItem.imageUri,
            selectedImageUri = null,
            isImageRemoved = true
        )

        assertTrue(
            result is UpdateCollectionItemResult.Success
        )

        val successResult = result as UpdateCollectionItemResult.Success

        assertEquals(
            null,
            successResult.item.imageUri
        )

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            null,
            savedItem?.imageUri
        )

        assertEquals(
            emptyList<String>(),
            imageStorage.savedImages
        )

        assertEquals(
            listOf("file://old-image.jpg"),
            imageStorage.deletedImages
        )
    }

    @Test
    fun `invoke should return ValidationError and not save image or update repository when name is blank`() = runBlocking {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "file://old-image.jpg"
        )

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            id = existingItem.id,
            name = "",
            category = "Console",
            description = "Console da Sony",
            originalImageUri = existingItem.imageUri,
            selectedImageUri = "content://new-image",
            isImageRemoved = false
        )

        assertTrue(
            result is UpdateCollectionItemResult.ValidationError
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
    fun `invoke should return ImageSaveError when selected image cannot be saved`() = runBlocking {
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

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            id = existingItem.id,
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            originalImageUri = existingItem.imageUri,
            selectedImageUri = "content://new-image",
            isImageRemoved = false
        )

        assertEquals(
            UpdateCollectionItemResult.ImageSaveError,
            result
        )

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            "file://old-image.jpg",
            savedItem?.imageUri
        )

        assertEquals(
            listOf("content://new-image"),
            imageStorage.savedImages
        )

        assertEquals(
            emptyList<String>(),
            imageStorage.deletedImages
        )
    }

    @Test
    fun `invoke should delete copied image and return NotFound when item does not exist`() = runBlocking {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            id = 999L,
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            originalImageUri = "file://old-image.jpg",
            selectedImageUri = "content://new-image",
            isImageRemoved = false
        )

        assertEquals(
            UpdateCollectionItemResult.NotFound,
            result
        )

        assertEquals(
            listOf("content://new-image"),
            imageStorage.savedImages
        )

        assertEquals(
            listOf("file://internal/image-1.jpg"),
            imageStorage.deletedImages
        )
    }

    @Test
    fun `invoke should delete copied image when repository throws after image was saved`() = runBlocking {
        val repository = FailingUpdateCollectionRepository()

        val imageStorage = TestCollectionImageStorage()

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        try {
            useCase(
                id = 1L,
                name = "PlayStation 5",
                category = "Console",
                description = "Console da Sony",
                originalImageUri = "file://old-image.jpg",
                selectedImageUri = "content://new-image",
                isImageRemoved = false
            )

            fail("Expected RuntimeException")
        } catch (exception: RuntimeException) {
            assertEquals(
                "Database error",
                exception.message
            )
        }

        assertEquals(
            listOf("content://new-image"),
            imageStorage.savedImages
        )

        assertEquals(
            listOf("file://internal/image-1.jpg"),
            imageStorage.deletedImages
        )
    }

    private fun createUseCase(
        repository: CollectionRepository,
        imageStorage: TestCollectionImageStorage
    ): UpdateCollectionItemUseCase {
        return UpdateCollectionItemUseCase(
            collectionRepository = repository,
            collectionImageStorage = imageStorage,
            collectionItemValidator = CollectionItemValidator()
        )
    }

    private class FailingUpdateCollectionRepository : CollectionRepository {

        override fun getItems(): Flow<List<CollectibleItem>> {
            return flowOf(emptyList())
        }

        override fun observeItemById(
            id: Long
        ): Flow<CollectibleItem?> {
            return flowOf(null)
        }

        override suspend fun getItemById(
            id: Long
        ): CollectibleItem? {
            return null
        }

        override suspend fun addItem(
            name: String,
            category: String,
            description: String,
            imageUri: String?
        ): CollectibleItem {
            throw UnsupportedOperationException()
        }

        override suspend fun deleteItemById(
            id: Long
        ) {
            // No-op
        }

        override suspend fun updateItem(
            item: CollectibleItem
        ): CollectibleItem? {
            throw RuntimeException("Database error")
        }
    }
}