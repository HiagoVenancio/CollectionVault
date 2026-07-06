package com.hrv.collectionvault.feature.collection.presentation

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem

data class CollectionDetailUiState(
    val isLoading: Boolean = false,
    val item: CollectibleItem? = null,
    val errorMessage: String? = null,
    val isDeleteConfirmationVisible: Boolean = false,
    val isDeleting: Boolean = false
)