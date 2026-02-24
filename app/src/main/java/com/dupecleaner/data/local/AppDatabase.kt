package com.dupecleaner.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dupecleaner.data.local.dao.DuplicateGroupDao
import com.dupecleaner.data.local.dao.MovedFileDao
import com.dupecleaner.data.local.dao.ScanHistoryDao
import com.dupecleaner.data.local.entity.DuplicateGroupEntity
import com.dupecleaner.data.local.entity.MovedFileEntity
import com.dupecleaner.data.local.entity.ScanHistoryEntity

@Database(
    entities = [DuplicateGroupEntity::class, MovedFileEntity::class, ScanHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun duplicateGroupDao(): DuplicateGroupDao
    abstract fun movedFileDao(): MovedFileDao
    abstract fun scanHistoryDao(): ScanHistoryDao
}
