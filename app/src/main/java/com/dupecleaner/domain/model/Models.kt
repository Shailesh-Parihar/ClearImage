package com.dupecleaner.domain.model

data class ImageFile(
    val id: Long,
    val uri: String,
    val path: String,
    val name: String,
    val size: Long,
    val dateAdded: Long,
    val width: Int,
    val height: Int,
    val mimeType: String,
    val hash: String = ""
) {
    val sizeFormatted: String get() {
        return when {
            size >= 1_000_000 -> "%.1f MB".format(size / 1_000_000.0)
            size >= 1_000 -> "%.1f KB".format(size / 1_000.0)
            else -> "$size B"
        }
    }
    val resolution: String get() = "${width}×${height}"
}

data class DuplicateGroup(
    val id: String,
    val images: List<ImageFile>,
    val totalWastedSize: Long,
    val originalIndex: Int = 0
) {
    val duplicates: List<ImageFile> get() = images.filterIndexed { i, _ -> i != originalIndex }
    val original: ImageFile get() = images[originalIndex]
    val wastedFormatted: String get() {
        return when {
            totalWastedSize >= 1_000_000 -> "%.1f MB".format(totalWastedSize / 1_000_000.0)
            totalWastedSize >= 1_000 -> "%.1f KB".format(totalWastedSize / 1_000.0)
            else -> "$totalWastedSize B"
        }
    }
}

data class ScanStats(
    val totalScanned: Int = 0,
    val duplicateGroups: Int = 0,
    val duplicateImages: Int = 0,
    val wastedBytes: Long = 0L,
    val freedBytes: Long = 0L,
    val lastScanTime: Long = 0L
)

enum class ScanStatus { IDLE, SCANNING, COMPLETED, ERROR }

data class ScanProgress(
    val status: ScanStatus = ScanStatus.IDLE,
    val current: Int = 0,
    val total: Int = 0,
    val message: String = ""
) {
    val percentage: Float get() = if (total > 0) current.toFloat() / total else 0f
}
