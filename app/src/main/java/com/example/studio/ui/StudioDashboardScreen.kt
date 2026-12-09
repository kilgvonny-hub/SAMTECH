package com.example.studio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicVideo
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.ViewTimeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.studio.viewmodel.StudioScreen
import com.example.studio.viewmodel.StudioUiState
import com.example.studio.viewmodel.StudioViewModel

data class StudioHubAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val screen: StudioScreen,
    val badge: String? = null
)

@Composable
fun StudioDashboardScreen(
    state: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    var showNewProjectDialog by remember { mutableStateOf(false) }

    val hubActions = listOf(
        StudioHubAction(
            title = "AI Story Generator",
            subtitle = "Create original nursery rhyme stories & verses",
            icon = Icons.Default.AutoAwesome,
            color = Color(0xFF6A1B9A),
            screen = StudioScreen.STORY_GENERATOR,
            badge = "Gemini AI"
        ),
        StudioHubAction(
            title = "AI Scene Studio",
            subtitle = "Direct prompts, camera angles & animations",
            icon = Icons.Default.Movie,
            color = Color(0xFF2E7D32),
            screen = StudioScreen.SCENE_GENERATOR,
            badge = "${state.currentProject.scenes.size} Scenes"
        ),
        StudioHubAction(
            title = "Character Studio",
            subtitle = "Maintain consistent fur, eyes & outfits",
            icon = Icons.Default.Face,
            color = Color(0xFFFF8F00),
            screen = StudioScreen.CHARACTER_STUDIO,
            badge = "6 Characters"
        ),
        StudioHubAction(
            title = "Timeline Editor",
            subtitle = "Multi-track video & audio visual editor",
            icon = Icons.Default.ViewTimeline,
            color = Color(0xFF0288D1),
            screen = StudioScreen.TIMELINE_EDITOR,
            badge = "120 BPM Sync"
        ),
        StudioHubAction(
            title = "Music & Audio",
            subtitle = "Upload tracks, audio trimming & SFX cues",
            icon = Icons.Default.LibraryMusic,
            color = Color(0xFFE65100),
            screen = StudioScreen.AUDIO_STUDIO
        ),
        StudioHubAction(
            title = "AI Video Generator",
            subtitle = "Text-to-Video scene rendering pipeline",
            icon = Icons.Default.SmartDisplay,
            color = Color(0xFFC2185B),
            screen = StudioScreen.VIDEO_GENERATOR,
            badge = if (state.isVideoApiConfigured) "Connected" else "Setup"
        ),
        StudioHubAction(
            title = "Export & Download",
            subtitle = "Render MP4 in 720p, 1080p, or 4K",
            icon = Icons.Default.Download,
            color = Color(0xFF00796B),
            screen = StudioScreen.EXPORT_CENTER,
            badge = if (state.currentProject.isExported) "Ready" else null
        ),
        StudioHubAction(
            title = "Project Settings",
            subtitle = "Duration, aspect ratio, styles & BPM",
            icon = Icons.Default.Settings,
            color = Color(0xFF455A64),
            screen = StudioScreen.PROJECT_SETTINGS
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Project Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFB300)
                            ) {
                                Text(
                                    text = "🎬 ACTIVE PROJECT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF3E2723),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = { viewModel.duplicateCurrentProject() },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "Duplicate Project",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = state.currentProject.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )

                        Text(
                            text = state.currentProject.description,
                            fontSize = 13.sp,
                            color = Color(0xFFE8F5E9),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Project Specs Pills
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecPill("⏱ ${state.currentProject.totalDurationSeconds}s (01:50)")
                            SpecPill("🎵 ${state.currentProject.bpm} BPM")
                            SpecPill("📐 ${state.currentProject.aspectRatio.split(" ").first()}")
                            SpecPill("🎞 ${state.currentProject.scenes.size} Scenes")
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.navigateTo(StudioScreen.TIMELINE_EDITOR) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).testTag("open_timeline_hero_btn")
                            ) {
                                Icon(
                                    Icons.Default.PlayCircle,
                                    contentDescription = "Open Timeline",
                                    tint = Color(0xFF3E2723),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Open Timeline",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2723),
                                    fontSize = 13.sp
                                )
                            }

                            Button(
                                onClick = { showNewProjectDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("create_new_project_hero_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "New Project", tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Project", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Section Title: Studio Production Hub
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Studio Production Hub 🎛️",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Quick Switcher to Kid Playroom
                OutlinedButton(
                    onClick = { viewModel.toggleAppMode() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("switch_to_playroom_btn")
                ) {
                    Text(
                        text = "👶 Kids Playroom",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100)
                    )
                }
            }
        }

        // Production Hub Action Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                hubActions.chunked(2).forEach { rowActions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowActions.forEach { action ->
                            HubActionCard(
                                action = action,
                                onClick = { viewModel.navigateTo(action.screen) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowActions.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Recent Projects Section
        item {
            Text(
                text = "Recent Projects & Video Library 📚",
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(state.allProjects) { proj ->
            val isCurrent = proj.id == state.currentProject.id
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectProject(proj.id) }
                    .border(
                        width = if (isCurrent) 2.dp else 1.dp,
                        color = if (isCurrent) Color(0xFF2E7D32) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isCurrent) Color(0xFF2E7D32) else Color(0xFFFFB300),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.MusicVideo,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = proj.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isCurrent) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF2E7D32)
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${proj.scenes.size} scenes • ${proj.totalDurationSeconds}s • ${proj.bpm} BPM",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (state.allProjects.size > 1) {
                        IconButton(onClick = { viewModel.repository.deleteProject(proj.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete Project",
                                tint = Color(0xFFE57373),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewProjectDialog) {
        CreateProjectDialog(
            onDismiss = { showNewProjectDialog = false },
            onCreate = { title, desc, audience, style, duration, bpm, aspect ->
                viewModel.createProject(title, desc, audience, style, duration, bpm, aspect)
                showNewProjectDialog = false
            }
        )
    }
}

@Composable
private fun HubActionCard(
    action: StudioHubAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .clickable(onClick = onClick)
            .border(1.dp, action.color.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .testTag("hub_${action.screen.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = action.color.copy(alpha = 0.15f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            action.icon,
                            contentDescription = action.title,
                            tint = action.color,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                action.badge?.let { badgeText ->
                    Surface(
                        shape = CircleShape,
                        color = action.color.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = action.color,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = action.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = action.subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun SpecPill(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.2f)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, desc: String, audience: String, style: String, duration: Int, bpm: Int, aspect: String) -> Unit
) {
    var title by remember { mutableStateOf("New Jungle Sing-Along") }
    var desc by remember { mutableStateOf("A vibrant 3D cartoon adventure with jungle animal friends singing together.") }
    var audience by remember { mutableStateOf("Preschoolers (3-5)") }
    var style by remember { mutableStateOf("3D Cartoon Feature Film") }
    var duration by remember { mutableStateOf("110") }
    var bpm by remember { mutableStateOf("120") }
    var aspect by remember { mutableStateOf("16:9 Landscape") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Create New Studio Project 🎬",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description & Theme") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("Duration (s)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bpm,
                        onValueChange = { bpm = it },
                        label = { Text("BPM") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val dur = duration.toIntOrNull() ?: 110
                            val b = bpm.toIntOrNull() ?: 120
                            onCreate(title, desc, audience, style, dur, b, aspect)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("Create Project")
                    }
                }
            }
        }
    }
}
