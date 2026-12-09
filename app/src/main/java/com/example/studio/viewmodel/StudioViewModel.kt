package com.example.studio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sound.SoundEngine
import com.example.studio.data.DefaultProjectProvider
import com.example.studio.data.ProjectRepository
import com.example.studio.model.AudioSfxCue
import com.example.studio.model.GeneratedStory
import com.example.studio.model.Project
import com.example.studio.model.SceneStatus
import com.example.studio.model.StoryGenerationParams
import com.example.studio.model.StudioScene
import com.example.studio.service.ExportProgress
import com.example.studio.service.StoryGeneratorService
import com.example.studio.service.VideoExportService
import com.example.studio.service.VideoGenerationResult
import com.example.studio.service.VideoGenerationService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

enum class StudioScreen {
    DASHBOARD,
    STORY_GENERATOR,
    SCENE_GENERATOR,
    CHARACTER_STUDIO,
    TIMELINE_EDITOR,
    AUDIO_STUDIO,
    VIDEO_GENERATOR,
    EXPORT_CENTER,
    PROJECT_SETTINGS
}

data class StudioUiState(
    val isStudioMode: Boolean = true, // Switch between Studio Mode and Toddler Playroom Mode
    val currentScreen: StudioScreen = StudioScreen.DASHBOARD,
    val currentProject: Project,
    val allProjects: List<Project> = emptyList(),
    // Story Generator
    val storyParams: StoryGenerationParams = StoryGenerationParams(),
    val generatedStory: GeneratedStory? = null,
    val isGeneratingStory: Boolean = false,
    val storyErrorMessage: String? = null,
    // Scene Studio
    val selectedSceneNumber: Int = 1,
    val isGeneratingScene: Boolean = false,
    val sceneErrorMessage: String? = null,
    // Video Generation Provider
    val isVideoApiConfigured: Boolean = false,
    val videoApiStatusMessage: String = "",
    // Timeline & Beat Sync
    val playheadSeconds: Double = 0.0,
    val isPlayingTimeline: Boolean = false,
    val timelineZoom: Float = 1.0f,
    val isBeatSyncActive: Boolean = true,
    // Export
    val exportProgress: ExportProgress? = null,
    val isExporting: Boolean = false,
    val exportedFile: File? = null
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    val repository = ProjectRepository(application.applicationContext)
    val soundEngine = SoundEngine(application.applicationContext)
    private val storyService = StoryGeneratorService()
    private val videoGenService = VideoGenerationService()
    private val exportService = VideoExportService(application.applicationContext)

    private val _uiState = MutableStateFlow(
        StudioUiState(
            currentProject = repository.currentProject.value,
            allProjects = repository.projects.value,
            isVideoApiConfigured = videoGenService.isConfigured()
        )
    )
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null

    init {
        viewModelScope.launch {
            repository.currentProject.collect { proj ->
                _uiState.update { it.copy(currentProject = proj) }
            }
        }
        viewModelScope.launch {
            repository.projects.collect { list ->
                _uiState.update { it.copy(allProjects = list) }
            }
        }
        checkVideoApiConfig()
    }

    fun toggleAppMode() {
        soundEngine.vibrate(25)
        _uiState.update { it.copy(isStudioMode = !it.isStudioMode) }
    }

    fun navigateTo(screen: StudioScreen) {
        soundEngine.vibrate(20)
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun checkVideoApiConfig() {
        val configured = videoGenService.isConfigured()
        val message = if (configured) {
            "AI Video Provider is connected and ready for scene rendering."
        } else {
            "AI Video Provider API Key ('AI_VIDEO_API_KEY') is not configured in the AI Studio Secrets panel. Add your key to generate AI videos."
        }
        _uiState.update {
            it.copy(
                isVideoApiConfigured = configured,
                videoApiStatusMessage = message
            )
        }
    }

    // Story Generation
    fun updateStoryParams(params: StoryGenerationParams) {
        _uiState.update { it.copy(storyParams = params) }
    }

    fun generateStory() {
        soundEngine.vibrate(30)
        _uiState.update { it.copy(isGeneratingStory = true, storyErrorMessage = null) }
        viewModelScope.launch {
            try {
                val story = storyService.generateStory(_uiState.value.storyParams)
                _uiState.update { it.copy(generatedStory = story, isGeneratingStory = false) }
                soundEngine.playSparkle()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGeneratingStory = false,
                        storyErrorMessage = "Story generation failed: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun applyStoryToProject(story: GeneratedStory) {
        soundEngine.vibrate(30)
        val proj = _uiState.value.currentProject
        val newScenes = storyService.convertStoryToScenes(
            story = story,
            totalDuration = proj.totalDurationSeconds,
            bpm = proj.bpm
        )
        val updated = proj.copy(
            title = story.title,
            description = story.introduction,
            scenes = newScenes
        )
        repository.updateCurrentProject(updated)
        navigateTo(StudioScreen.TIMELINE_EDITOR)
    }

    // Scene Studio
    fun selectScene(sceneNumber: Int) {
        soundEngine.vibrate(15)
        _uiState.update { it.copy(selectedSceneNumber = sceneNumber) }
    }

    fun updateScene(sceneNumber: Int, updatedScene: StudioScene) {
        val proj = _uiState.value.currentProject
        val scenes = proj.scenes.toMutableList()
        val idx = scenes.indexOfFirst { it.sceneNumber == sceneNumber }
        if (idx != -1) {
            scenes[idx] = updatedScene
            repository.updateCurrentProject(proj.copy(scenes = scenes))
        }
    }

    fun generateSceneVideo(sceneNumber: Int) {
        soundEngine.vibrate(30)
        val proj = _uiState.value.currentProject
        val scene = proj.scenes.find { it.sceneNumber == sceneNumber } ?: return

        updateScene(sceneNumber, scene.copy(videoStatus = SceneStatus.GENERATING, errorMessage = null))
        _uiState.update { it.copy(isGeneratingScene = true, sceneErrorMessage = null) }

        viewModelScope.launch {
            val result = videoGenService.generateSceneVideo(
                scene = scene,
                aspectRatio = proj.aspectRatio,
                animationStyle = proj.animationStyle,
                characterIds = proj.selectedCharacterIds
            )
            when (result) {
                is VideoGenerationResult.Success -> {
                    updateScene(sceneNumber, scene.copy(videoStatus = SceneStatus.READY, videoUrl = result.videoUrl))
                    _uiState.update { it.copy(isGeneratingScene = false) }
                    soundEngine.playSparkle()
                }
                is VideoGenerationResult.Error -> {
                    updateScene(sceneNumber, scene.copy(videoStatus = SceneStatus.ERROR, errorMessage = result.message))
                    _uiState.update {
                        it.copy(
                            isGeneratingScene = false,
                            sceneErrorMessage = result.message
                        )
                    }
                }
                VideoGenerationResult.InProgress -> {
                    _uiState.update { it.copy(isGeneratingScene = false) }
                }
            }
        }
    }

    // Timeline & Beat Sync
    fun toggleTimelinePlayback() {
        if (_uiState.value.isPlayingTimeline) {
            stopTimelinePlayback()
        } else {
            startTimelinePlayback()
        }
    }

    private fun startTimelinePlayback() {
        playbackJob?.cancel()
        _uiState.update { it.copy(isPlayingTimeline = true) }
        soundEngine.vibrate(20)

        playbackJob = viewModelScope.launch {
            val totalSec = _uiState.value.currentProject.totalDurationSeconds.toDouble()
            while (isActive && _uiState.value.isPlayingTimeline) {
                delay(100)
                val next = _uiState.value.playheadSeconds + 0.1
                if (next >= totalSec) {
                    _uiState.update { it.copy(playheadSeconds = 0.0, isPlayingTimeline = false) }
                    break
                } else {
                    _uiState.update { it.copy(playheadSeconds = next) }
                }
            }
        }
    }

    fun stopTimelinePlayback() {
        playbackJob?.cancel()
        _uiState.update { it.copy(isPlayingTimeline = false) }
    }

    fun seekTimelineTo(seconds: Double) {
        val totalSec = _uiState.value.currentProject.totalDurationSeconds.toDouble()
        val clamped = seconds.coerceIn(0.0, totalSec)
        _uiState.update { it.copy(playheadSeconds = clamped) }
    }

    fun setTimelineZoom(zoom: Float) {
        _uiState.update { it.copy(timelineZoom = zoom) }
    }

    fun alignScenesToBpm() {
        soundEngine.vibrate(30)
        val proj = _uiState.value.currentProject
        val bpm = proj.bpm
        // In 4/4 time, one bar (measure) = (60 / bpm) * 4 seconds
        val secondsPerBar = (60.0 / bpm) * 4.0 // e.g. at 120 bpm = 2.0 seconds

        var currentStart = 0.0
        val alignedScenes = proj.scenes.map { scene ->
            val bars = Math.round(scene.durationSeconds / secondsPerBar).coerceAtLeast(1)
            val dur = bars * secondsPerBar
            val s = scene.copy(
                startTimeSeconds = currentStart,
                endTimeSeconds = currentStart + dur,
                durationSeconds = dur
            )
            currentStart += dur
            s
        }

        val totalAligned = currentStart.toInt()
        val updated = proj.copy(
            scenes = alignedScenes,
            totalDurationSeconds = totalAligned
        )
        repository.updateCurrentProject(updated)
        soundEngine.playSparkle()
    }

    fun reorderScenes(fromIndex: Int, toIndex: Int) {
        val proj = _uiState.value.currentProject
        if (fromIndex !in proj.scenes.indices || toIndex !in proj.scenes.indices) return

        val scenes = proj.scenes.toMutableList()
        val moved = scenes.removeAt(fromIndex)
        scenes.add(toIndex, moved)

        // Recalculate start and end times
        var t = 0.0
        val recalculated = scenes.mapIndexed { idx, s ->
            val updated = s.copy(
                sceneNumber = idx + 1,
                startTimeSeconds = t,
                endTimeSeconds = t + s.durationSeconds
            )
            t += s.durationSeconds
            updated
        }

        repository.updateCurrentProject(proj.copy(scenes = recalculated))
    }

    // Audio Studio
    fun updateBpm(bpm: Int) {
        val proj = _uiState.value.currentProject
        repository.updateCurrentProject(proj.copy(bpm = bpm))
    }

    fun updateAudioVolume(vol: Float) {
        val proj = _uiState.value.currentProject
        val updatedTrack = proj.audioTrack.copy(volume = vol)
        repository.updateCurrentProject(proj.copy(audioTrack = updatedTrack))
    }

    fun addSfxCue(name: String, emoji: String, timestamp: Double, soundType: String) {
        soundEngine.vibrate(20)
        val proj = _uiState.value.currentProject
        val cue = AudioSfxCue("sfx_${System.currentTimeMillis()}", name, emoji, timestamp, soundType)
        val updated = proj.copy(
            audioTrack = proj.audioTrack.copy(
                sfxCues = proj.audioTrack.sfxCues + cue
            )
        )
        repository.updateCurrentProject(updated)
        soundEngine.playSparkle()
    }

    // Export & Download
    fun startExport(resolution: String) {
        soundEngine.vibrate(40)
        _uiState.update { it.copy(isExporting = true, exportProgress = null) }

        viewModelScope.launch {
            val file = exportService.exportProjectToMp4(
                project = _uiState.value.currentProject,
                resolution = resolution
            ) { progress ->
                _uiState.update {
                    it.copy(
                        exportProgress = progress,
                        isExporting = !progress.isComplete && progress.errorMessage == null,
                        exportedFile = progress.exportedFile ?: it.exportedFile
                    )
                }
            }

            if (file != null && file.exists()) {
                val proj = _uiState.value.currentProject.copy(
                    isExported = true,
                    exportedFilePath = file.absolutePath
                )
                repository.updateCurrentProject(proj)
                soundEngine.playHorn()
            }
        }
    }

    // Project Management
    fun createProject(
        title: String,
        description: String,
        targetAudience: String,
        animationStyle: String,
        duration: Int,
        bpm: Int,
        aspectRatio: String
    ) {
        soundEngine.vibrate(30)
        repository.createNewProject(
            title = title,
            description = description,
            targetAudience = targetAudience,
            animationStyle = animationStyle,
            language = "English",
            durationSeconds = duration,
            bpm = bpm,
            aspectRatio = aspectRatio,
            scenes = DefaultProjectProvider.createMasterJungleProject().scenes
        )
        navigateTo(StudioScreen.DASHBOARD)
    }

    fun selectProject(id: String) {
        soundEngine.vibrate(20)
        repository.selectProject(id)
    }

    fun duplicateCurrentProject() {
        soundEngine.vibrate(20)
        repository.duplicateProject(_uiState.value.currentProject)
    }

    fun deleteCurrentProject() {
        soundEngine.vibrate(20)
        repository.deleteProject(_uiState.value.currentProject.id)
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
