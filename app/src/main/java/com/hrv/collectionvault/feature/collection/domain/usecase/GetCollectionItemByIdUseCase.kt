package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import javax.inject.Inject

class GetCollectionItemByIdUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository
) {

    // NOVO:
    // Busca um item específico pelo id.
    suspend operator fun invoke(id: Long): CollectibleItem? {
        return collectionRepository.getItemById(id)
    }
}