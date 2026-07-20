package com.hrv.collectionvault.feature.collection.testing

import com.hrv.collectionvault.feature.collection.domain.storage.CollectionImageStorage

class TestCollectionImageStorage : CollectionImageStorage {

    var shouldFailOnSave: Boolean = false

    val savedImages = mutableListOf<String>()

    val deletedImages = mutableListOf<String>()

    override suspend fun saveImage(
        sourceUri: String
    ): String? {
        savedImages.add(sourceUri)

        if (shouldFailOnSave) {
            return null
        }

        return "file://internal/image-${savedImages.size}.jpg"
    }

    override suspend fun deleteImage(
        imageUri: String
    ): Boolean {
        deletedImages.add(imageUri)

        return true
    }
}