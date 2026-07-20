package com.hrv.collectionvault.feature.collection.data.storage

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.hrv.collectionvault.feature.collection.domain.storage.CollectionImageStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject

class LocalCollectionImageStorage @Inject constructor(
    @ApplicationContext private val context: Context
) : CollectionImageStorage {

    override suspend fun saveImage(
        sourceUri: String
    ): String? {
        return withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(sourceUri)

                val imagesDirectory = File(
                    context.filesDir,
                    "collection_images"
                )

                if (!imagesDirectory.exists()) {
                    imagesDirectory.mkdirs()
                }

                val mimeType = context.contentResolver.getType(uri)

                val extension = MimeTypeMap
                    .getSingleton()
                    .getExtensionFromMimeType(mimeType)
                    ?: "jpg"

                val destinationFile = File(
                    imagesDirectory,
                    "${UUID.randomUUID()}.$extension"
                )

                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    destinationFile.outputStream().use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                } ?: return@withContext null

                Uri.fromFile(destinationFile).toString()
            } catch (exception: Exception) {
                null
            }
        }
    }

    override suspend fun deleteImage(
        imageUri: String
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(imageUri)

                if (uri.scheme != FILE_SCHEME) {
                    return@withContext false
                }

                val path = uri.path ?: return@withContext false

                val imageFile = File(path)

                val imagesDirectory = File(
                    context.filesDir,
                    IMAGES_DIRECTORY_NAME
                )

                val imageCanonicalPath = imageFile.canonicalPath
                val directoryCanonicalPath = imagesDirectory.canonicalPath

                if (!imageCanonicalPath.startsWith(directoryCanonicalPath)) {
                    return@withContext false
                }

                if (!imageFile.exists()) {
                    return@withContext false
                }

                imageFile.delete()
            } catch (exception: Exception) {
                false
            }
        }
    }

    private companion object {
        const val IMAGES_DIRECTORY_NAME = "collection_images"
        const val DEFAULT_IMAGE_EXTENSION = "jpg"
        const val FILE_SCHEME = "file"
    }
}