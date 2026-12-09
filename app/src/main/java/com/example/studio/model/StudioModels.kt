package com.example.studio.model

data class Project(
    val id: String,
    val title: String,
    val description: String,
    val targetAudience: String = "Preschoolers (3-5)",
    val animationStyle: String = "3D Cartoon Feature Film",
    val language: String = "English",
    val totalDurationSeconds: Int = 110,
    val bpm: Int = 120,
    val aspectRatio: String = "16:9 Landscape",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val scenes: List<StudioScene> = emptyList(),
    val audioTrack: StudioAudioTrack = StudioAudioTrack(),
    val selectedCharacterIds: List<String> = listOf("lion", "elephant", "monkey", "giraffe"),
    val isExported: Boolean = false,
    val exportedFilePath: String? = null
)

data class StudioScene(
    val sceneNumber: Int,
    val title: String,
    val startTimeSeconds: Double,
    val endTimeSeconds: Double,
    val durationSeconds: Double,
    val textPrompt: String,
    val characterDescriptions: String,
    val backgroundDescription: String,
    val animationInstructions: String,
    val cameraMovement: String = "Slow Zoom-In",
    val transitionType: String = "Cross Dissolve",
    val videoStatus: SceneStatus = SceneStatus.NOT_GENERATED,
    val videoUrl: String? = null,
    val localThumbnailRes: Int? = null,
    val errorMessage: String? = null
)

enum class SceneStatus {
    NOT_GENERATED,
    GENERATING,
    READY,
    ERROR
}

data class CharacterProfile(
    val id: String,
    val name: String,
    val nickname: String,
    val role: String,
    val emoji: String,
    val imageRes: Int,
    val furColor: String,
    val facialFeatures: String,
    val bodyProportions: String,
    val clothingAccessories: String,
    val animationStyle: String = "Vibrant 3D cartoon, soft subsurface scattering, huge expressive eyes",
    val favoriteInstrument: String,
    val signatureMove: String
)

data class StudioAudioTrack(
    val id: String = "track_theme",
    val title: String = "Animal Friends Jungle Rhyme (120 BPM)",
    val trackType: String = "Original Soundtrack",
    val fileUri: String? = null,
    val bpm: Int = 120,
    val volume: Float = 0.85f,
    val fadeInSeconds: Float = 1.0f,
    val fadeOutSeconds: Float = 2.0f,
    val trimStartSeconds: Float = 0.0f,
    val sfxCues: List<AudioSfxCue> = emptyList()
)

data class AudioSfxCue(
    val id: String,
    val name: String,
    val emoji: String,
    val timestampSeconds: Double,
    val soundType: String
)

data class StoryGenerationParams(
    val title: String = "Jungle Sing-Along Adventure",
    val description: String = "A sunny musical adventure where animal friends teach toddlers about friendship, rhythm, and dancing.",
    val language: String = "English",
    val videoDurationSeconds: Int = 110,
    val animationStyle: String = "3D Cartoon Feature Film",
    val numberOfCharacters: Int = 4,
    val targetAudience: String = "Preschoolers (3-5)"
)

data class GeneratedStory(
    val title: String,
    val introduction: String,
    val characterScenes: List<String>,
    val musicalChorus: String,
    val groupDancing: String,
    val grandFinale: String,
    val outro: String
)
