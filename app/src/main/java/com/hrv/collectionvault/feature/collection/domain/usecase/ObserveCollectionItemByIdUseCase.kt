package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCollectionItemByIdUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository
) {

    operator fun invoke(id: Long): Flow<CollectibleItem?> {
        return collectionRepository.observeItemById(id)
    }
}