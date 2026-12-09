package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AnimalDataProvider
import com.example.ui.AnimalFriendsUiState
import com.example.ui.AnimalFriendsViewModel

@Composable
fun NurseryRhymeScreen(
    state: AnimalFriendsUiState,
    viewModel: AnimalFriendsViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentVerse = AnimalDataProvider.nurseryVerses[state.currentVerseIndex]

    val infiniteTransition = rememberInfiniteTransition(label = "music_bounce")
    val bounceScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // 3D Cartoon Stage Hero Visual
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(3.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_jungle_stage),
                contentDescription = "Animal Friends Musical Jungle Stage",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .scale(if (state.isPlayingRhyme) bounceScale else 1f),
                contentScale = ContentScale.Crop
            )

            // Overlay gradient for titles
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)),
                            startY = 100f
                        )
                    )
            )

            // Current verse badge & musical status
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${currentVerse.animalEmoji} ${currentVerse.title}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentVerse.subtitle,
                        color = Color(0xFFFFE082),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (state.isPlayingRhyme) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFF5722),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "🎶 PLAYING",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Verse Selection Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(AnimalDataProvider.nurseryVerses) { index, verse ->
                val isSelected = state.currentVerseIndex == index
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setVerseIndex(index) },
                    label = {
                        Text(
                            text = "${verse.animalEmoji} ${verse.title}",
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFFFB300),
                        selectedLabelColor = Color(0xFF3E2723)
                    ),
                    modifier = Modifier.testTag("verse_chip_$index")
                )
            }
        }

        // Karaoke Style Lyrics Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFF8E1)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .border(2.dp, Color(0xFFFFE082), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🎵 SING ALONG 🎵",
                    color = Color(0xFFE65100),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                currentVerse.lyrics.forEachIndexed { lineIdx, lineText ->
                    val isHighlighted = state.isPlayingRhyme && state.activeLyricLineIndex == lineIdx
                    val textColor by animateColorAsState(
                        targetValue = if (isHighlighted) Color(0xFFD84315) else Color(0xFF37474F),
                        label = "lyric_color"
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isHighlighted) Color(0xFFFFE0B2) else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = lineText,
                            color = textColor,
                            fontSize = if (isHighlighted) 17.sp else 15.sp,
                            fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp, horizontal = 8.dp)
                                .scale(if (isHighlighted) 1.03f else 1f)
                        )
                    }
                }
            }
        }

        // Rhyme Music Controls
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Playback row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(
                        onClick = {
                            val prev = (state.currentVerseIndex - 1 + AnimalDataProvider.nurseryVerses.size) %
                                    AnimalDataProvider.nurseryVerses.size
                            viewModel.setVerseIndex(prev)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("prev_verse_button")
                    ) {
                        Icon(
                            Icons.Default.SkipPrevious,
                            contentDescription = "Previous Verse",
                            modifier = Modifier.size(32.dp),
                            tint = Color(0xFF2E7D32)
                        )
                    }

                    // Main Play/Pause Button
                    Button(
                        onClick = { viewModel.toggleRhymePlayback() },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isPlayingRhyme) Color(0xFFFF5722) else Color(0xFF2E7D32)
                        ),
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("play_pause_rhyme_button")
                    ) {
                        Icon(
                            imageVector = if (state.isPlayingRhyme) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (state.isPlayingRhyme) "Pause Nursery Rhyme" else "Play Nursery Rhyme",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val next = (state.currentVerseIndex + 1) % AnimalDataProvider.nurseryVerses.size
                            viewModel.setVerseIndex(next)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("next_verse_button")
                    ) {
                        Icon(
                            Icons.Default.SkipNext,
                            contentDescription = "Next Verse",
                            modifier = Modifier.size(32.dp),
                            tint = Color(0xFF2E7D32)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tempo and Auto-Play options
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Speed,
                            contentDescription = "Tempo Speed",
                            tint = Color(0xFF558B2F),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tempo:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TempoChip(
                            label = "🐢 Lullaby",
                            multiplier = 0.75f,
                            current = state.tempoMultiplier,
                            onSelect = { viewModel.setTempo(0.75f) }
                        )
                        TempoChip(
                            label = "🎵 Normal",
                            multiplier = 1.0f,
                            current = state.tempoMultiplier,
                            onSelect = { viewModel.setTempo(1.0f) }
                        )
                        TempoChip(
                            label = "⚡ Dance!",
                            multiplier = 1.35f,
                            current = state.tempoMultiplier,
                            onSelect = { viewModel.setTempo(1.35f) }
                        )
                    }
                }
            }
        }

        // Fun Toddler Interaction & Engagement Row (Clap, Like, Share, Subscribe)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .border(2.dp, Color(0xFFA5D6A7), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Giant Clap Button for Toddlers
                Button(
                    onClick = { viewModel.clapHands() },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("clap_hands_button")
                ) {
                    Text(
                        text = "👏 CLAP HANDS! (${state.totalClaps})",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // YouTube-style Engagement Buttons (Like, Share, Subscribe)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Like Button
                    Button(
                        onClick = { viewModel.toggleLike() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isLiked) Color(0xFFFF1744) else Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("like_rhyme_button")
                    ) {
                        Icon(
                            imageVector = if (state.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like Rhyme",
                            tint = if (state.isLiked) Color.White else Color(0xFFFF1744),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${state.likeCount}",
                            color = if (state.isLiked) Color.White else Color(0xFF263238),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    // Subscribe Button
                    Button(
                        onClick = { viewModel.toggleSubscribe() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isSubscribed) Color(0xFF455A64) else Color(0xFFD32F2F)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("subscribe_button")
                    ) {
                        Icon(
                            imageVector = if (state.isSubscribed) Icons.Default.Notifications else Icons.Outlined.Notifications,
                            contentDescription = "Subscribe to Animal Friends",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (state.isSubscribed) "SUBSCRIBED ✨" else "SUBSCRIBE",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    // Share Button
                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    "Magical Animal Friends Nursery Rhyme! 🦁🐘🐵🦒"
                                )
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "🎵 Sing, dance, and learn with Baby Lion, Elephant, Monkey & Giraffe in the Animal Friends musical nursery rhyme adventure! #AnimalSongs #NurseryRhymes"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Animal Friends Song"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("share_rhyme_button")
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share Rhyme",
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "SHARE",
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TempoChip(
    label: String,
    multiplier: Float,
    current: Float,
    onSelect: () -> Unit
) {
    val isSelected = (current == multiplier)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFF2E7D32) else Color(0xFFECEFF1),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onSelect)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Color(0xFF37474F),
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}
