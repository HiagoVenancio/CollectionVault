package com.hrv.collectionvault.feature.collection.data.repository

import com.hrv.collectionvault.feature.collection.data.local.dao.CollectibleItemDao
import com.hrv.collectionvault.feature.collection.data.mapper.createCollectibleItemEntity
import com.hrv.collectionvault.feature.collection.data.mapper.toDomain
import com.hrv.collectionvault.feature.collection.data.mapper.toEntity
import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.repository.CollectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// NOVO:
// Repositório real usando Room como fonte de dados local.
class RoomCollectionRepository @Inject constructor(
    private val collectibleItemDao: CollectibleItemDao
) : CollectionRepository {

    // Observa os itens do banco.
    // O DAO retorna Entity, mas o domínio precisa receber CollectibleItem.
    override fun getItems(): Flow<List<CollectibleItem>> {
        return collectibleItemDao
            .observeItems()
            .map { entities ->
                entities.map { entity ->
                    entity.toDomain()
                }
            }
    }

    // Busca um item específico no banco e converte para domínio.
    override suspend fun getItemById(id: Long): CollectibleItem? {
        return collectibleItemDao
            .getItemById(id)
            ?.toDomain()
    }

    // Cria uma Entity a partir dos dados do formulário,
    // salva no banco e retorna o item com o id gerado pelo Room.
    override suspend fun addItem(
        name: String,
        category: String,
        description: String,
        imageUri: String?
    ): CollectibleItem {
        val entity = createCollectibleItemEntity(
            name = name,
            category = category,
            description = description,
            imageUri = imageUri
        )

        val generatedId = collectibleItemDao.insertItem(
            item = entity
        )

        return entity
            .copy(id = generatedId)
            .toDomain()
    }

    override suspend fun deleteItemById(id: Long) {
        collectibleItemDao.deleteItemById(id)
    }

    override suspend fun updateItem(
        item: CollectibleItem
    ): CollectibleItem? {
        val affectedRows = collectibleItemDao.updateItem(
            item = item.toEntity()
        )

        if (affectedRows == 0) {
            return null
        }

        return collectibleItemDao
            .getItemById(item.id)
            ?.toDomain()
    }

    override fun observeItemById(id: Long): Flow<CollectibleItem?> {
        return collectibleItemDao
            .observeItemById(id)
            .map { entity ->
                entity?.toDomain()
            }
    }
}