package com.dupecleaner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dupecleaner.data.local.entity.MovedFileEntity
import com.dupecleaner.data.repository.DuplicateRepository
import com.dupecleaner.domain.model.DuplicateGroup
import com.dupecleaner.domain.model.ImageFile
import com.dupecleaner.domain.model.ScanProgress
import com.dupecleaner.domain.model.ScanStats
import com.dupecleaner.domain.model.ScanStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val scanProgress: ScanProgress = ScanProgress(),
    val duplicateGroups: List<DuplicateGroup> = emptyList(),
    val selectedImages: Set<Long> = emptySet(),
    val stats: ScanStats = ScanStats(),
    val movedFiles: List<MovedFileEntity> = emptyList(),
    val snackbarMessage: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: DuplicateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getDuplicateGroups().collect { groups ->
                _uiState.update { it.copy(duplicateGroups = groups) }
            }
        }
        viewModelScope.launch {
            repository.getMovedFiles().collect { moved ->
                _uiState.update { it.copy(movedFiles = moved) }
            }
        }
        viewModelScope.launch {
            repository.getScanStats().collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
    }

    fun startScan() {
        if (_uiState.value.scanProgress.status == ScanStatus.SCANNING) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    scanProgress = ScanProgress(ScanStatus.SCANNING, message = "Starting scan…"),
                    selectedImages = emptySet()
                )
            }
            try {
                val groups = repository.scanGallery { current, total, msg ->
                    _uiState.update {
                        it.copy(
                            scanProgress = ScanProgress(
                                status = ScanStatus.SCANNING,
                                current = current,
                                total = total,
                                message = msg
                            )
                        )
                    }
                }
                _uiState.update {
                    it.copy(
                        duplicateGroups = groups,
                        scanProgress = ScanProgress(
                            status = ScanStatus.COMPLETED,
                            current = groups.size,
                            total = groups.size,
                            message = "Found ${groups.size} duplicate groups"
                        ),
                        snackbarMessage = if (groups.isEmpty()) "No duplicates found!" else "Found ${groups.size} duplicate groups"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        scanProgress = ScanProgress(ScanStatus.ERROR, message = "Error: ${e.message}"),
                        snackbarMessage = "Scan failed: ${e.message}"
                    )
                }
            }
        }
    }

    fun toggleImageSelection(imageId: Long) {
        val current = _uiState.value.selectedImages
        _uiState.update {
            it.copy(
                selectedImages = if (imageId in current) current - imageId else current + imageId
            )
        }
    }

    fun selectAllDuplicates() {
        val allDuplicateIds = _uiState.value.duplicateGroups
            .flatMap { group -> group.duplicates.map { it.id } }
            .toSet()
        _uiState.update { it.copy(selectedImages = allDuplicateIds) }
    }

    fun selectAllInGroup(group: DuplicateGroup) {
        val ids = group.duplicates.map { it.id }.toSet()
        val current = _uiState.value.selectedImages
        _uiState.update { it.copy(selectedImages = current + ids) }
    }

    fun deselectAll() {
        _uiState.update { it.copy(selectedImages = emptySet()) }
    }

    fun deleteSelected() {
        val selected = _uiState.value.selectedImages
        if (selected.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val imagesToDelete = _uiState.value.duplicateGroups
                .flatMap { it.images }
                .filter { it.id in selected }

            val deleted = repository.deleteImages(imagesToDelete)
            // Refresh
            _uiState.update {
                it.copy(
                    selectedImages = emptySet(),
                    isLoading = false,
                    snackbarMessage = "Deleted $deleted images"
                )
            }
            repository.scanGallery { _, _, _ -> }
        }
    }

    fun moveSelectedToDuplicatesFolder() {
        val selected = _uiState.value.selectedImages
        if (selected.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val imagesToMove = _uiState.value.duplicateGroups
                .flatMap { it.images }
                .filter { it.id in selected }

            val moved = repository.moveFilesToDuplicatesFolder(imagesToMove)
            _uiState.update {
                it.copy(
                    selectedImages = emptySet(),
                    isLoading = false,
                    snackbarMessage = "Moved $moved images to DupeCleaner/Duplicates"
                )
            }
            repository.scanGallery { _, _, _ -> }
        }
    }

    fun deleteMovedFile(id: Long) {
        viewModelScope.launch {
            repository.deleteMovedFile(id)
            _uiState.update { it.copy(snackbarMessage = "File permanently deleted") }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
