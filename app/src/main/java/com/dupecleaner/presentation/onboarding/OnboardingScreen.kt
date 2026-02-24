package com.dupecleaner.presentation.onboarding

import android.Manifest
import android.os.Build
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.*

data class OnboardPage(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val color: Color
)

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        OnboardPage(
            Icons.Filled.PhotoLibrary,
            "Welcome to DupeCleaner",
            "Free up storage by finding and removing duplicate photos from your gallery automatically.",
            Color(0xFF6200EE)
        ),
        OnboardPage(
            Icons.Filled.FindInPage,
            "Smart Detection",
            "Uses advanced perceptual hashing to find exact duplicates AND visually similar images.",
            Color(0xFF03DAC6)
        ),
        OnboardPage(
            Icons.Filled.FolderOpen,
            "Safe & Organized",
            "Duplicates are moved to a DupeCleaner folder first. Review before permanent deletion.",
            Color(0xFFFF6D00)
        )
    )

    var currentPage by remember { mutableStateOf(0) }

    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberMultiplePermissionsState(
            listOf(Manifest.permission.READ_MEDIA_IMAGES)
        )
    } else {
        rememberMultiplePermissionsState(
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(pages[currentPage].color.copy(0.15f), Color.Transparent)
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(40.dp))

            // Page content with animation
            AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    slideInHorizontally { it } + fadeIn() togetherWith
                    slideOutHorizontally { -it } + fadeOut()
                },
                label = "onboarding"
            ) { page ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(pages[page].color.copy(0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            pages[page].icon,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp),
                            tint = pages[page].color
                        )
                    }
                    Spacer(Modifier.height(32.dp))
                    Text(
                        pages[page].title,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        pages[page].description,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 24.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Dots indicator
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pages.indices.forEach { i ->
                        Box(
                            modifier = Modifier
                                .size(if (i == currentPage) 24.dp else 8.dp, 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (i == currentPage) pages[currentPage].color
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))

                if (currentPage < pages.size - 1) {
                    Button(
                        onClick = { currentPage++ },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Next", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    // Last page — request permissions and go
                    Button(
                        onClick = {
                            if (permissions.allPermissionsGranted) {
                                onFinish()
                            } else {
                                permissions.launchMultiplePermissionRequest()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (permissions.allPermissionsGranted) "Get Started!" else "Grant Permission & Start",
                            fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (permissions.allPermissionsGranted) {
                        LaunchedEffect(Unit) { onFinish() }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
