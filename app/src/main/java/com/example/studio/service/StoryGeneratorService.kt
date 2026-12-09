package com.example.studio.service

import com.example.BuildConfig
import com.example.studio.model.GeneratedStory
import com.example.studio.model.StoryGenerationParams
import com.example.studio.model.StudioScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class StoryGeneratorService {

    private val client = OkHttpClient()

    private fun getGeminiApiKey(): String {
        return try {
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            val value = field.get(null) as? String ?: ""
            if (value.startsWith("MY_") || value.isEmpty()) "" else value
        } catch (_: Exception) {
            ""
        }
    }

    suspend fun generateStory(params: StoryGenerationParams): GeneratedStory = withContext(Dispatchers.IO) {
        val apiKey = getGeminiApiKey()

        if (apiKey.isNotBlank()) {
            try {
                // Call Google Gemini API for custom AI nursery rhyme story generation
                val prompt = """
                    You are a professional children's animation screenwriter. Create an original preschool nursery rhyme video story titled '${params.title}'.
                    Description: ${params.description}
                    Language: ${params.language}
                    Target Audience: ${params.targetAudience}
                    Characters: ${params.numberOfCharacters} animal friends
                    Style: ${params.animationStyle}
                    
                    Return a JSON object with keys:
                    "introduction": (opening scene introducing the magical jungle setting),
                    "characterScenes": array of ${params.numberOfCharacters} character verses/actions,
                    "musicalChorus": (catchy rhyming sing-along chorus with clapping/dancing),
                    "groupDancing": (all animals dancing together on beat),
                    "grandFinale": (celebration, sparkling fireworks, waving),
                    "outro": (call to like, share, and subscribe).
                """.trimIndent()

                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"
                val body = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", prompt))
                            })
                        })
                    })
                    put("generationConfig", JSONObject().put("responseMimeType", "application/json"))
                }

                val request = Request.Builder()
                    .url(url)
                    .post(body.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val respStr = response.body?.string() ?: ""
                    val root = JSONObject(respStr)
                    val candidate = root.getJSONArray("candidates").getJSONObject(0)
                    val text = candidate.getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
                    val storyJson = JSONObject(text)

                    val charScenes = mutableListOf<String>()
                    val charArray = storyJson.optJSONArray("characterScenes")
                    if (charArray != null) {
                        for (i in 0 until charArray.length()) {
                            charScenes.add(charArray.getString(i))
                        }
                    }

                    return@withContext GeneratedStory(
                        title = params.title,
                        introduction = storyJson.optString("introduction"),
                        characterScenes = if (charScenes.isNotEmpty()) charScenes else generateRuleBasedCharacterScenes(params.numberOfCharacters),
                        musicalChorus = storyJson.optString("musicalChorus"),
                        groupDancing = storyJson.optString("groupDancing"),
                        grandFinale = storyJson.optString("grandFinale"),
                        outro = storyJson.optString("outro")
                    )
                }
            } catch (_: Exception) {
                // Fallback gracefully to domain-crafted nursery rhyme engine below
            }
        }

        // Domain-expert rule-based nursery rhyme generator for Animal Friends
        generateDomainCraftedStory(params)
    }

    private fun generateDomainCraftedStory(params: StoryGenerationParams): GeneratedStory {
        val intro = "Golden morning sunlight illuminates the lush, friendly jungle. Dewdrops glisten on giant tropical leaves as a colorful rainbow appears over the sparkling river. The cheerful baby animals peek from the greenery with big friendly smiles, ready for music!"
        val charScenes = generateRuleBasedCharacterScenes(params.numberOfCharacters)
        val chorus = "We are Animal Friends, singing in the sun! 🦁🐘🐵🦒 Having so much musical adventure and fun! Clap your paws, stomp your feet, dancing to the happy jungle beat!"
        val dancing = "All the animal friends link hands and spin in a circle around the wooden jungle stage. Colorful butterflies flutter overhead as musical notes burst in rhythm with the 120 BPM drum kicks!"
        val finale = "A joyful grand finale under the evening savanna sky! Leo drums, Ellie sprays sparkling water fireworks, Milo swings on vines, and Gigi strums her ukulele while everyone leaps into a happy freeze-frame jump!"
        val outro = "Waving goodbye with big warm hugs! Don't forget to LIKE, SHARE and SUBSCRIBE to Animal Friends – Jungle Sing-Along Studio for more magical nursery rhymes!"

        return GeneratedStory(
            title = params.title,
            introduction = intro,
            characterScenes = charScenes,
            musicalChorus = chorus,
            groupDancing = dancing,
            grandFinale = finale,
            outro = outro
        )
    }

    private fun generateRuleBasedCharacterScenes(count: Int): List<String> {
        val pool = listOf(
            "Baby Lion Leo: Shaking his fluffy golden cub mane, tapping a little bongo drum, and letting out a gentle cheerful baby roar into his flower mic!",
            "Baby Elephant Ellie: Splashing happily in crystal pond water, waving her big pink-blushed ears, and tooting her floral horn like a joyful trumpet!",
            "Baby Monkey Milo: Swinging upside-down from tropical vines, peeling a sweet banana, and rattling energetic coconut shakers to the beat!",
            "Baby Giraffe Gigi: Reaching high into the golden savanna trees, nibbling sweet green leaves, and strumming her wooden ukulele with graceful dance twirls!",
            "Baby Zebra Ziggy: Trot-dancing with his turquoise bowtie, clicking his hooves on the rainbow xylophone keys with dazzling spark trails!",
            "Baby Panda Pao: Roly-poly somersaults across the mossy grass, blowing a sweet melody on his bamboo flute with friendly ear wiggles!"
        )
        return pool.take(count.coerceIn(2, 6))
    }

    fun convertStoryToScenes(story: GeneratedStory, totalDuration: Int, bpm: Int): List<StudioScene> {
        val sceneCount = 2 + story.characterScenes.size + 3 // intro + chars + chorus + dancing + finale
        val secondsPerScene = (totalDuration.toDouble() / sceneCount)

        val list = mutableListOf<StudioScene>()
        var currentTime = 0.0

        // Scene 1: Intro
        list.add(
            StudioScene(
                sceneNumber = 1,
                title = "Intro – Welcome to the Jungle",
                startTimeSeconds = currentTime,
                endTimeSeconds = currentTime + secondsPerScene,
                durationSeconds = secondsPerScene,
                textPrompt = story.introduction,
                characterDescriptions = "All Animal Friends welcoming the viewer",
                backgroundDescription = "Sunlit magical jungle clearing with waterfall",
                animationInstructions = "Slow swaying foliage, friendly waves to camera",
                cameraMovement = "Slow Zoom-In"
            )
        )
        currentTime += secondsPerScene

        // Character scenes
        story.characterScenes.forEachIndexed { i, desc ->
            val charNum = i + 2
            val title = desc.substringBefore(":").trim()
            val prompt = desc.substringAfter(":").trim()
            list.add(
                StudioScene(
                    sceneNumber = charNum,
                    title = "Scene $charNum – $title",
                    startTimeSeconds = currentTime,
                    endTimeSeconds = currentTime + secondsPerScene,
                    durationSeconds = secondsPerScene,
                    textPrompt = prompt,
                    characterDescriptions = title,
                    backgroundDescription = "Signature character habitat",
                    animationInstructions = "Solo character musical performance in sync with $bpm BPM rhythm",
                    cameraMovement = if (i % 2 == 0) "Dynamic Orbit" else "Panoramic Pan Left"
                )
            )
            currentTime += secondsPerScene
        }

        // Chorus
        list.add(
            StudioScene(
                sceneNumber = list.size + 1,
                title = "Scene ${list.size + 1} – Sing-Along Chorus",
                startTimeSeconds = currentTime,
                endTimeSeconds = currentTime + secondsPerScene,
                durationSeconds = secondsPerScene,
                textPrompt = story.musicalChorus,
                characterDescriptions = "All Animal Friends on stage",
                backgroundDescription = "Jungle festival stage with lantern flowers",
                animationInstructions = "Synchronized chorus dance and clapping",
                cameraMovement = "Wide Crane Shot"
            )
        )
        currentTime += secondsPerScene

        // Group Dance
        list.add(
            StudioScene(
                sceneNumber = list.size + 1,
                title = "Scene ${list.size + 1} – Jungle Dance Party",
                startTimeSeconds = currentTime,
                endTimeSeconds = currentTime + secondsPerScene,
                durationSeconds = secondsPerScene,
                textPrompt = story.groupDancing,
                characterDescriptions = "Animal Friends dancing together",
                backgroundDescription = "Canopy dance circle",
                animationInstructions = "Energetic jumps and turns in beat",
                cameraMovement = "Tracking Arc Shot"
            )
        )
        currentTime += secondsPerScene

        // Finale & Outro
        val remaining = (totalDuration - currentTime).coerceAtLeast(10.0)
        list.add(
            StudioScene(
                sceneNumber = list.size + 1,
                title = "Scene ${list.size + 1} – Grand Finale & Outro",
                startTimeSeconds = currentTime,
                endTimeSeconds = currentTime + remaining,
                durationSeconds = remaining,
                textPrompt = "${story.grandFinale}\n${story.outro}",
                characterDescriptions = "All Animal Friends together waving",
                backgroundDescription = "Savanna sunset with fireworks",
                animationInstructions = "Bow, high jump, wave, fade out",
                cameraMovement = "Slow Pull-Back Crane",
                transitionType = "Fade to Black"
            )
        )

        return list
    }
}
