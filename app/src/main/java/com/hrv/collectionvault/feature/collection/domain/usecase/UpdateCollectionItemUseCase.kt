package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import com.hrv.collectionvault.feature.collection.domain.storage.CollectionImageStorage
import com.hrv.collectionvault.feature.collection.domain.validation.CollectionItemValidator
import javax.inject.Inject

class UpdateCollectionItemUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val collectionImageStorage: CollectionImageStorage,
    private val collectionItemValidator: CollectionItemValidator
) {

    suspend operator fun invoke(
        id: Long,
        name: String,
        category: String,
        description: String,
        originalImageUri: String?,
        selectedImageUri: String?,
        isImageRemoved: Boolean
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

        var copiedImageUri: String? = null

        val finalImageUri = when {
            isImageRemoved -> {
                null
            }

            selectedImageUri != null -> {
                val savedImageUri = collectionImageStorage.saveImage(
                    sourceUri = selectedImageUri
                )

                if (savedImageUri == null) {
                    return UpdateCollectionItemResult.ImageSaveError
                }

                copiedImageUri = savedImageUri
                savedImageUri
            }

            else -> {
                originalImageUri
            }
        }

        val updatedItem = try {
            collectionRepository.updateItem(
                item = CollectibleItem(
                    id = id,
                    name = trimmedName,
                    category = trimmedCategory,
                    description = trimmedDescription,
                    imageUri = finalImageUri
                )
            )
        } catch (exception: Exception) {
            // NOVO:
            // Se copiamos uma imagem nova, mas o banco falhou,
            // removemos a imagem recém-copiada para não deixar arquivo órfão.
            copiedImageUri?.let { imageUri ->
                collectionImageStorage.deleteImage(
                    imageUri = imageUri
                )
            }

            throw exception
        }

        if (updatedItem == null) {
            // NOVO:
            // Se o item não existe mais e copiamos uma imagem nova,
            // apagamos a imagem nova porque ela não será usada.
            copiedImageUri?.let { imageUri ->
                collectionImageStorage.deleteImage(
                    imageUri = imageUri
                )
            }

            return UpdateCollectionItemResult.NotFound
        }

        // NOVO:
        // Só apagamos a imagem antiga depois que o banco foi atualizado com sucesso.
        if (
            originalImageUri != null &&
            originalImageUri != finalImageUri
        ) {
            collectionImageStorage.deleteImage(
                imageUri = originalImageUri
            )
        }

        return UpdateCollectionItemResult.Success(
            item = updatedItem
        )
    }
}