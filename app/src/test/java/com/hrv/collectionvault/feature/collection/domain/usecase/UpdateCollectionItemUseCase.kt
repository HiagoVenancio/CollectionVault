package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import com.hrv.collectionvault.feature.collection.testing.TestCollectionRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCollectionItemUseCaseTest {

    private val repository = TestCollectionRepository()

    private val validator = CollectionItemValidator()

    private val useCase = UpdateCollectionItemUseCase(
        collectionRepository = repository,
        collectionItemValidator = validator
    )

    @Test
    fun `invoke should update item when data is valid`() = runBlocking {
        repository.setItems(
            listOf(
                CollectibleItem(
                    id = 1L,
                    name = "PlayStation 4",
                    category = "Console",
                    description = "Console antigo"
                )
            )
        )

        val result = useCase(
            id = 1L,
            name = "PlayStation 5",
            category = "Console",
            description = "Console atualizado",
            imageUri = null
        )

        assertTrue(result is UpdateCollectionItemResult.Success)

        val successResult = result as UpdateCollectionItemResult.Success

        assertEquals(
            "PlayStation 5",
            successResult.item.name
        )

        assertEquals(
            "Console atualizado",
            successResult.item.description
        )

        assertEquals(
            "PlayStation 5",
            repository.currentItems().first().name
        )
    }

    @Test
    fun `invoke should trim values before updating item`() = runBlocking {
        repository.setItems(
            listOf(
                CollectibleItem(
                    id = 1L,
                    name = "Steam Deck",
                    category = "Console",
                    description = "Descrição antiga"
                )
            )
        )

        val result = useCase(
            id = 1L,
            name = "  Steam Deck OLED  ",
            category = "  Console  ",
            description = "  Nova descrição  ",
            imageUri = null
        )

        assertTrue(result is UpdateCollectionItemResult.Success)

        val successResult = result as UpdateCollectionItemResult.Success

        assertEquals(
            "Steam Deck OLED",
            successResult.item.name
        )

        assertEquals(
            "Console",
            successResult.item.category
        )

        assertEquals(
            "Nova descrição",
            successResult.item.description
        )
    }

    @Test
    fun `invoke should return not found when item does not exist`() = runBlocking {
        repository.setItems(
            emptyList()
        )

        val result = useCase(
            id = 999L,
            name = "Nintendo Switch",
            category = "Console",
            description = "Console da Nintendo",
            imageUri = null
        )

        assertTrue(result is UpdateCollectionItemResult.NotFound)
    }

    @Test
    fun `invoke should return validation error and keep original item when data is invalid`() = runBlocking {
        repository.setItems(
            listOf(
                CollectibleItem(
                    id = 1L,
                    name = "Nintendo Switch",
                    category = "Console",
                    description = "Console portátil",
                    imageUri = "content://image/ps5"
                )
            )
        )

        val result = useCase(
            id = 1L,
            name = "",
            category = "Console",
            description = "Descrição atualizada",
            imageUri = "content://image/ps5"
        )

        assertTrue(result is UpdateCollectionItemResult.ValidationError)

        val validationError = result as UpdateCollectionItemResult.ValidationError

        assertEquals(
            "Informe o nome do item.",
            validationError.nameError
        )

        assertEquals(
            "Nintendo Switch",
            repository.currentItems().first().name
        )

        assertEquals(
            "Console portátil",
            repository.currentItems().first().description
        )
    }

    @Test
    fun `invoke should update item imageUri when data is valid`() = runBlocking {
        val repository = TestCollectionRepository()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "content://image/ps5"
        )

        val useCase = UpdateCollectionItemUseCase(
            collectionRepository = repository,
            collectionItemValidator = CollectionItemValidator()
        )

        val result = useCase(
            id = existingItem.id,
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",

            // NOVO:
            imageUri = "content://image/ps5"
        )

        assertTrue(
            result is UpdateCollectionItemResult.Success
        )

        val successResult = result as UpdateCollectionItemResult.Success

        assertEquals(
            "content://image/ps5",
            successResult.item.imageUri
        )

        val savedItem = repository.getItemById(
            id = existingItem.id
        )

        assertEquals(
            "content://image/ps5",
            savedItem?.imageUri
        )
    }

    @Test
    fun `invoke should remove item imageUri when imageUri is null`() = runBlocking {
        val repository = TestCollectionRepository()

        val existingItem = repository.addItem(
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",
            imageUri = "content://image/ps5"
        )

        val useCase = UpdateCollectionItemUseCase(
            collectionRepository = repository,
            collectionItemValidator = CollectionItemValidator()
        )

        val result = useCase(
            id = existingItem.id,
            name = "PlayStation 5",
            category = "Console",
            description = "Console da Sony",

            // NOVO:
            imageUri = null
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
    }
}