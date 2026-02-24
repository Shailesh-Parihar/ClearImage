package com.dupecleaner.util

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.dupecleaner.domain.model.DuplicateGroup
import com.dupecleaner.domain.model.ImageFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

object GalleryScanner {

    suspend fun getAllImages(context: Context): List<ImageFile> = withContext(Dispatchers.IO) {
        val images = mutableListOf<ImageFile>()
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.MIME_TYPE
        )
        val selection = "${MediaStore.Images.Media.SIZE} > 0"
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection, selection, null, sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val path = cursor.getString(dataCol) ?: continue
                val uri = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString()
                ).toString()

                images.add(
                    ImageFile(
                        id = id,
                        uri = uri,
                        path = path,
                        name = cursor.getString(nameCol) ?: "",
                        size = cursor.getLong(sizeCol),
                        dateAdded = cursor.getLong(dateCol),
                        width = cursor.getInt(widthCol),
                        height = cursor.getInt(heightCol),
                        mimeType = cursor.getString(mimeCol) ?: "image/*"
                    )
                )
            }
        }
        images
    }

    suspend fun findDuplicates(
        context: Context,
        images: List<ImageFile>,
        sensitivityThreshold: Int = 10,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ): List<DuplicateGroup> = withContext(Dispatchers.IO) {

        val groups = mutableListOf<DuplicateGroup>()
        val visited = mutableSetOf<Long>()

        // Step 1: Group by exact file size (quick pre-filter)
        val sizeGroups = images.groupBy { it.size }.filter { it.value.size > 1 }
        val candidates = sizeGroups.values.flatten()

        val total = candidates.size
        var processed = 0

        // Step 2: Hash candidates and group by MD5 first
        val md5Map = mutableMapOf<String, MutableList<ImageFile>>()
        for (img in candidates) {
            if (img.id in visited) continue
            val hash = try {
                HashUtils.md5HashFromUri(context, Uri.parse(img.uri))
            } catch (e: Exception) { "" }
            if (hash.isNotEmpty()) {
                md5Map.getOrPut(hash) { mutableListOf() }.add(img.copy(hash = hash))
            }
            processed++
            onProgress(processed, total)
        }

        // Step 3: Create groups from exact matches
        for ((_, groupImages) in md5Map) {
            if (groupImages.size > 1) {
                val sorted = groupImages.sortedByDescending { it.size * it.width * it.height }
                val wasted = sorted.drop(1).sumOf { it.size }
                groups.add(
                    DuplicateGroup(
                        id = UUID.randomUUID().toString(),
                        images = sorted,
                        totalWastedSize = wasted,
                        originalIndex = 0
                    )
                )
                sorted.forEach { visited.add(it.id) }
            }
        }

        // Step 4: Perceptual hash for visually similar (not already grouped)
        val unvisited = images.filter { it.id !in visited }
        if (unvisited.isNotEmpty()) {
            val pHashMap = mutableListOf<Pair<ImageFile, String>>()
            for (img in unvisited) {
                val ph = HashUtils.perceptualHash(context, Uri.parse(img.uri))
                if (ph.isNotEmpty()) pHashMap.add(Pair(img, ph))
            }

            val similarVisited = mutableSetOf<Long>()
            for (i in pHashMap.indices) {
                val (imgA, hashA) = pHashMap[i]
                if (imgA.id in similarVisited) continue
                val similarGroup = mutableListOf(imgA)
                for (j in i + 1 until pHashMap.size) {
                    val (imgB, hashB) = pHashMap[j]
                    if (imgB.id in similarVisited) continue
                    if (HashUtils.areSimilar(hashA, hashB, sensitivityThreshold)) {
                        similarGroup.add(imgB)
                        similarVisited.add(imgB.id)
                    }
                }
                if (similarGroup.size > 1) {
                    val sorted = similarGroup.sortedByDescending { it.size * it.width * it.height }
                    val wasted = sorted.drop(1).sumOf { it.size }
                    groups.add(
                        DuplicateGroup(
                            id = UUID.randomUUID().toString(),
                            images = sorted,
                            totalWastedSize = wasted,
                            originalIndex = 0
                        )
                    )
                    sorted.forEach { similarVisited.add(it.id) }
                }
                similarVisited.add(imgA.id)
            }
        }

        groups.sortedByDescending { it.totalWastedSize }
    }
}
