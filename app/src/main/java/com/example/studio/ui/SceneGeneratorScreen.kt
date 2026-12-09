package com.example.studio.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.studio.model.SceneStatus
import com.example.studio.model.StudioScene
import com.example.studio.viewmodel.StudioScreen
import com.example.studio.viewmodel.StudioUiState
import com.example.studio.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SceneGeneratorScreen(
    state: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val scenes = state.currentProject.scenes
    val activeScene = scenes.find { it.sceneNumber == state.selectedSceneNumber } ?: scenes.firstOrNull()

    var previewSceneModal by remember { mutableStateOf<StudioScene?>(null) }
    var expandedCamera by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(StudioScreen.DASHBOARD) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "AI Scene Director Studio 🎬",
                fontSize = 19.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Horizontal Scene Thumbnails Selector
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(scenes) { scene ->
                val isSelected = scene.sceneNumber == state.selectedSceneNumber
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectScene(scene.sceneNumber) },
                    label = {
                        Text(
                            text = "#${scene.sceneNumber} (${scene.durationSeconds.toInt()}s)",
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    leadingIcon = {
                        when (scene.videoStatus) {
                            SceneStatus.READY -> Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                            SceneStatus.GENERATING -> CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            SceneStatus.ERROR -> Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                            else -> Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF2E7D32),
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("scene_chip_${scene.sceneNumber}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeScene != null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Scene Header Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF2E7D32).copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Scene ${activeScene.sceneNumber}: ${activeScene.title}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = Color(0xFF1B5E20)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when (activeScene.videoStatus) {
                                        SceneStatus.READY -> Color(0xFFC8E6C9)
                                        SceneStatus.GENERATING -> Color(0xFFFFE082)
                                        SceneStatus.ERROR -> Color(0xFFFFCDD2)
                                        SceneStatus.NOT_GENERATED -> Color(0xFFECEFF1)
                                    }
                                ) {
                                    Text(
                                        text = activeScene.videoStatus.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF263238),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Timing: ${activeScene.startTimeSeconds.toInt()}s – ${activeScene.endTimeSeconds.toInt()}s (${activeScene.durationSeconds.toInt()} seconds)",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Scene Prompt & Directives Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Text("Visual Directives & Prompts 🎨", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = activeScene.textPrompt,
                                onValueChange = { newPrompt ->
                                    viewModel.updateScene(activeScene.sceneNumber, activeScene.copy(textPrompt = newPrompt))
                                },
                                label = { Text("Text Prompt (Scene Action & Action Beats)") },
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth().testTag("scene_prompt_input")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = activeScene.characterDescriptions,
                                onValueChange = { newChars ->
                                    viewModel.updateScene(activeScene.sceneNumber, activeScene.copy(characterDescriptions = newChars))
                                },
                                label = { Text("Character Cast & Outfits") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = activeScene.backgroundDescription,
                                onValueChange = { newBg ->
                                    viewModel.updateScene(activeScene.sceneNumber, activeScene.copy(backgroundDescription = newBg))
                                },
                                label = { Text("Background & Lighting Description") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = activeScene.animationInstructions,
                                onValueChange = { newAnim ->
                                    viewModel.updateScene(activeScene.sceneNumber, activeScene.copy(animationInstructions = newAnim))
                                },
                                label = { Text("Animation Instructions (120 BPM Sync)") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Camera Movement Dropdown
                            ExposedDropdownMenuBox(
                                expanded = expandedCamera,
                                onExpandedChange = { expandedCamera = !expandedCamera },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = activeScene.cameraMovement,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Camera Movement") },
                                    leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCamera) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedCamera,
                                    onDismissRequest = { expandedCamera = false }
                                ) {
                                    listOf(
                                        "Slow Zoom-In",
                                        "Panoramic Pan Left",
                                        "Wide Crane Shot",
                                        "Dynamic Orbit",
                                        "Tracking Arc Shot",
                                        "Vertical Tilt Up",
                                        "Slow Pull-Back Crane"
                                    ).forEach { cam ->
                                        DropdownMenuItem(
                                            text = { Text(cam) },
                                            onClick = {
                                                viewModel.updateScene(activeScene.sceneNumber, activeScene.copy(cameraMovement = cam))
                                                expandedCamera = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Action Buttons: Generate, Preview, Regenerate
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.generateSceneVideo(activeScene.sceneNumber) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !state.isGeneratingScene,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("generate_scene_btn")
                            ) {
                                if (state.isGeneratingScene && activeScene.videoStatus == SceneStatus.GENERATING) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generating...")
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generate Scene", fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { previewSceneModal = activeScene },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("preview_scene_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Preview Scene", fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = { viewModel.generateSceneVideo(activeScene.sceneNumber) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(44.dp).testTag("regenerate_scene_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Regenerate This Scene (Keep Project Intact)")
                        }
                    }
                }

                // Error Banner if API missing or failure
                if (activeScene.errorMessage != null || state.sceneErrorMessage != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFEBEE),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFEF5350), RoundedCornerShape(12.dp))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFC62828))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = activeScene.errorMessage ?: state.sceneErrorMessage ?: "",
                                    color = Color(0xFFC62828),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Preview Dialog
    previewSceneModal?.let { scene ->
        Dialog(onDismissRequest = { previewSceneModal = null }) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = "Scene Preview: ${scene.title}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = scene.localThumbnailRes ?: R.drawable.img_jungle_stage),
                            contentDescription = scene.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = "Camera: ${scene.cameraMovement}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Duration: ${scene.durationSeconds.toInt()} seconds", fontSize = 12.sp)
                    Text(text = scene.textPrompt, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { previewSceneModal = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close Preview")
                    }
                }
            }
        }
    }
}
