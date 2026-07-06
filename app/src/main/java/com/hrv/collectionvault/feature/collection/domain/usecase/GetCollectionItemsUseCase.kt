package com.hrv.collectionvault.feature.collection.domain.usecase

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCollectionItemsUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository
) {

    operator fun invoke(): Flow<List<CollectibleItem>> {
        return collectionRepository.getItems()
    }
}