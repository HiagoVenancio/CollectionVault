package com.hrv.collectionvault.feature.collection.domain.storage

interface CollectionImageStorage {

    suspend fun saveImage(
        sourceUri: String
    ): String?

    suspend fun deleteImage(
        imageUri: String
    ): Boolean
}