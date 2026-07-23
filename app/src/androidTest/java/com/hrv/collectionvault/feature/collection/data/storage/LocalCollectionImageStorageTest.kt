package com.hrv.collectionvault.feature.collection.data.storage

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class LocalCollectionImageStorageTest {

    private lateinit var context: Context

    private lateinit var storage: LocalCollectionImageStorage

    private val imagesDirectory: File
        get() = File(
            context.filesDir,
            "collection_images"
        )

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        storage = LocalCollectionImageStorage(
            context = context
        )

        clearImagesDirectory()
        clearTestCacheFiles()
    }

    @After
    fun tearDown() {
        clearImagesDirectory()
        clearTestCacheFiles()
    }

    @Test
    fun saveImage_shouldCopySourceFileToCollectionImagesDirectory() = runBlocking {
        val sourceBytes = "fake-image-content".toByteArray()

        val sourceFile = createSourceFile(
            fileName = "source-image.jpg",
            bytes = sourceBytes
        )

        val sourceUri = Uri.fromFile(sourceFile).toString()

        val savedImageUri = storage.saveImage(
            sourceUri = sourceUri
        )

        assertNotNull(
            savedImageUri
        )

        val parsedSavedUri = Uri.parse(savedImageUri)

        assertEquals(
            "file",
            parsedSavedUri.scheme
        )

        val savedPath = parsedSavedUri.path
            ?: throw AssertionError("Saved image Uri should have a path.")

        val savedFile = File(savedPath)

        assertTrue(
            savedFile.exists()
        )

        assertTrue(
            savedFile.isFile
        )

        // NOVO:
        // Garante que o arquivo foi salvo dentro da pasta controlada pelo app.
        assertTrue(
            savedFile.canonicalPath.startsWith(
                imagesDirectory.canonicalPath
            )
        )

        assertArrayEquals(
            sourceBytes,
            savedFile.readBytes()
        )
    }

    @Test
    fun deleteImage_shouldDeleteImageInsideCollectionImagesDirectory() = runBlocking {
        val sourceFile = createSourceFile(
            fileName = "source-image-to-delete.jpg",
            bytes = "image-to-delete".toByteArray()
        )

        val savedImageUri = storage.saveImage(
            sourceUri = Uri.fromFile(sourceFile).toString()
        )

        assertNotNull(
            savedImageUri
        )

        val savedFile = File(
            Uri.parse(savedImageUri).path
                ?: throw AssertionError("Saved image Uri should have a path.")
        )

        assertTrue(
            savedFile.exists()
        )

        val wasDeleted = storage.deleteImage(
            imageUri = savedImageUri!!
        )

        assertTrue(
            wasDeleted
        )

        assertFalse(
            savedFile.exists()
        )
    }

    @Test
    fun deleteImage_shouldReturnFalseWhenUriIsNotFileScheme() = runBlocking {
        val wasDeleted = storage.deleteImage(
            imageUri = "content://external/image.jpg"
        )

        assertFalse(
            wasDeleted
        )
    }

    @Test
    fun deleteImage_shouldReturnFalseWhenFileDoesNotExist() = runBlocking {
        val nonExistingFile = File(
            imagesDirectory,
            "missing-image.jpg"
        )

        val wasDeleted = storage.deleteImage(
            imageUri = Uri.fromFile(nonExistingFile).toString()
        )

        assertFalse(
            wasDeleted
        )
    }

    @Test
    fun deleteImage_shouldNotDeleteFileOutsideCollectionImagesDirectory() {
        runBlocking {
            val outsideFile = File(
                context.filesDir,
                "outside-image.jpg"
            )

            outsideFile.writeText(
                text = "outside-image-content"
            )

            assertTrue(
                outsideFile.exists()
            )

            val wasDeleted = storage.deleteImage(
                imageUri = Uri.fromFile(outsideFile).toString()
            )

            assertFalse(
                wasDeleted
            )

            assertTrue(
                outsideFile.exists()
            )

            outsideFile.delete()
        }
    }

    private fun createSourceFile(
        fileName: String,
        bytes: ByteArray
    ): File {
        val file = File(
            context.cacheDir,
            fileName
        )

        file.writeBytes(
            bytes
        )

        return file
    }

    private fun clearImagesDirectory() {
        if (imagesDirectory.exists()) {
            imagesDirectory.deleteRecursively()
        }
    }

    private fun clearTestCacheFiles() {
        File(
            context.cacheDir,
            "source-image.jpg"
        ).delete()

        File(
            context.cacheDir,
            "source-image-to-delete.jpg"
        ).delete()
    }
}