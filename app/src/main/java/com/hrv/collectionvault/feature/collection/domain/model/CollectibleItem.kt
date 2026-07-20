package com.hrv.collectionvault.feature.collection.domain.model

data class CollectibleItem(
    val id: Long,
    val name: String,
    val category: String,
    val description: String,
    val imageUri: String? = null
)