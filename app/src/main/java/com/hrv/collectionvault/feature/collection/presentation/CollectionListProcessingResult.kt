package com.hrv.collectionvault.feature.collection.presentation

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem

data class CollectionListProcessingResult(
    val items: List<CollectibleItem>,
    val availableCategories: List<String>
)