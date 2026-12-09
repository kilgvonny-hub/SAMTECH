package com.example.studio.data

import android.content.Context
import com.example.studio.model.Project
import com.example.studio.model.StudioScene
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class ProjectRepository(private val context: Context) {

    private val projectsFile = File(context.filesDir, "studio_projects.json")

    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private val _currentProject = MutableStateFlow<Project>(DefaultProjectProvider.createMasterJungleProject())
    val currentProject: StateFlow<Project> = _currentProject.asStateFlow()

    init {
        loadProjects()
    }

    private fun loadProjects() {
        val master = DefaultProjectProvider.createMasterJungleProject()
        if (!projectsFile.exists()) {
            _projects.value = listOf(master)
            _currentProject.value = master
            saveProjectsToFile()
            return
        }

        try {
            val jsonStr = projectsFile.readText()
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<Project>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(deserializeProject(obj))
            }

            if (list.isEmpty()) {
                list.add(master)
            }
            _projects.value = list
            _currentProject.value = list.first()
        } catch (_: Exception) {
            _projects.value = listOf(master)
            _currentProject.value = master
        }
    }

    fun selectProject(projectId: String) {
        val found = _projects.value.find { it.id == projectId }
        if (found != null) {
            _currentProject.value = found
        }
    }

    fun updateCurrentProject(updated: Project) {
        val stamped = updated.copy(updatedAt = System.currentTimeMillis())
        _currentProject.value = stamped
        _projects.update { list ->
            val index = list.indexOfFirst { it.id == stamped.id }
            if (index != -1) {
                list.toMutableList().apply { set(index, stamped) }
            } else {
                list + stamped
            }
        }
        saveProjectsToFile()
    }

    fun createNewProject(
        title: String,
        description: String,
        targetAudience: String,
        animationStyle: String,
        language: String,
        durationSeconds: Int,
        bpm: Int,
        aspectRatio: String,
        scenes: List<StudioScene>
    ): Project {
        val newProj = Project(
            id = "proj_" + UUID.randomUUID().toString().take(8),
            title = title,
            description = description,
            targetAudience = targetAudience,
            animationStyle = animationStyle,
            language = language,
            totalDurationSeconds = durationSeconds,
            bpm = bpm,
            aspectRatio = aspectRatio,
            scenes = scenes,
            audioTrack = _currentProject.value.audioTrack.copy(bpm = bpm)
        )
        _projects.update { listOf(newProj) + it }
        _currentProject.value = newProj
        saveProjectsToFile()
        return newProj
    }

    fun duplicateProject(project: Project): Project {
        val duplicated = project.copy(
            id = "proj_" + UUID.randomUUID().toString().take(8),
            title = "${project.title} (Copy)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        _projects.update { listOf(duplicated) + it }
        _currentProject.value = duplicated
        saveProjectsToFile()
        return duplicated
    }

    fun deleteProject(projectId: String) {
        _projects.update { list ->
            val filtered = list.filter { it.id != projectId }
            if (filtered.isEmpty()) {
                listOf(DefaultProjectProvider.createMasterJungleProject())
            } else {
                filtered
            }
        }
        if (_currentProject.value.id == projectId) {
            _currentProject.value = _projects.value.first()
        }
        saveProjectsToFile()
    }

    private fun saveProjectsToFile() {
        try {
            val jsonArray = JSONArray()
            _projects.value.forEach { proj ->
                jsonArray.put(serializeProject(proj))
            }
            projectsFile.writeText(jsonArray.toString())
        } catch (_: Exception) {}
    }

    private fun serializeProject(project: Project): JSONObject {
        val obj = JSONObject()
        obj.put("id", project.id)
        obj.put("title", project.title)
        obj.put("description", project.description)
        obj.put("targetAudience", project.targetAudience)
        obj.put("animationStyle", project.animationStyle)
        obj.put("language", project.language)
        obj.put("totalDurationSeconds", project.totalDurationSeconds)
        obj.put("bpm", project.bpm)
        obj.put("aspectRatio", project.aspectRatio)
        obj.put("createdAt", project.createdAt)
        obj.put("updatedAt", project.updatedAt)
        obj.put("isExported", project.isExported)
        obj.put("exportedFilePath", project.exportedFilePath ?: "")

        val scenesArray = JSONArray()
        project.scenes.forEach { s ->
            val sObj = JSONObject()
            sObj.put("sceneNumber", s.sceneNumber)
            sObj.put("title", s.title)
            sObj.put("startTimeSeconds", s.startTimeSeconds)
            sObj.put("endTimeSeconds", s.endTimeSeconds)
            sObj.put("durationSeconds", s.durationSeconds)
            sObj.put("textPrompt", s.textPrompt)
            sObj.put("characterDescriptions", s.characterDescriptions)
            sObj.put("backgroundDescription", s.backgroundDescription)
            sObj.put("animationInstructions", s.animationInstructions)
            sObj.put("cameraMovement", s.cameraMovement)
            sObj.put("transitionType", s.transitionType)
            sObj.put("videoStatus", s.videoStatus.name)
            sObj.put("videoUrl", s.videoUrl ?: "")
            sObj.put("localThumbnailRes", s.localThumbnailRes ?: -1)
            scenesArray.put(sObj)
        }
        obj.put("scenes", scenesArray)
        return obj
    }

    private fun deserializeProject(obj: JSONObject): Project {
        val master = DefaultProjectProvider.createMasterJungleProject()
        val scenes = mutableListOf<StudioScene>()
        val scenesArray = obj.optJSONArray("scenes")

        if (scenesArray != null) {
            for (i in 0 until scenesArray.length()) {
                val sObj = scenesArray.getJSONObject(i)
                val thumb = sObj.optInt("localThumbnailRes", -1)
                scenes.add(
                    StudioScene(
                        sceneNumber = sObj.optInt("sceneNumber", i + 1),
                        title = sObj.optString("title", "Scene ${i + 1}"),
                        startTimeSeconds = sObj.optDouble("startTimeSeconds", i * 15.0),
                        endTimeSeconds = sObj.optDouble("endTimeSeconds", (i + 1) * 15.0),
                        durationSeconds = sObj.optDouble("durationSeconds", 15.0),
                        textPrompt = sObj.optString("textPrompt", ""),
                        characterDescriptions = sObj.optString("characterDescriptions", ""),
                        backgroundDescription = sObj.optString("backgroundDescription", ""),
                        animationInstructions = sObj.optString("animationInstructions", ""),
                        cameraMovement = sObj.optString("cameraMovement", "Slow Zoom-In"),
                        transitionType = sObj.optString("transitionType", "Cross Dissolve"),
                        videoStatus = com.example.studio.model.SceneStatus.valueOf(sObj.optString("videoStatus", "READY")),
                        videoUrl = if (sObj.optString("videoUrl").isNotEmpty()) sObj.optString("videoUrl") else null,
                        localThumbnailRes = if (thumb != -1) thumb else master.scenes.getOrNull(i)?.localThumbnailRes
                    )
                )
            }
        } else {
            scenes.addAll(master.scenes)
        }

        return Project(
            id = obj.optString("id", UUID.randomUUID().toString()),
            title = obj.optString("title", master.title),
            description = obj.optString("description", master.description),
            targetAudience = obj.optString("targetAudience", master.targetAudience),
            animationStyle = obj.optString("animationStyle", master.animationStyle),
            language = obj.optString("language", master.language),
            totalDurationSeconds = obj.optInt("totalDurationSeconds", master.totalDurationSeconds),
            bpm = obj.optInt("bpm", master.bpm),
            aspectRatio = obj.optString("aspectRatio", master.aspectRatio),
            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
            scenes = if (scenes.isNotEmpty()) scenes else master.scenes,
            audioTrack = master.audioTrack,
            selectedCharacterIds = master.selectedCharacterIds,
            isExported = obj.optBoolean("isExported", false),
            exportedFilePath = if (obj.optString("exportedFilePath").isNotEmpty()) obj.optString("exportedFilePath") else null
        )
    }
}
