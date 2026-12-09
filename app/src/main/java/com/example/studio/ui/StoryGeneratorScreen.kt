package com.example.studio.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.studio.model.GeneratedStory
import com.example.studio.model.StoryGenerationParams
import com.example.studio.viewmodel.StudioScreen
import com.example.studio.viewmodel.StudioUiState
import com.example.studio.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryGeneratorScreen(
    state: StudioUiState,
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(state.storyParams.title) }
    var description by remember { mutableStateOf(state.storyParams.description) }
    var language by remember { mutableStateOf(state.storyParams.language) }
    var style by remember { mutableStateOf(state.storyParams.animationStyle) }
    var audience by remember { mutableStateOf(state.storyParams.targetAudience) }
    var charCount by remember { mutableIntStateOf(state.storyParams.numberOfCharacters) }
    var durationSec by remember { mutableIntStateOf(state.storyParams.videoDurationSeconds) }

    var expandedStyle by remember { mutableStateOf(false) }
    var expandedAudience by remember { mutableStateOf(false) }
    var expandedLang by remember { mutableStateOf(false) }

    // Editable generated story fields
    var editableStory by remember(state.generatedStory) { mutableStateOf(state.generatedStory) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(StudioScreen.DASHBOARD) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back to Dashboard")
            }
            Text(
                text = "AI Story & Verse Generator",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Form Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF6A1B9A).copy(alpha = 0.3f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    text = "Story Directives & Parameters 📝",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF6A1B9A)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Story / Nursery Rhyme Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("story_title_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Story Premise / Nursery Rhyme Theme") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("story_desc_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Language & Audience Selectors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = expandedLang,
                        onExpandedChange = { expandedLang = !expandedLang },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = language,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Language") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLang) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedLang,
                            onDismissRequest = { expandedLang = false }
                        ) {
                            listOf("English", "Spanish", "French", "German", "Japanese").forEach { l ->
                                DropdownMenuItem(
                                    text = { Text(l) },
                                    onClick = { language = l; expandedLang = false }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = expandedAudience,
                        onExpandedChange = { expandedAudience = !expandedAudience },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = audience,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Audience") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAudience) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedAudience,
                            onDismissRequest = { expandedAudience = false }
                        ) {
                            listOf("Toddlers (1-3)", "Preschoolers (3-5)", "Kids (6+)").forEach { a ->
                                DropdownMenuItem(
                                    text = { Text(a) },
                                    onClick = { audience = a; expandedAudience = false }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Animation Style
                ExposedDropdownMenuBox(
                    expanded = expandedStyle,
                    onExpandedChange = { expandedStyle = !expandedStyle },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = style,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Animation Style") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStyle) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedStyle,
                        onDismissRequest = { expandedStyle = false }
                    ) {
                        listOf(
                            "3D Cartoon Feature Film",
                            "Pixar-Style Toy Render",
                            "Playful Claymation",
                            "Vibrant Low-Poly"
                        ).forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s) },
                                onClick = { style = s; expandedStyle = false }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Number of Animal Characters: $charCount",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = charCount.toFloat(),
                    onValueChange = { charCount = it.toInt() },
                    valueRange = 2f..6f,
                    steps = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Total Video Duration: ${durationSec}s",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = durationSec.toFloat(),
                    onValueChange = { durationSec = it.toInt() },
                    valueRange = 30f..180f,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val params = StoryGenerationParams(
                            title = title,
                            description = description,
                            language = language,
                            videoDurationSeconds = durationSec,
                            animationStyle = style,
                            numberOfCharacters = charCount,
                            targetAudience = audience
                        )
                        viewModel.updateStoryParams(params)
                        viewModel.generateStory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A)),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !state.isGeneratingStory,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("generate_story_btn")
                ) {
                    if (state.isGeneratingStory) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Composing Nursery Rhyme Story...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Original Story", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        // Generated Story Results & Editing
        editableStory?.let { story ->
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFAB47BC), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✨ Generated Story Output",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF4A148C)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFBA68C8)
                        ) {
                            Text(
                                text = "Editable",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    StorySectionCard(
                        title = "1. Introduction Setting",
                        content = story.introduction,
                        onContentChange = { editableStory = story.copy(introduction = it) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "2. Character Solo Verses:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF4A148C)
                    )
                    story.characterScenes.forEachIndexed { idx, charText ->
                        StorySectionCard(
                            title = "Character ${idx + 1}",
                            content = charText,
                            onContentChange = { newText ->
                                val list = story.characterScenes.toMutableList()
                                list[idx] = newText
                                editableStory = story.copy(characterScenes = list)
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    StorySectionCard(
                        title = "3. Musical Chorus",
                        content = story.musicalChorus,
                        onContentChange = { editableStory = story.copy(musicalChorus = it) }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    StorySectionCard(
                        title = "4. Group Dancing Breakdown",
                        content = story.groupDancing,
                        onContentChange = { editableStory = story.copy(groupDancing = it) }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    StorySectionCard(
                        title = "5. Grand Finale",
                        content = story.grandFinale,
                        onContentChange = { editableStory = story.copy(grandFinale = it) }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    StorySectionCard(
                        title = "6. Outro & Call-to-Action",
                        content = story.outro,
                        onContentChange = { editableStory = story.copy(outro = it) }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            viewModel.applyStoryToProject(editableStory ?: story)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("apply_story_to_project_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Apply Story & Generate Project Scenes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StorySectionCard(
    title: String,
    content: String,
    onContentChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFCE93D8), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A)
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp)
            )
        }
    }
}
