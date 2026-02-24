package com.dupecleaner.presentation.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dupecleaner.presentation.MainViewModel
import com.dupecleaner.presentation.home.HomeScreen
import com.dupecleaner.presentation.duplicates.DuplicatesScreen
import com.dupecleaner.presentation.moved.MovedFilesScreen
import com.dupecleaner.presentation.settings.SettingsScreen

sealed class BottomNavItem(val route: String, val label: String, val icon: ImageVector) {
    object Home : BottomNavItem("home", "Home", Icons.Filled.Home)
    object Duplicates : BottomNavItem("duplicates", "Duplicates", Icons.Filled.FileCopy)
    object Moved : BottomNavItem("moved", "Moved", Icons.Filled.FolderOpen)
    object Settings : BottomNavItem("settings", "Settings", Icons.Filled.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(BottomNavItem.Home, BottomNavItem.Duplicates, BottomNavItem.Moved, BottomNavItem.Settings)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (item == BottomNavItem.Duplicates && uiState.duplicateGroups.isNotEmpty()) {
                                        Badge { Text("${uiState.duplicateGroups.size}") }
                                    }
                                }
                            ) { Icon(item.icon, contentDescription = item.label) }
                        },
                        label = { Text(item.label) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (selectedTab) {
                0 -> HomeScreen(
                    uiState = uiState,
                    onScanClick = viewModel::startScan,
                    onNavigateToDuplicates = { selectedTab = 1 }
                )
                1 -> DuplicatesScreen(
                    uiState = uiState,
                    onToggleSelect = viewModel::toggleImageSelection,
                    onSelectAll = viewModel::selectAllDuplicates,
                    onSelectAllInGroup = viewModel::selectAllInGroup,
                    onDeselectAll = viewModel::deselectAll,
                    onDeleteSelected = viewModel::deleteSelected,
                    onMoveSelected = viewModel::moveSelectedToDuplicatesFolder
                )
                2 -> MovedFilesScreen(
                    uiState = uiState,
                    onDeleteMovedFile = viewModel::deleteMovedFile
                )
                3 -> SettingsScreen()
            }
        }
    }
}
