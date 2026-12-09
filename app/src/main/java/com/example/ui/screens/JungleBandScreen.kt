package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimalDataProvider
import com.example.model.MusicalNote
import com.example.ui.AnimalFriendsUiState
import com.example.ui.AnimalFriendsViewModel

@Composable
fun JungleBandScreen(
    state: AnimalFriendsUiState,
    viewModel: AnimalFriendsViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Band Header
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFFFF3E0),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .border(2.dp, Color(0xFFFFB74D), RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🎵", fontSize = 32.sp, modifier = Modifier.padding(end = 12.dp))
                Column {
                    Text(
                        text = "Animal Friends Jungle Band!",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100)
                    )
                    Text(
                        text = "Play colorful xylophone keys and rhythm drums!",
                        fontSize = 12.sp,
                        color = Color(0xFFF57C00)
                    )
                }
            }
        }

        // Active Note Display
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Playing Note:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = state.lastPlayedSolfege ?: "Tap a key! 🎶",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1B5E20)
                )
            }
        }

        // Rainbow Xylophone Keys
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFD7CCC8)), // Wooden frame
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .border(3.dp, Color(0xFF8D6E63), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🌈 MAGIC JUNGLE XYLOPHONE",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF4E342E),
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // 8 Xylophone Bars side-by-side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimalDataProvider.notes.forEachIndexed { index, note ->
                        // Bars slightly change height from low C to high C
                        val barHeight = (175 - index * 8).dp

                        XylophoneKey(
                            note = note,
                            barHeight = barHeight,
                            onClick = { viewModel.playXylophoneKey(note) },
                            modifier = Modifier.testTag("xylo_key_${note.id}")
                        )
                    }
                }
            }
        }

        // Jungle Percussion Pads
        Text(
            text = "🥁 Jungle Rhythm Pads",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PercussionPad(
                emoji = "🥁",
                title = "Drum",
                color = Color(0xFFFF7043),
                onClick = { viewModel.playDrumPad() },
                modifier = Modifier.weight(1f).testTag("drum_pad")
            )
            PercussionPad(
                emoji = "🥥",
                title = "Shaker",
                color = Color(0xFF8D6E63),
                onClick = { viewModel.playShakerPad() },
                modifier = Modifier.weight(1f).testTag("shaker_pad")
            )
            PercussionPad(
                emoji = "👏",
                title = "Clap",
                color = Color(0xFFFFB300),
                onClick = { viewModel.playClapPad() },
                modifier = Modifier.weight(1f).testTag("clap_pad")
            )
            PercussionPad(
                emoji = "🎺",
                title = "Horn",
                color = Color(0xFF29B6F6),
                onClick = { viewModel.playHornPad() },
                modifier = Modifier.weight(1f).testTag("horn_pad")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Record & Play Melody Studio
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Little Composer Studio 🎼",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (state.isRecording) "🔴 Recording... Tap xylophone keys!" else "Record your own musical tune!",
                    fontSize = 12.sp,
                    color = if (state.isRecording) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.toggleRecording() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isRecording) Color(0xFFD32F2F) else Color(0xFF388E3C)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("record_melody_btn")
                    ) {
                        Icon(
                            imageVector = if (state.isRecording) Icons.Default.Stop else Icons.Default.FiberManualRecord,
                            contentDescription = "Record",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (state.isRecording) "Stop" else "Record")
                    }

                    Button(
                        onClick = { viewModel.playRecordedMelody() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("play_melody_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play Recorded Tune", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Play (${state.recordedNotes.size})")
                    }
                }
            }
        }
    }
}

@Composable
private fun XylophoneKey(
    note: MusicalNote,
    barHeight: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(80),
        finishedListener = { isPressed = false },
        label = "key_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .scale(scale)
            .clickable {
                isPressed = true
                onClick()
            }
            .padding(horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(barHeight)
                .clip(RoundedCornerShape(8.dp))
                .background(note.color)
                .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp)
            ) {
                // Top Screw head decoration
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = note.animalEmoji,
                        fontSize = 14.sp
                    )
                    Text(
                        text = note.solfege,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Bottom Screw head
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                )
            }
        }
    }
}

@Composable
private fun PercussionPad(
    emoji: String,
    title: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = tween(90),
        finishedListener = { isPressed = false },
        label = "pad_scale"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .scale(scale)
            .clickable {
                isPressed = true
                onClick()
            }
            .height(80.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 26.sp)
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
