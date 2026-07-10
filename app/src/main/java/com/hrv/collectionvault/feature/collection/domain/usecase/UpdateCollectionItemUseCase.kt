package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import javax.inject.Inject

class UpdateCollectionItemUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val collectionItemValidator: CollectionItemValidator
) {

    suspend operator fun invoke(
        id: Long,
        name: String,
        category: String,
        description: String,
        imageUri: String?
    ): UpdateCollectionItemResult {
        val trimmedName = name.trim()
        val trimmedCategory = category.trim()
        val trimmedDescription = description.trim()

        val validationResult = collectionItemValidator.validate(
            name = trimmedName,
            category = trimmedCategory,
            description = trimmedDescription
        )

        if (validationResult.hasErrors) {
            return UpdateCollectionItemResult.ValidationError(
                nameError = validationResult.nameError,
                categoryError = validationResult.categoryError,
                descriptionError = validationResult.descriptionError
            )
        }

        val updatedItem = collectionRepository.updateItem(
            item = CollectibleItem(
                id = id,
                name = trimmedName,
                category = trimmedCategory,
                description = trimmedDescription,
                imageUri = imageUri
            )
        )

        return if (updatedItem == null) {
            UpdateCollectionItemResult.NotFound
        } else {
            UpdateCollectionItemResult.Success(
                item = updatedItem
            )
        }
    }
}