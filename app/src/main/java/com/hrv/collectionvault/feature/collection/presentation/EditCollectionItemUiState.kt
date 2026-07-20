package com.hrv.collectionvault.feature.collection.presentation

data class EditCollectionItemUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,

    val name: String = "",
    val category: String = "",
    val description: String = "",
    val imageUri: String? = null,

    val originalImageUri: String? = null,
    val selectedImageUri: String? = null,
    val isImageRemoved: Boolean = false,

    val nameError: String? = null,
    val categoryError: String? = null,
    val descriptionError: String? = null
) {
    val isSaveButtonEnabled: Boolean
        get() = !isLoading && !isSaving

    val displayedImageUri: String?
        get() = when {
            isImageRemoved -> null
            selectedImageUri != null -> selectedImageUri
            else -> originalImageUri
        }
}