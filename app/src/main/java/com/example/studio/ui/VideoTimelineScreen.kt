package com.example.studio.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import com.example.studio.model.StudioScene
import com.example.studio.viewmodel.StudioScreen
import com.example.studio.viewmodel.StudioUiState
import com.example.studio.viewmodel.StudioViewModel

@Composable
fun VideoTimelineScreen(
    state: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val project = state.currentProject
    val playhead = state.playheadSeconds
    val totalSec = project.totalDurationSeconds.toDouble().coerceAtLeast(1.0)

    // Current scene under playhead
    val currentScene = project.scenes.find {
        playhead >= it.startTimeSeconds && playhead < it.endTimeSeconds
    } ?: project.scenes.lastOrNull()

    var showFullscreenPreview by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Navigation Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.navigateTo(StudioScreen.DASHBOARD) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Video Timeline & Beat Editor",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFE8F5E9)
            ) {
                Text(
                    text = "${project.bpm} BPM Sync",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Professional Video Preview Monitor
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E272C)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF37474F), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                // Video Screen Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            id = currentScene?.localThumbnailRes ?: R.drawable.img_jungle_stage
                        ),
                        contentDescription = "Scene Monitor Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay HUD with Timecode & Active Scene Name
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.75f),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            val mins = (playhead / 60).toInt()
                            val secs = (playhead % 60).toInt()
                            val totalMins = (totalSec / 60).toInt()
                            val totalSecs = (totalSec % 60).toInt()
                            Text(
                                text = String.format("%02d:%02d / %02d:%02d", mins, secs, totalMins, totalSecs),
                                color = Color(0xFF00E676),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        IconButton(
                            onClick = { showFullscreenPreview = true },
                            modifier = Modifier.align(Alignment.TopEnd).size(32.dp)
                        ) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Fullscreen", tint = Color.White)
                        }

                        if (currentScene != null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.75f),
                                modifier = Modifier.align(Alignment.BottomStart)
                            ) {
                                Text(
                                    text = "Scene ${currentScene.sceneNumber}: ${currentScene.title}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Transport Controls Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.seekTimelineTo(0.0) }) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Start", tint = Color.White)
                        }

                        IconButton(onClick = { viewModel.toggleTimelinePlayback() }) {
                            Icon(
                                imageVector = if (state.isPlayingTimeline) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        IconButton(onClick = { viewModel.stopTimelinePlayback(); viewModel.seekTimelineTo(0.0) }) {
                            Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Color.White)
                        }

                        IconButton(onClick = { viewModel.seekTimelineTo(totalSec) }) {
                            Icon(Icons.Default.SkipNext, contentDescription = "End", tint = Color.White)
                        }
                    }

                    // Beat align quick button
                    OutlinedButton(
                        onClick = { viewModel.alignScenesToBpm() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("snap_to_beat_btn")
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color(0xFF69F0AE), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Align to 120 BPM", color = Color(0xFF69F0AE), fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Multi-Track Timeline Header & Zoom Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🎞️ Multi-Track Arrangement",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Zoom: ${String.format("%.1fx", state.timelineZoom)}", fontSize = 11.sp)
                IconButton(onClick = { viewModel.setTimelineZoom((state.timelineZoom - 0.25f).coerceAtLeast(0.5f)) }) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { viewModel.setTimelineZoom((state.timelineZoom + 0.25f).coerceAtMost(2.5f)) }) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", modifier = Modifier.size(18.dp))
                }
            }
        }

        // Playhead Scrubber Slider
        Slider(
            value = playhead.toFloat(),
            onValueChange = { viewModel.seekTimelineTo(it.toDouble()) },
            valueRange = 0f..totalSec.toFloat(),
            modifier = Modifier.fillMaxWidth().testTag("timeline_playhead_slider")
        )

        // Visual Multi-Track Canvas Box
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF263238)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                // Track 1: Video Track
                Text(
                    text = "🎥 VIDEO TRACK (7 Scenes)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF81D4FA)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    project.scenes.forEachIndexed { index, scene ->
                        val isCurrent = currentScene?.sceneNumber == scene.sceneNumber
                        val baseWidth = (scene.durationSeconds * 6.5 * state.timelineZoom).dp.coerceAtLeast(80.dp)

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCurrent) Color(0xFF2E7D32) else Color(0xFF37474F),
                            modifier = Modifier
                                .width(baseWidth)
                                .height(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) Color(0xFFFFB300) else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    viewModel.seekTimelineTo(scene.startTimeSeconds)
                                    viewModel.selectScene(scene.sceneNumber)
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "#${scene.sceneNumber} ${scene.title.split("–").first()}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${scene.durationSeconds.toInt()}s [${scene.cameraMovement.split(" ").first()}]",
                                    color = Color(0xFFFFE082),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Track 2: Audio Track & Beat Markers
                Text(
                    text = "🎵 AUDIO TRACK (${project.audioTrack.title})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFCA28)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF455A64),
                    modifier = Modifier.fillMaxWidth().height(36.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Waveform: 120 BPM Master Beat", color = Color(0xFFB0BEC5), fontSize = 11.sp)
                        Text(text = "Vol: ${(project.audioTrack.volume * 100).toInt()}%", color = Color(0xFFFFE082), fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Track 3: SFX & Sound Effects Cues Track
                Text(
                    text = "🔔 SFX & ANIMAL CUES TRACK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF8A80)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    project.audioTrack.sfxCues.forEach { cue ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFD32F2F).copy(alpha = 0.8f),
                            modifier = Modifier
                                .clickable {
                                    viewModel.soundEngine.playAnimalSound(
                                        when (cue.soundType) {
                                            "LION_ROAR" -> com.example.model.AnimalSoundType.LION
                                            "ELEPHANT_TRUMPET" -> com.example.model.AnimalSoundType.ELEPHANT
                                            "MONKEY_CHATTER" -> com.example.model.AnimalSoundType.MONKEY
                                            "GIRAFFE_HUM" -> com.example.model.AnimalSoundType.GIRAFFE
                                            else -> com.example.model.AnimalSoundType.ALL_CHORUS
                                        }
                                    )
                                }
                        ) {
                            Text(
                                text = "${cue.emoji} ${cue.name} (${cue.timestampSeconds.toInt()}s)",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Scene Order & Duration Trimming Quick Panel
        if (currentScene != null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Edit Selected Scene: #${currentScene.sceneNumber} (${currentScene.title})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Duration: ${currentScene.durationSeconds.toInt()} seconds",
                            fontSize = 12.sp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val newDur = (currentScene.durationSeconds - 2.0).coerceAtLeast(4.0)
                                    viewModel.updateScene(currentScene.sceneNumber, currentScene.copy(durationSeconds = newDur))
                                    viewModel.alignScenesToBpm()
                                }
                            ) {
                                Text("-2s")
                            }

                            Button(
                                onClick = {
                                    val newDur = currentScene.durationSeconds + 2.0
                                    viewModel.updateScene(currentScene.sceneNumber, currentScene.copy(durationSeconds = newDur))
                                    viewModel.alignScenesToBpm()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Text("+2s")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFullscreenPreview) {
        Dialog(onDismissRequest = { showFullscreenPreview = false }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = currentScene?.localThumbnailRes ?: R.drawable.img_jungle_stage),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = currentScene?.title ?: "", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { showFullscreenPreview = false }) {
                        Text("Exit Fullscreen")
                    }
                }
            }
        }
    }
}
