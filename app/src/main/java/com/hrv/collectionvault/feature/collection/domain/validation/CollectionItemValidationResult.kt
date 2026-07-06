package com.hrv.collectionvault.feature.collection.domain.validation

data class CollectionItemValidationResult(
    val nameError: String? = null,
    val categoryError: String? = null,
    val descriptionError: String? = null
) {
    val hasErrors: Boolean
        get() = nameError != null ||
                categoryError != null ||
                descriptionError != null
}