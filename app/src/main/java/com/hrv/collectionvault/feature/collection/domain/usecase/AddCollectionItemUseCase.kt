package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import javax.inject.Inject

class AddCollectionItemUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val collectionItemValidator: CollectionItemValidator
) {

    suspend operator fun invoke(
        name: String,
        category: String,
        description: String,
        imageUri: String? = null
    ): AddCollectionItemResult {

        val trimmedName = name.trim()
        val trimmedCategory = category.trim()
        val trimmedDescription = description.trim()

        val validationResult = collectionItemValidator.validate(
            name = trimmedName,
            category = trimmedCategory,
            description = trimmedDescription
        )

        if (validationResult.hasErrors) {
            return AddCollectionItemResult.ValidationError(
                nameError = validationResult.nameError,
                categoryError = validationResult.categoryError,
                descriptionError = validationResult.descriptionError
            )
        }

        val item = collectionRepository.addItem(
            name = trimmedName,
            category = trimmedCategory,
            description = trimmedDescription,
            imageUri = imageUri
        )

        return AddCollectionItemResult.Success(
            item = item
        )
    }
}