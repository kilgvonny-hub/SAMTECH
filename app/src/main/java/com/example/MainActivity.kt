package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicVideo
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studio.ui.AudioStudioScreen
import com.example.studio.ui.CharacterStudioScreen
import com.example.studio.ui.ExportCenterScreen
import com.example.studio.ui.ProjectSettingsScreen
import com.example.studio.ui.SceneGeneratorScreen
import com.example.studio.ui.StoryGeneratorScreen
import com.example.studio.ui.StudioDashboardScreen
import com.example.studio.ui.VideoGeneratorScreen
import com.example.studio.ui.VideoTimelineScreen
import com.example.studio.viewmodel.StudioScreen
import com.example.studio.viewmodel.StudioViewModel
import com.example.ui.AnimalFriendsUiState
import com.example.ui.AnimalFriendsViewModel
import com.example.ui.components.ConfettiEffect
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.JungleBandScreen
import com.example.ui.screens.MeetFriendsScreen
import com.example.ui.screens.NurseryRhymeScreen
import com.example.ui.theme.AnimalFriendsTheme

class MainActivity : ComponentActivity() {

    private val kidViewModel: AnimalFriendsViewModel by viewModels()
    private val studioViewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AnimalFriendsTheme {
                val kidState by kidViewModel.uiState.collectAsStateWithLifecycle()
                val studioState by studioViewModel.uiState.collectAsStateWithLifecycle()

                // Toddler Lock: Prevents accidental back button exit when child is playing
                BackHandler(enabled = kidState.isToddlerLock) {
                    // Lock active
                }

                if (studioState.isStudioMode) {
                    StudioRootApp(
                        state = studioState,
                        viewModel = studioViewModel
                    )
                } else {
                    KidsPlayroomApp(
                        state = kidState,
                        viewModel = kidViewModel,
                        onSwitchToStudio = { studioViewModel.toggleAppMode() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioRootApp(
    state: com.example.studio.viewmodel.StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFB300),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🦁", fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Jungle Sing-Along Studio",
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            color = Color(0xFF1B5E20)
                        )
                    }
                },
                actions = {
                    // Switch to Toddler Sing-Along Playroom
                    Button(
                        onClick = { viewModel.toggleAppMode() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF8F00)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 8.dp).testTag("topbar_switch_to_playroom")
                    ) {
                        Text("👶 Playroom", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFFCFDF6)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF1F8E9),
                tonalElevation = 6.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .border(
                        1.dp,
                        Color(0xFFC8E6C9),
                        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
            ) {
                val navItems = listOf(
                    Triple(StudioScreen.DASHBOARD, "Dashboard", Icons.Default.Dashboard),
                    Triple(StudioScreen.STORY_GENERATOR, "Story", Icons.Default.AutoAwesome),
                    Triple(StudioScreen.SCENE_GENERATOR, "Scenes", Icons.Default.Movie),
                    Triple(StudioScreen.TIMELINE_EDITOR, "Timeline", Icons.Default.MusicVideo),
                    Triple(StudioScreen.EXPORT_CENTER, "Export", Icons.Default.Celebration)
                )

                navItems.forEach { (screen, label, icon) ->
                    val isSelected = state.currentScreen == screen
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.navigateTo(screen) },
                        icon = {
                            Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
                        },
                        label = {
                            Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, fontSize = 11.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1B5E20),
                            selectedTextColor = Color(0xFF1B5E20),
                            indicatorColor = Color(0xFFFFE082),
                            unselectedIconColor = Color(0xFF558B2F),
                            unselectedTextColor = Color(0xFF558B2F)
                        ),
                        modifier = Modifier.testTag("studio_nav_${screen.name.lowercase()}")
                    )
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.currentScreen) {
                StudioScreen.DASHBOARD -> StudioDashboardScreen(state = state, viewModel = viewModel)
                StudioScreen.STORY_GENERATOR -> StoryGeneratorScreen(state = state, viewModel = viewModel)
                StudioScreen.SCENE_GENERATOR -> SceneGeneratorScreen(state = state, viewModel = viewModel)
                StudioScreen.CHARACTER_STUDIO -> CharacterStudioScreen(state = state, viewModel = viewModel)
                StudioScreen.TIMELINE_EDITOR -> VideoTimelineScreen(state = state, viewModel = viewModel)
                StudioScreen.AUDIO_STUDIO -> AudioStudioScreen(state = state, viewModel = viewModel)
                StudioScreen.VIDEO_GENERATOR -> VideoGeneratorScreen(state = state, viewModel = viewModel)
                StudioScreen.EXPORT_CENTER -> ExportCenterScreen(state = state, viewModel = viewModel)
                StudioScreen.PROJECT_SETTINGS -> ProjectSettingsScreen(state = state, viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KidsPlayroomApp(
    state: AnimalFriendsUiState,
    viewModel: AnimalFriendsViewModel,
    onSwitchToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFB300),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🦁", fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Animal Friends",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color(0xFF1B5E20)
                        )
                    }
                },
                actions = {
                    // Studio Mode Button
                    OutlinedButton(
                        onClick = onSwitchToStudio,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.padding(end = 4.dp).testTag("switch_to_studio_mode_btn")
                    ) {
                        Text("🎬 Studio", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    }

                    // Toddler Lock Toggle button
                    IconButton(
                        onClick = { viewModel.toggleToddlerLock() },
                        modifier = Modifier.testTag("toddler_lock_btn")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (state.isToddlerLock) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isToddlerLock) Icons.Default.Lock else Icons.Default.LockOpen,
                                    contentDescription = if (state.isToddlerLock) "Toddler Lock Active" else "Toddler Lock Inactive",
                                    tint = if (state.isToddlerLock) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFFCFDF6)
                )
            )
        },
        bottomBar = {
            if (!state.isToddlerLock) {
                NavigationBar(
                    containerColor = Color(0xFFF1F8E9),
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                        .border(
                            1.dp,
                            Color(0xFFC8E6C9),
                            RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        )
                ) {
                    val items = listOf(
                        Triple(0, "Rhyme", Icons.Default.MusicVideo),
                        Triple(1, "Friends", Icons.Default.Pets),
                        Triple(2, "Band", Icons.Default.Piano),
                        Triple(3, "Games", Icons.Default.Celebration)
                    )

                    items.forEach { (index, label, icon) ->
                        val isSelected = state.currentTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(index) },
                            icon = {
                                Icon(
                                    icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = {
                                Text(
                                    label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF1B5E20),
                                selectedTextColor = Color(0xFF1B5E20),
                                indicatorColor = Color(0xFFFFE082),
                                unselectedIconColor = Color(0xFF558B2F),
                                unselectedTextColor = Color(0xFF558B2F)
                            ),
                            modifier = Modifier.testTag("nav_tab_$index")
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.currentTab) {
                0 -> NurseryRhymeScreen(state = state, viewModel = viewModel)
                1 -> MeetFriendsScreen(state = state, viewModel = viewModel)
                2 -> JungleBandScreen(state = state, viewModel = viewModel)
                3 -> GamesScreen(state = state, viewModel = viewModel)
            }

            // Confetti celebration particles when clapping, liking, or solving quiz
            ConfettiEffect(trigger = state.confettiTrigger)
        }
    }
}
