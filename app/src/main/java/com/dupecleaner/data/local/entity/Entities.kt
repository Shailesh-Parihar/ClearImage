package com.dupecleaner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "duplicate_groups")
data class DuplicateGroupEntity(
    @PrimaryKey val groupId: String,
    val imageIds: String,       // comma-separated list of image IDs
    val imagePaths: String,     // comma-separated paths
    val imageUris: String,      // comma-separated uris
    val imageSizes: String,     // comma-separated sizes
    val imageNames: String,
    val imageWidths: String,
    val imageHeights: String,
    val imageDates: String,
    val imageMimes: String,
    val totalWastedSize: Long,
    val originalIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "moved_files")
data class MovedFileEntity(
    @PrimaryKey val id: Long,
    val originalPath: String,
    val newPath: String,
    val name: String,
    val size: Long,
    val movedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val totalScanned: Int,
    val duplicateGroups: Int,
    val duplicateImages: Int,
    val wastedBytes: Long,
    val scannedAt: Long = System.currentTimeMillis()
)
