package com.dupecleaner.presentation.settings

import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dupecleaner.util.FileUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var includeScreenshots by remember { mutableStateOf(true) }
    var includeWhatsApp by remember { mutableStateOf(true) }
    var autoScan by remember { mutableStateOf(false) }
    var sensitivityIndex by remember { mutableStateOf(1) }
    val sensitivities = listOf("Exact only", "High (default)", "Medium", "Low")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        TopAppBar(
            title = { Text("Settings", fontWeight = FontWeight.Bold) }
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Scan settings
            SettingsSection(title = "Scan Settings") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Detection Sensitivity", fontWeight = FontWeight.Medium)
                    Text(
                        "Controls how similar images must be to be flagged as duplicates",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    sensitivities.forEachIndexed { index, label ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = sensitivityIndex == index,
                                onClick = { sensitivityIndex = index }
                            )
                            Text(label)
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                ToggleSetting(
                    icon = Icons.Filled.Screenshot,
                    title = "Include Screenshots",
                    subtitle = "Scan screenshots folder for duplicates",
                    checked = includeScreenshots,
                    onToggle = { includeScreenshots = it }
                )

                ToggleSetting(
                    icon = Icons.Filled.Chat,
                    title = "Include WhatsApp/Telegram Media",
                    subtitle = "Scan messaging app media folders",
                    checked = includeWhatsApp,
                    onToggle = { includeWhatsApp = it }
                )

                ToggleSetting(
                    icon = Icons.Filled.Schedule,
                    title = "Auto-scan on Launch",
                    subtitle = "Automatically start scan when app opens",
                    checked = autoScan,
                    onToggle = { autoScan = it }
                )
            }

            // Storage info
            SettingsSection(title = "Storage") {
                val folder = FileUtils.getDuplicatesFolder()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Duplicates Folder", fontWeight = FontWeight.Medium)
                        Text(folder.absolutePath, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(Uri.parse(folder.absolutePath), "resource/folder")
                        }
                        try { context.startActivity(intent) } catch (e: Exception) {}
                    }) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null)
                    }
                }
            }

            // About
            SettingsSection(title = "About") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("DupeCleaner", fontWeight = FontWeight.SemiBold)
                        Text("Version 1.0.0", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    "Uses MD5 hashing + perceptual hashing to detect both exact and visually similar duplicate images.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
fun ToggleSetting(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}
