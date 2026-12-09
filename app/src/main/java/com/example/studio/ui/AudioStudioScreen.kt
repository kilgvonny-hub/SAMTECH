package com.example.studio.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.viewmodel.StudioScreen
import com.example.studio.viewmodel.StudioUiState
import com.example.studio.viewmodel.StudioViewModel

@Composable
fun AudioStudioScreen(
    state: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val project = state.currentProject
    val audio = project.audioTrack

    var masterVol by remember { mutableFloatStateOf(audio.volume) }
    var fadeInSec by remember { mutableFloatStateOf(audio.fadeInSeconds) }
    var fadeOutSec by remember { mutableFloatStateOf(audio.fadeOutSeconds) }
    var trimStart by remember { mutableFloatStateOf(audio.trimStartSeconds) }
    var bpmInput by remember { mutableFloatStateOf(project.bpm.toFloat()) }

    // Native file picker for picking real MP3 / WAV files
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val updated = project.copy(
                audioTrack = audio.copy(
                    title = "Imported Audio Track",
                    trackType = "Custom Upload",
                    fileUri = uri.toString()
                )
            )
            viewModel.repository.updateCurrentProject(updated)
            viewModel.soundEngine.playSparkle()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Navigation Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(StudioScreen.DASHBOARD) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Music & Audio Studio 🎵",
                fontSize = 19.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Background Music Track Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().border(2.dp, Color(0xFFE65100).copy(alpha = 0.4f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = audio.title,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color(0xFFE65100)
                        )
                        Text(
                            text = "Format: MP3/WAV • ${audio.trackType}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { viewModel.soundEngine.playSparkle() },
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Preview Audio", tint = Color(0xFFE65100), modifier = Modifier.size(28.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { filePickerLauncher.launch("audio/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("upload_audio_btn")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Upload Music (MP3/WAV)", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            val resetTrack = audio.copy(
                                title = "Jungle Animal Friends (120 BPM Master)",
                                trackType = "Original Nursery Rhyme",
                                fileUri = null
                            )
                            viewModel.repository.updateCurrentProject(project.copy(audioTrack = resetTrack))
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset Theme", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Sound Controls Card (Volume, Trimming, Fade)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Mixing, Trimming & Fades 🎚️",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Volume Slider
                Text(text = "Master Audio Volume: ${(masterVol * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Slider(
                    value = masterVol,
                    onValueChange = {
                        masterVol = it
                        viewModel.updateAudioVolume(it)
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.fillMaxWidth().testTag("audio_volume_slider")
                )

                // BPM Setting
                Text(text = "Tempo / BPM: ${bpmInput.toInt()} BPM", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Slider(
                    value = bpmInput,
                    onValueChange = {
                        bpmInput = it
                        viewModel.updateBpm(it.toInt())
                    },
                    valueRange = 80f..160f,
                    modifier = Modifier.fillMaxWidth()
                )

                // Fade-In & Fade-Out
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Fade-In: ${String.format("%.1fs", fadeInSec)}", fontSize = 12.sp)
                        Slider(
                            value = fadeInSec,
                            onValueChange = {
                                fadeInSec = it
                                val updated = project.copy(audioTrack = audio.copy(fadeInSeconds = it))
                                viewModel.repository.updateCurrentProject(updated)
                            },
                            valueRange = 0f..3f
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Fade-Out: ${String.format("%.1fs", fadeOutSec)}", fontSize = 12.sp)
                        Slider(
                            value = fadeOutSec,
                            onValueChange = {
                                fadeOutSec = it
                                val updated = project.copy(audioTrack = audio.copy(fadeOutSeconds = it))
                                viewModel.repository.updateCurrentProject(updated)
                            },
                            valueRange = 0f..5f
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Sound Effects (SFX) Library & Scene Sync
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Insert Jungle SFX & Animal Cues 🦁🎺🥁",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Tap to preview and sync into the timeline at playhead (${state.playheadSeconds.toInt()}s):",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SfxButton("🦁 Roar", "LION_ROAR") {
                        viewModel.soundEngine.playLionRoar()
                        viewModel.addSfxCue("Baby Lion Roar", "🦁", state.playheadSeconds, "LION_ROAR")
                    }
                    SfxButton("🐘 Trumpet", "ELEPHANT_TRUMPET") {
                        viewModel.soundEngine.playElephantTrumpet()
                        viewModel.addSfxCue("Elephant Trumpet", "🐘", state.playheadSeconds, "ELEPHANT_TRUMPET")
                    }
                    SfxButton("🐵 Chatter", "MONKEY_CHATTER") {
                        viewModel.soundEngine.playMonkeyChatter()
                        viewModel.addSfxCue("Monkey Chatter", "🐵", state.playheadSeconds, "MONKEY_CHATTER")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SfxButton("🦒 Hum", "GIRAFFE_HUM") {
                        viewModel.soundEngine.playGiraffeHum()
                        viewModel.addSfxCue("Giraffe Hum", "🦒", state.playheadSeconds, "GIRAFFE_HUM")
                    }
                    SfxButton("🥁 Drum", "DRUM_BOOM") {
                        viewModel.soundEngine.playDrum()
                        viewModel.addSfxCue("Safari Drum", "🥁", state.playheadSeconds, "DRUM_BOOM")
                    }
                    SfxButton("👏 Clap", "CLAP") {
                        viewModel.soundEngine.playClap()
                        viewModel.addSfxCue("Hand Clap", "👏", state.playheadSeconds, "CLAP")
                    }
                }
            }
        }
    }
}

@Composable
private fun SfxButton(
    title: String,
    type: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFF3E0),
        modifier = Modifier
            .clickable(onClick = onClick)
            .border(1.dp, Color(0xFFFFB74D), RoundedCornerShape(12.dp))
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE65100),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
