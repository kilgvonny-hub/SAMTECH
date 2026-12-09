package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimalDataProvider
import com.example.model.AnimalFriend
import com.example.ui.AnimalFriendsUiState
import com.example.ui.AnimalFriendsViewModel

@Composable
fun GamesScreen(
    state: AnimalFriendsUiState,
    viewModel: AnimalFriendsViewModel,
    modifier: Modifier = Modifier
) {
    var selectedGameTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Tab selector for Mini Games
        TabRow(
            selectedTabIndex = selectedGameTab,
            containerColor = Color(0xFFE8F5E9),
            contentColor = Color(0xFF1B5E20),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, Color(0xFFA5D6A7), RoundedCornerShape(16.dp))
        ) {
            Tab(
                selected = selectedGameTab == 0,
                onClick = { selectedGameTab = 0 },
                text = {
                    Text(
                        "👂 Sound Quiz",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier.testTag("game_tab_quiz")
            )
            Tab(
                selected = selectedGameTab == 1,
                onClick = { selectedGameTab = 1 },
                text = {
                    Text(
                        "🍎 Snack Time",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier.testTag("game_tab_snack")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedGameTab) {
            0 -> SoundQuizGame(state = state, viewModel = viewModel)
            1 -> FeedingAdventureGame(state = state, viewModel = viewModel)
        }
    }
}

@Composable
private fun SoundQuizGame(
    state: AnimalFriendsUiState,
    viewModel: AnimalFriendsViewModel
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Score & Streak
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF8E1)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Score", tint = Color(0xFFFFB300), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Score: ${state.quizScore}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFE65100))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE1F5FE)
                ) {
                    Text(
                        text = "🔥 Streak: ${state.quizStreak}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF0288D1),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Who made this sound?",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1B5E20)
            )
            Text(
                text = "Listen carefully and tap the right animal friend!",
                fontSize = 13.sp,
                color = Color(0xFF558B2F),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Big Replay Sound Button
            Button(
                onClick = { viewModel.replayQuizSound() },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("quiz_replay_sound_btn")
            ) {
                Icon(Icons.Default.VolumeUp, contentDescription = "Listen to Animal Sound", modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "🔊 TAP TO LISTEN!",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3 Animal Options for Toddlers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.quizOptions.forEach { friend ->
                    QuizOptionCard(
                        friend = friend,
                        onClick = { viewModel.answerQuiz(friend) },
                        modifier = Modifier.weight(1f).testTag("quiz_option_${friend.id}")
                    )
                }
            }

            // Feedback Banner
            state.quizFeedback?.let { feedback ->
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (state.isQuizAnsweredCorrectly) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedback,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isQuizAnsweredCorrectly) Color(0xFF2E7D32) else Color(0xFFC62828),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizOptionCard(
    friend: AnimalFriend,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = friend.accentColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .clickable(onClick = onClick)
            .border(2.dp, friend.primaryColor, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .border(2.dp, friend.primaryColor, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = friend.imageRes),
                    contentDescription = friend.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${friend.emoji}\n${friend.nickname}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color(0xFF263238),
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun FeedingAdventureGame(
    state: AnimalFriendsUiState,
    viewModel: AnimalFriendsViewModel
) {
    val hungryAnimal = state.feedHungryAnimal

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Color(0xFF43A047), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Snack Time in the Jungle! 😋",
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1B5E20)
            )
            Text(
                text = "Match the yummy snack with the hungry baby animal!",
                fontSize = 13.sp,
                color = Color(0xFF558B2F),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // The Hungry Animal Avatar
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .border(4.dp, hungryAnimal.primaryColor, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = hungryAnimal.imageRes),
                    contentDescription = hungryAnimal.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${hungryAnimal.emoji} ${hungryAnimal.name} is hungry!",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )
            Text(
                text = "Favorite treat: ${hungryAnimal.favoriteFood} ${hungryAnimal.foodEmoji}",
                fontSize = 13.sp,
                color = Color(0xFFE65100),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Tap the matching treat:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF455A64)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 4 Snack Choices
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimalDataProvider.friends.forEach { friend ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.feedSnackToAnimal(friend) }
                            .border(2.dp, Color(0xFFFFB74D), RoundedCornerShape(16.dp))
                            .padding(vertical = 4.dp)
                            .testTag("feed_snack_${friend.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = friend.foodEmoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = friend.favoriteFood.split(" ").last(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF5D4037)
                            )
                        }
                    }
                }
            }

            state.feedFeedback?.let { feedback ->
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedback,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
