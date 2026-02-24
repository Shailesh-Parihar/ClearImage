package com.dupecleaner.util

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.dupecleaner.domain.model.ImageFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object FileUtils {

    val duplicatesFolderName = "DupeCleaner/Duplicates"

    fun getDuplicatesFolder(): File {
        val dir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            duplicatesFolderName
        )
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun moveFileToDuplicatesFolder(
        context: Context,
        image: ImageFile
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val sourceFile = File(image.path)
            if (!sourceFile.exists()) return@withContext false

            val destDir = getDuplicatesFolder()
            val destFile = File(destDir, image.name)

            sourceFile.copyTo(destFile, overwrite = true)
            sourceFile.delete()

            // Remove from MediaStore
            val uri = ContentUris.withAppendedId(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                image.id
            )
            context.contentResolver.delete(uri, null, null)

            // Notify MediaStore about new file
            scanFileToMediaStore(context, destFile)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteFile(context: Context, image: ImageFile): Boolean =
        withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val uri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        image.id
                    )
                    context.contentResolver.delete(uri, null, null) > 0
                } else {
                    val file = File(image.path)
                    val deleted = file.delete()
                    if (deleted) {
                        val uri = ContentUris.withAppendedId(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            image.id
                        )
                        context.contentResolver.delete(uri, null, null)
                    }
                    deleted
                }
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

    private fun scanFileToMediaStore(context: Context, file: File) {
        try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/*")
                put(MediaStore.Images.Media.DATA, file.absolutePath)
            }
            context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun formatSize(bytes: Long): String = when {
        bytes >= 1_000_000_000 -> "%.2f GB".format(bytes / 1_000_000_000.0)
        bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1_000_000.0)
        bytes >= 1_000 -> "%.1f KB".format(bytes / 1_000.0)
        else -> "$bytes B"
    }
}
