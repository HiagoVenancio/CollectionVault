package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import com.hrv.collectionvault.feature.collection.testing.TestCollectionImageStorage
import com.hrv.collectionvault.feature.collection.testing.TestCollectionRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddCollectionItemUseCaseTest {

    private val repository = TestCollectionRepository()

    private val validator = CollectionItemValidator()

    private val useCase = AddCollectionItemUseCase(
        collectionRepository = repository,
        collectionImageStorage = TestCollectionImageStorage(),
        collectionItemValidator = validator
    )

    private fun createUseCase(
        repository: TestCollectionRepository,
        imageStorage: TestCollectionImageStorage = TestCollectionImageStorage()
    ): AddCollectionItemUseCase {
        return AddCollectionItemUseCase(
            collectionRepository = repository,
            collectionImageStorage = imageStorage,
            collectionItemValidator = CollectionItemValidator()
        )
    }


    @Test
    fun `invoke should add item without image when selectedImageUri is null`() = runBlocking {
        val repository = TestCollectionRepository()
        val imageStorage = TestCollectionImageStorage()

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            selectedImageUri = null
        )

        assertTrue(
            result is AddCollectionItemResult.Success
        )

        val successResult = result as AddCollectionItemResult.Success

        assertEquals(
            null,
            successResult.item.imageUri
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
    fun `invoke should save selected image and add item with internal image uri`() = runBlocking {
        val repository = TestCollectionRepository()
        val imageStorage = TestCollectionImageStorage()

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            selectedImageUri = "content://image/ps5"
        )

        assertTrue(
            result is AddCollectionItemResult.Success
        )

        val successResult = result as AddCollectionItemResult.Success

        assertEquals(
            "file://internal/image-1.jpg",
            successResult.item.imageUri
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
    fun `invoke should return ImageSaveError when selected image cannot be saved`() = runBlocking {
        val repository = TestCollectionRepository()

        val imageStorage = TestCollectionImageStorage().apply {
            shouldFailOnSave = true
        }

        val useCase = createUseCase(
            repository = repository,
            imageStorage = imageStorage
        )

        val result = useCase(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            selectedImageUri = "content://image/ps5"
        )

        assertEquals(
            AddCollectionItemResult.ImageSaveError,
            result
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
    fun `invoke should return ValidationError and not save image when name is blank`() =
        runBlocking {
            val repository = TestCollectionRepository()
            val imageStorage = TestCollectionImageStorage()

            val useCase = createUseCase(
                repository = repository,
                imageStorage = imageStorage
            )

            val result = useCase(
                name = "",
                category = "Console",
                description = "Console da Sony",
                selectedImageUri = "content://image/ps5"
            )

            assertTrue(
                result is AddCollectionItemResult.ValidationError
            )

            assertEquals(
                emptyList<Any>(),
                repository.currentItems()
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
    fun `invoke should add item when data is valid`() = runBlocking {
        val result = useCase(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony"
        )

        assertTrue(result is AddCollectionItemResult.Success)

        val successResult = result as AddCollectionItemResult.Success

        assertEquals(
            "PlayStation 5",
            successResult.item.name
        )

        assertEquals(
            "Console",
            successResult.item.category
        )

        assertEquals(
            "Console da Sony",
            successResult.item.description
        )

        assertEquals(
            1,
            repository.currentItems().size
        )
    }

    @Test
    fun `invoke should trim values before adding item`() = runBlocking {
        val result = useCase(
            name = "  Steam Deck  ",
            category = "  Console  ",
            description = "  PC portátil da Valve  "
        )

        assertTrue(result is AddCollectionItemResult.Success)

        val successResult = result as AddCollectionItemResult.Success

        assertEquals(
            "Steam Deck",
            successResult.item.name
        )

        assertEquals(
            "Console",
            successResult.item.category
        )

        assertEquals(
            "PC portátil da Valve",
            successResult.item.description
        )
    }

    @Test
    fun `invoke should return validation error when name is blank`() = runBlocking {
        val result = useCase(
            name = "",
            category = "Console",
            description = "Console da Sony"
        )

        assertTrue(result is AddCollectionItemResult.ValidationError)

        val validationError = result as AddCollectionItemResult.ValidationError

        assertEquals(
            "Informe o nome do item.",
            validationError.nameError
        )

        assertEquals(
            0,
            repository.currentItems().size
        )
    }

    @Test
    fun `invoke should return validation error when category is blank`() = runBlocking {
        val result = useCase(
            name = "PlayStation 5",
            category = "",
            description = "Console da Sony"
        )

        assertTrue(result is AddCollectionItemResult.ValidationError)

        val validationError = result as AddCollectionItemResult.ValidationError

        assertEquals(
            "Informe a categoria do item.",
            validationError.categoryError
        )

        assertEquals(
            0,
            repository.currentItems().size
        )
    }
}