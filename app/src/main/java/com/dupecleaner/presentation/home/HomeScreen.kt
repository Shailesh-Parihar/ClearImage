package com.dupecleaner.presentation.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dupecleaner.domain.model.ScanStatus
import com.dupecleaner.presentation.MainUiState
import com.dupecleaner.util.FileUtils

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onScanClick: () -> Unit,
    onNavigateToDuplicates: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "DupeCleaner",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Clean your gallery",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.CleaningServices,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        // Scan progress card
        ScanProgressCard(uiState = uiState, onScanClick = onScanClick)

        // Stats cards
        if (uiState.duplicateGroups.isNotEmpty()) {
            val totalWasted = uiState.duplicateGroups.sumOf { it.totalWastedSize }
            val totalDuplicates = uiState.duplicateGroups.sumOf { it.duplicates.size }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.FileCopy,
                    label = "Groups",
                    value = "${uiState.duplicateGroups.size}",
                    color = MaterialTheme.colorScheme.primary
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Image,
                    label = "Duplicates",
                    value = "$totalDuplicates",
                    color = Color(0xFFE91E63)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Storage,
                    label = "Wasted",
                    value = FileUtils.formatSize(totalWasted),
                    color = Color(0xFFFF6D00)
                )
            }

            // View duplicates button
            Button(
                onClick = onNavigateToDuplicates,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.ArrowForward, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("View & Clean Duplicates", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Storage freed
        if ((uiState.stats.freedBytes) > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Column {
                        Text("Storage Freed", fontWeight = FontWeight.SemiBold)
                        Text(
                            FileUtils.formatSize(uiState.stats.freedBytes),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        // Tips
        TipsCard()
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun ScanProgressCard(uiState: MainUiState, onScanClick: () -> Unit) {
    val progress = uiState.scanProgress
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (progress.status) {
                ScanStatus.IDLE -> {
                    Icon(Icons.Filled.Search, contentDescription = null,
                        modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("Ready to scan", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Text("Tap below to find duplicate images", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(
                        onClick = onScanClick,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Start Scan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                ScanStatus.SCANNING -> {
                    val infiniteTransition = rememberInfiniteTransition(label = "scan")
                    val rotation by infiniteTransition.animateFloat(
                        0f, 360f,
                        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
                        label = "rotation"
                    )
                    Icon(
                        Icons.Filled.Refresh, contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Scanning gallery…", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Text(
                        progress.message,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                    if (progress.total > 0) {
                        LinearProgressIndicator(
                            progress = { progress.percentage },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            "${progress.current} / ${progress.total}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)))
                    }
                }
                ScanStatus.COMPLETED -> {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null,
                        modifier = Modifier.size(48.dp), tint = Color(0xFF4CAF50))
                    Text("Scan Complete!", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Text(progress.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(
                        onClick = onScanClick,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Scan Again", fontSize = 16.sp)
                    }
                }
                ScanStatus.ERROR -> {
                    Icon(Icons.Filled.Error, contentDescription = null,
                        modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error)
                    Text("Scan Failed", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Text(progress.message, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    Button(
                        onClick = onScanClick,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Retry", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(0.1f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TipsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = Color(0xFFFFC107))
                Text("Tips", fontWeight = FontWeight.SemiBold)
            }
            Text("• Duplicates are moved to Pictures/DupeCleaner/Duplicates folder", fontSize = 13.sp)
            Text("• Review moved files before deleting them permanently", fontSize = 13.sp)
            Text("• The highest quality copy is always kept in gallery", fontSize = 13.sp)
        }
    }
}
