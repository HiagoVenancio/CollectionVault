package com.hrv.collectionvault.feature.collection.presentation

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem

data class CollectionListUiState(
    val isLoading: Boolean = false,
    val items: List<CollectibleItem> = emptyList(),
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val availableCategories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val selectedSortOption: CollectionSortOption = CollectionSortOption.NEWEST
)