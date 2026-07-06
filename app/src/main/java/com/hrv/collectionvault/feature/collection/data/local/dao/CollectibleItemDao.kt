package com.hrv.collectionvault.feature.collection.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hrv.collectionvault.feature.collection.data.local.entity.CollectibleItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectibleItemDao {

    // Como retorna Flow, a UI poderá atualizar automaticamente quando o banco mudar.
    @Query("SELECT * FROM collectible_items ORDER BY id DESC")
    fun observeItems(): Flow<List<CollectibleItemEntity>>

    // Busca um item específico por id.
    @Query("SELECT * FROM collectible_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): CollectibleItemEntity?

    // Insere um item e retorna o id gerado pelo banco.
    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertItem(
        item: CollectibleItemEntity
    ): Long

    @Query("DELETE FROM collectible_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    @Update
    suspend fun updateItem(
        item: CollectibleItemEntity
    ): Int

    @Query("SELECT * FROM collectible_items WHERE id = :id LIMIT 1")
    fun observeItemById(id: Long): Flow<CollectibleItemEntity?>
}