package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem

sealed interface UpdateCollectionItemResult {

    data class Success(
        val item: CollectibleItem
    ) : UpdateCollectionItemResult

    data object NotFound : UpdateCollectionItemResult

    data object ImageSaveError : UpdateCollectionItemResult

    data class ValidationError(
        val nameError: String? = null,
        val categoryError: String? = null,
        val descriptionError: String? = null
    ) : UpdateCollectionItemResult
}