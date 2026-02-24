package com.dupecleaner.data.repository

import android.content.Context
import android.net.Uri
import com.dupecleaner.data.local.dao.DuplicateGroupDao
import com.dupecleaner.data.local.dao.MovedFileDao
import com.dupecleaner.data.local.dao.ScanHistoryDao
import com.dupecleaner.data.local.entity.DuplicateGroupEntity
import com.dupecleaner.data.local.entity.MovedFileEntity
import com.dupecleaner.data.local.entity.ScanHistoryEntity
import com.dupecleaner.domain.model.DuplicateGroup
import com.dupecleaner.domain.model.ImageFile
import com.dupecleaner.domain.model.ScanStats
import com.dupecleaner.util.FileUtils
import com.dupecleaner.util.GalleryScanner
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DuplicateRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val groupDao: DuplicateGroupDao,
    private val movedFileDao: MovedFileDao,
    private val scanHistoryDao: ScanHistoryDao
) {

    fun getDuplicateGroups(): Flow<List<DuplicateGroup>> =
        groupDao.getAllGroups().map { entities -> entities.map { it.toDomain() } }

    fun getMovedFiles(): Flow<List<MovedFileEntity>> = movedFileDao.getAllMovedFiles()

    fun getScanStats(): Flow<ScanStats> = combine(
        groupDao.getCount(),
        movedFileDao.getCount(),
        movedFileDao.getTotalSize()
    ) { groupCount, movedCount, movedSize ->
        ScanStats(
            duplicateGroups = groupCount,
            freedBytes = movedSize ?: 0L
        )
    }

    suspend fun scanGallery(onProgress: (Int, Int, String) -> Unit): List<DuplicateGroup> {
        onProgress(0, 0, "Loading gallery images…")
        val images = GalleryScanner.getAllImages(context)
        onProgress(0, images.size, "Found ${images.size} images. Analyzing…")

        val groups = GalleryScanner.findDuplicates(
            context, images,
            sensitivityThreshold = 10
        ) { current, total ->
            onProgress(current, total, "Scanning $current / $total images…")
        }

        // Save to DB
        groupDao.deleteAll()
        if (groups.isNotEmpty()) {
            groupDao.insertGroups(groups.map { it.toEntity() })
            scanHistoryDao.insert(
                ScanHistoryEntity(
                    totalScanned = images.size,
                    duplicateGroups = groups.size,
                    duplicateImages = groups.sumOf { it.images.size - 1 },
                    wastedBytes = groups.sumOf { it.totalWastedSize }
                )
            )
        }
        return groups
    }

    suspend fun moveFilesToDuplicatesFolder(images: List<ImageFile>): Int {
        var moved = 0
        for (img in images) {
            val success = FileUtils.moveFileToDuplicatesFolder(context, img)
            if (success) {
                movedFileDao.insertMovedFile(
                    MovedFileEntity(
                        id = img.id,
                        originalPath = img.path,
                        newPath = "${FileUtils.getDuplicatesFolder().absolutePath}/${img.name}",
                        name = img.name,
                        size = img.size
                    )
                )
                moved++
            }
        }
        return moved
    }

    suspend fun deleteImages(images: List<ImageFile>): Int {
        var deleted = 0
        for (img in images) {
            if (FileUtils.deleteFile(context, img)) deleted++
        }
        return deleted
    }

    suspend fun deleteMovedFile(id: Long) = movedFileDao.deleteById(id)

    // Entity <-> Domain conversions
    private fun DuplicateGroup.toEntity(): DuplicateGroupEntity {
        return DuplicateGroupEntity(
            groupId = id,
            imageIds = images.joinToString(",") { it.id.toString() },
            imagePaths = images.joinToString("|||") { it.path },
            imageUris = images.joinToString("|||") { it.uri },
            imageSizes = images.joinToString(",") { it.size.toString() },
            imageNames = images.joinToString("|||") { it.name },
            imageWidths = images.joinToString(",") { it.width.toString() },
            imageHeights = images.joinToString(",") { it.height.toString() },
            imageDates = images.joinToString(",") { it.dateAdded.toString() },
            imageMimes = images.joinToString("|||") { it.mimeType },
            totalWastedSize = totalWastedSize,
            originalIndex = originalIndex
        )
    }

    private fun DuplicateGroupEntity.toDomain(): DuplicateGroup {
        val ids = imageIds.split(",")
        val paths = imagePaths.split("|||")
        val uris = imageUris.split("|||")
        val sizes = imageSizes.split(",")
        val names = imageNames.split("|||")
        val widths = imageWidths.split(",")
        val heights = imageHeights.split(",")
        val dates = imageDates.split(",")
        val mimes = imageMimes.split("|||")

        val imgs = ids.indices.map { i ->
            ImageFile(
                id = ids[i].toLongOrNull() ?: 0L,
                path = paths.getOrElse(i) { "" },
                uri = uris.getOrElse(i) { "" },
                size = sizes.getOrElse(i) { "0" }.toLongOrNull() ?: 0L,
                name = names.getOrElse(i) { "" },
                width = widths.getOrElse(i) { "0" }.toIntOrNull() ?: 0,
                height = heights.getOrElse(i) { "0" }.toIntOrNull() ?: 0,
                dateAdded = dates.getOrElse(i) { "0" }.toLongOrNull() ?: 0L,
                mimeType = mimes.getOrElse(i) { "image/*" }
            )
        }
        return DuplicateGroup(
            id = groupId,
            images = imgs,
            totalWastedSize = totalWastedSize,
            originalIndex = originalIndex
        )
    }
}
