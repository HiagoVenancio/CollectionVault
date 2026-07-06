package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import javax.inject.Inject

class DeleteCollectionItemUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository
) {

    // NOVO:
    // Representa a ação de domínio de excluir um item.
    suspend operator fun invoke(id: Long) {
        collectionRepository.deleteItemById(id)
    }
}