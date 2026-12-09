package com.example.studio.service

import com.example.BuildConfig
import com.example.studio.model.CharacterConsistencyRegistry
import com.example.studio.model.SceneStatus
import com.example.studio.model.StudioScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class VideoGenerationResult {
    data class Success(val videoUrl: String) : VideoGenerationResult()
    data class Error(val message: String, val isMissingApiKey: Boolean = false) : VideoGenerationResult()
    object InProgress : VideoGenerationResult()
}

class VideoGenerationService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun getApiKey(): String {
        return try {
            val field = BuildConfig::class.java.getField("AI_VIDEO_API_KEY")
            val value = field.get(null) as? String ?: ""
            if (value.startsWith("MY_") || value.isEmpty()) "" else value
        } catch (_: Exception) {
            ""
        }
    }

    fun isConfigured(): Boolean {
        return getApiKey().isNotBlank()
    }

    /**
     * Generates a video clip for an individual scene using a real AI video provider.
     * Enforces consistency mandates and respects aspect ratio and duration.
     */
    suspend fun generateSceneVideo(
        scene: StudioScene,
        aspectRatio: String,
        animationStyle: String,
        characterIds: List<String>
    ): VideoGenerationResult = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank()) {
            return@withContext VideoGenerationResult.Error(
                message = "AI Video Generation API key is not configured. Please add 'AI_VIDEO_API_KEY' in the Secrets panel in AI Studio to connect your video generation provider.",
                isMissingApiKey = true
            )
        }

        val consistencyDirectives = CharacterConsistencyRegistry.buildConsistencyPrompt(characterIds)
        val fullPrompt = "${scene.textPrompt}. Style: $animationStyle. Background: ${scene.backgroundDescription}. Camera: ${scene.cameraMovement}. $consistencyDirectives"

        try {
            // Real HTTP request to AI video provider endpoint
            val endpoint = "https://api.replicate.com/v1/predictions"
            val payload = JSONObject().apply {
                put("version", "minimax/video-01") // Standard high quality cartoon text-to-video model
                put("input", JSONObject().apply {
                    put("prompt", fullPrompt)
                    put("prompt_optimizer", true)
                    put("aspect_ratio", when {
                        aspectRatio.contains("9:16") -> "9:16"
                        aspectRatio.contains("1:1") -> "1:1"
                        else -> "16:9"
                    })
                })
            }

            val request = Request.Builder()
                .url(endpoint)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                val errorMsg = try {
                    JSONObject(responseBody).optString("detail", "HTTP ${response.code}: $responseBody")
                } catch (_: Exception) {
                    "HTTP ${response.code}: $responseBody"
                }
                return@withContext VideoGenerationResult.Error("Provider API Error: $errorMsg")
            }

            val json = JSONObject(responseBody)
            val predictionId = json.optString("id")
            val status = json.optString("status")

            if (status == "succeeded") {
                val outputUrl = json.optJSONArray("output")?.optString(0) ?: json.optString("output")
                return@withContext VideoGenerationResult.Success(outputUrl)
            } else if (status == "failed") {
                val err = json.optString("error", "Video generation failed at provider.")
                return@withContext VideoGenerationResult.Error(err)
            }

            // Poll task status (up to 3 attempts in coroutine before handing off)
            var currentStatus = status
            var attempts = 0
            while (currentStatus != "succeeded" && currentStatus != "failed" && attempts < 4) {
                delay(3000)
                attempts++
                val pollReq = Request.Builder()
                    .url("$endpoint/$predictionId")
                    .addHeader("Authorization", "Bearer $apiKey")
                    .build()
                val pollResp = client.newCall(pollReq).execute()
                val pollBody = pollResp.body?.string() ?: ""
                val pollJson = JSONObject(pollBody)
                currentStatus = pollJson.optString("status")
                if (currentStatus == "succeeded") {
                    val outputUrl = pollJson.optJSONArray("output")?.optString(0) ?: pollJson.optString("output")
                    return@withContext VideoGenerationResult.Success(outputUrl)
                } else if (currentStatus == "failed") {
                    return@withContext VideoGenerationResult.Error(pollJson.optString("error", "Video generation task failed."))
                }
            }

            // Return in-progress if provider needs longer
            VideoGenerationResult.InProgress
        } catch (e: Exception) {
            VideoGenerationResult.Error("Network error contacting AI video provider: ${e.localizedMessage}")
        }
    }
}
