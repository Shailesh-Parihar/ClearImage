package com.dupecleaner.presentation.duplicates

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dupecleaner.domain.model.DuplicateGroup
import com.dupecleaner.domain.model.ImageFile
import com.dupecleaner.presentation.MainUiState
import com.dupecleaner.util.FileUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuplicatesScreen(
    uiState: MainUiState,
    onToggleSelect: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onSelectAllInGroup: (DuplicateGroup) -> Unit,
    onDeselectAll: () -> Unit,
    onDeleteSelected: () -> Unit,
    onMoveSelected: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMoveDialog by remember { mutableStateOf(false) }
    val selectedCount = uiState.selectedImages.size

    val selectedSize = uiState.duplicateGroups
        .flatMap { it.images }
        .filter { it.id in uiState.selectedImages }
        .sumOf { it.size }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top bar
        TopAppBar(
            title = {
                if (selectedCount > 0) {
                    Text("$selectedCount selected", fontWeight = FontWeight.SemiBold)
                } else {
                    Column {
                        Text("Duplicates", fontWeight = FontWeight.Bold)
                        if (uiState.duplicateGroups.isNotEmpty()) {
                            Text(
                                "${uiState.duplicateGroups.size} groups · ${FileUtils.formatSize(
                                    uiState.duplicateGroups.sumOf { it.totalWastedSize }
                                )} wasted",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            actions = {
                if (uiState.duplicateGroups.isNotEmpty()) {
                    if (selectedCount > 0) {
                        TextButton(onClick = onDeselectAll) { Text("Clear") }
                    } else {
                        TextButton(onClick = onSelectAll) { Text("Select All") }
                    }
                }
            }
        )

        // Action bar when items selected
        AnimatedVisibility(visible = selectedCount > 0) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        FileUtils.formatSize(selectedSize),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { showMoveDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Filled.DriveFileMove, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Move")
                    }
                    Button(
                        onClick = { showDeleteDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
            }
        }

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator()
                    Text("Processing…")
                }
            }
        } else if (uiState.duplicateGroups.isEmpty()) {
            EmptyDuplicatesView()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.duplicateGroups, key = { it.id }) { group ->
                    DuplicateGroupCard(
                        group = group,
                        selectedImages = uiState.selectedImages,
                        onToggleSelect = onToggleSelect,
                        onSelectAllInGroup = { onSelectAllInGroup(group) }
                    )
                }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete $selectedCount images?") },
            text = {
                Text("This will permanently delete ${FileUtils.formatSize(selectedSize)} of duplicate images. This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = { showDeleteDialog = false; onDeleteSelected() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Move confirmation dialog
    if (showMoveDialog) {
        AlertDialog(
            onDismissRequest = { showMoveDialog = false },
            icon = { Icon(Icons.Filled.DriveFileMove, contentDescription = null) },
            title = { Text("Move $selectedCount images?") },
            text = {
                Text("Images will be moved to Pictures/DupeCleaner/Duplicates. You can review or delete them later.")
            },
            confirmButton = {
                Button(onClick = { showMoveDialog = false; onMoveSelected() }) { Text("Move") }
            },
            dismissButton = {
                TextButton(onClick = { showMoveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun DuplicateGroupCard(
    group: DuplicateGroup,
    selectedImages: Set<Long>,
    onToggleSelect: (Long) -> Unit,
    onSelectAllInGroup: () -> Unit
) {
    val allSelected = group.duplicates.all { it.id in selectedImages }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Group header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "${group.images.size} copies · ${group.wastedFormatted} wasted",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        group.original.name.take(30),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(onClick = onSelectAllInGroup) {
                    Text(if (allSelected) "Deselect" else "Select All")
                }
            }

            // Images row: show original + duplicates
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Original (not selectable)
                ImageTile(
                    image = group.original,
                    label = "Original",
                    isSelected = false,
                    isOriginal = true,
                    onToggle = {}
                )

                // Duplicates (selectable)
                group.duplicates.take(3).forEach { dup ->
                    ImageTile(
                        image = dup,
                        label = "Duplicate",
                        isSelected = dup.id in selectedImages,
                        isOriginal = false,
                        onToggle = { onToggleSelect(dup.id) }
                    )
                }
                if (group.duplicates.size > 3) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+${group.duplicates.size - 3}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ImageTile(
    image: ImageFile,
    label: String,
    isSelected: Boolean,
    isOriginal: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !isOriginal) { onToggle() }
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        AsyncImage(
            model = image.uri,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Label chip
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(4.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isOriginal) Color(0xFF4CAF50).copy(0.85f) else Color(0xFFE91E63).copy(0.85f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(label, fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        // Selection checkmark
        if (!isOriginal) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else Color.Black.copy(0.4f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = null,
                        modifier = Modifier.size(14.dp), tint = Color.White)
                }
            }
        }
        // Size label
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(0.5f))
                .padding(horizontal = 3.dp, vertical = 1.dp)
        ) {
            Text(image.sizeFormatted, fontSize = 8.sp, color = Color.White)
        }
    }
}

@Composable
fun EmptyDuplicatesView() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = Color(0xFF4CAF50)
            )
            Text("No Duplicates Found!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                "Your gallery is clean!\nGo to Home tab and tap Scan to check.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
