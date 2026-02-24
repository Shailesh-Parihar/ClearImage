package com.dupecleaner.data.local.dao

import androidx.room.*
import com.dupecleaner.data.local.entity.DuplicateGroupEntity
import com.dupecleaner.data.local.entity.MovedFileEntity
import com.dupecleaner.data.local.entity.ScanHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DuplicateGroupDao {
    @Query("SELECT * FROM duplicate_groups ORDER BY createdAt DESC")
    fun getAllGroups(): Flow<List<DuplicateGroupEntity>>

    @Query("SELECT * FROM duplicate_groups ORDER BY createdAt DESC")
    suspend fun getAllGroupsOnce(): List<DuplicateGroupEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<DuplicateGroupEntity>)

    @Query("DELETE FROM duplicate_groups")
    suspend fun deleteAll()

    @Query("DELETE FROM duplicate_groups WHERE groupId = :groupId")
    suspend fun deleteGroup(groupId: String)

    @Query("SELECT COUNT(*) FROM duplicate_groups")
    fun getCount(): Flow<Int>
}

@Dao
interface MovedFileDao {
    @Query("SELECT * FROM moved_files ORDER BY movedAt DESC")
    fun getAllMovedFiles(): Flow<List<MovedFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovedFile(file: MovedFileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovedFiles(files: List<MovedFileEntity>)

    @Query("DELETE FROM moved_files WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM moved_files")
    fun getCount(): Flow<Int>

    @Query("SELECT SUM(size) FROM moved_files")
    fun getTotalSize(): Flow<Long?>
}

@Dao
interface ScanHistoryDao {
    @Insert
    suspend fun insert(entity: ScanHistoryEntity)

    @Query("SELECT * FROM scan_history ORDER BY scannedAt DESC LIMIT 1")
    suspend fun getLatest(): ScanHistoryEntity?
}
