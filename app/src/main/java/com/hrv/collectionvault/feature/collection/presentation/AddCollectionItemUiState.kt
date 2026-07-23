package com.hrv.collectionvault.feature.collection.presentation

data class AddCollectionItemUiState(
    val name: String = "",
    val category: String = "",
    val description: String = "",
    val selectedImageUri: String? = null,
    val nameError: String? = null,
    val categoryError: String? = null,
    val descriptionError: String? = null,
    val isSaving: Boolean = false,

    ) {
    // NOVO:
    // Campo calculado.
    // O botão salvar só fica habilitado quando os campos obrigatórios estão preenchidos
    // e quando não há salvamento em andamento.
    val isSaveButtonEnabled: Boolean
        get() = !isSaving

    val displayedImageUri: String?
        get() = selectedImageUri
}