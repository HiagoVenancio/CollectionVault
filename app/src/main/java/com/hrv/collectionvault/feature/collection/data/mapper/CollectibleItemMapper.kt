package com.hrv.collectionvault.feature.collection.data.mapper

import com.hrv.collectionvault.feature.collection.data.local.entity.CollectibleItemEntity
import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem

// NOVO:
// Converte Entity do banco para Model de domínio.
fun CollectibleItemEntity.toDomain(): CollectibleItem {
    return CollectibleItem(
        id = id,
        name = name,
        category = category,
        description = description,
        imageUri = imageUri
    )
}

// NOVO:
// Converte Model de domínio para Entity do banco.
fun CollectibleItem.toEntity(): CollectibleItemEntity {
    return CollectibleItemEntity(
        id = id,
        name = name,
        category = category,
        description = description,
        imageUri = imageUri
    )
}

// NOVO:
// Cria uma Entity a partir dos campos do formulário.
// Como o id é autoGenerate, usamos id = 0L.
fun createCollectibleItemEntity(
    name: String,
    category: String,
    description: String,
    imageUri: String? = null
): CollectibleItemEntity {
    return CollectibleItemEntity(
        id = 0L,
        name = name,
        category = category,
        description = description,
        imageUri = imageUri
    )
}