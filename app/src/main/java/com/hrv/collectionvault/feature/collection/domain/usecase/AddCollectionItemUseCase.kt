package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import com.hrv.collectionvault.feature.collection.domain.storage.CollectionImageStorage
import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import javax.inject.Inject

class AddCollectionItemUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val collectionImageStorage: CollectionImageStorage,
    private val collectionItemValidator: CollectionItemValidator
) {

    suspend operator fun invoke(
        name: String,
        category: String,
        description: String,
        selectedImageUri: String? = null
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

        var copiedImageUri: String? = null

        val finalImageUri = if (selectedImageUri != null) {
            val savedImageUri = collectionImageStorage.saveImage(
                sourceUri = selectedImageUri
            )

            if (savedImageUri == null) {
                return AddCollectionItemResult.ImageSaveError
            }

            copiedImageUri = savedImageUri
            savedImageUri
        } else {
            null
        }

        val item = try {
            collectionRepository.addItem(
                name = trimmedName,
                category = trimmedCategory,
                description = trimmedDescription,
                imageUri = finalImageUri
            )
        } catch (exception: Exception) {
            // NOVO:
            // Se a imagem foi copiada, mas o banco falhou,
            // removemos a imagem nova para não deixar arquivo órfão.
            copiedImageUri?.let { imageUri ->
                collectionImageStorage.deleteImage(
                    imageUri = imageUri
                )
            }

            throw exception
        }

        return AddCollectionItemResult.Success(
            item = item
        )
    }
}