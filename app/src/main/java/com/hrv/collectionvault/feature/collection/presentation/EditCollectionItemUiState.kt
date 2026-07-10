package com.hrv.collectionvault.feature.collection.presentation

data class EditCollectionItemUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,

    val name: String = "",
    val category: String = "",
    val description: String = "",
    val imageUri: String? = null,

    val nameError: String? = null,
    val categoryError: String? = null,
    val descriptionError: String? = null
) {
    val isSaveButtonEnabled: Boolean
        get() = !isLoading && !isSaving
}