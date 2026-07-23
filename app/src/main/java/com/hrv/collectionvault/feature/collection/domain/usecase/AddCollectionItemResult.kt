package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem

sealed interface AddCollectionItemResult {

    // NOVO:
    // Resultado de sucesso ao adicionar um item.
    data class Success(
        val item: CollectibleItem
    ) : AddCollectionItemResult

    data object ImageSaveError : AddCollectionItemResult

    // NOVO:
    // Resultado de validação.
    // Não tratamos validação como Exception porque é um fluxo esperado da regra de negócio.
    data class ValidationError(
        val nameError: String? = null,
        val categoryError: String? = null,
        val descriptionError: String? = null
    ) : AddCollectionItemResult
}