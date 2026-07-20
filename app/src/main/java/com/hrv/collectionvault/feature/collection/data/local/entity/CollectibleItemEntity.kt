package com.hrv.collectionvault.feature.collection.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "collectible_items"
)
data class CollectibleItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: String,
    val description: String,
    val imageUri: String? = null
)