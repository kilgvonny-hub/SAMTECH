package com.example.studio.data

import com.example.R
import com.example.studio.model.AudioSfxCue
import com.example.studio.model.CharacterConsistencyRegistry
import com.example.studio.model.Project
import com.example.studio.model.SceneStatus
import com.example.studio.model.StudioAudioTrack
import com.example.studio.model.StudioScene

object DefaultProjectProvider {

    fun createMasterJungleProject(): Project {
        val sfxList = listOf(
            AudioSfxCue("sfx_1", "Jungle Awakening", "🌿", 2.0, "SPARKLE"),
            AudioSfxCue("sfx_2", "Leo Gentle Roar", "🦁", 18.0, "LION_ROAR"),
            AudioSfxCue("sfx_3", "Ellie Water Trumpet", "🐘", 33.0, "ELEPHANT_TRUMPET"),
            AudioSfxCue("sfx_4", "Safari Big Drum", "🥁", 48.0, "DRUM_BOOM"),
            AudioSfxCue("sfx_5", "Milo Monkey Chatter", "🐵", 63.0, "MONKEY_CHATTER"),
            AudioSfxCue("sfx_6", "Gigi Ukulele Strum", "🦒", 78.0, "GIRAFFE_HUM"),
            AudioSfxCue("sfx_7", "Grand Finale Fanfare", "🎉", 95.0, "HORN")
        )

        val audioTrack = StudioAudioTrack(
            id = "track_master_120bpm",
            title = "Jungle Animal Friends (120 BPM Master)",
            trackType = "Original Nursery Rhyme",
            bpm = 120,
            volume = 0.85f,
            fadeInSeconds = 1.0f,
            fadeOutSeconds = 2.5f,
            trimStartSeconds = 0.0f,
            sfxCues = sfxList
        )

        val scenes = listOf(
            StudioScene(
                sceneNumber = 1,
                title = "Intro – The Jungle Clearing",
                startTimeSeconds = 0.0,
                endTimeSeconds = 15.0,
                durationSeconds = 15.0,
                textPrompt = "Cinematic sunrise over a lush magical jungle clearing. Dew drops sparkle on oversized leaves as a gentle rainbow arcs across the morning sky. Baby Lion, Elephant, Monkey, and Giraffe peek out warmly from behind flowering bushes, smiling directly at the camera, waving their paws and welcoming preschool viewers.",
                characterDescriptions = "Baby Lion Leo with flower mic, Baby Elephant Ellie with flower garland, Baby Monkey Milo with polka-dot bandana, Baby Giraffe Gigi with daisy wreath.",
                backgroundDescription = "Sunlit jungle meadow filled with giant exotic flowers, gentle waterfall in background, soft morning mist, mossy logs.",
                animationInstructions = "Slow gentle swaying of jungle flora. Animals wave in sync to the 120 BPM intro rhythm, blinking happily.",
                cameraMovement = "Slow Zoom-In",
                transitionType = "Cross Dissolve",
                videoStatus = SceneStatus.READY,
                localThumbnailRes = R.drawable.img_jungle_stage
            ),
            StudioScene(
                sceneNumber = 2,
                title = "Baby Lion's Turn",
                startTimeSeconds = 15.0,
                endTimeSeconds = 30.0,
                durationSeconds = 15.0,
                textPrompt = "Baby Lion Leo stands center stage atop a smooth sunlit rock. He taps a small wooden drum with his furry paws, shakes his golden fluffy cub mane in rhythm to the beat, and gives an adorable, cheerful baby roar into his yellow flower microphone.",
                characterDescriptions = "Baby Lion Leo in full golden cub glory, amber eyes sparkling, braided leaf crown.",
                backgroundDescription = "Warm amber-lit rock ledge surrounded by tall savannah grass and sunny wildflowers.",
                animationInstructions = "Leo performs a cute 3-step paw shuffle, shakes his head rhythmically, jumps down from the rock on beat 16.",
                cameraMovement = "Dynamic Orbit",
                transitionType = "Cut",
                videoStatus = SceneStatus.READY,
                localThumbnailRes = R.drawable.img_animal_lion
            ),
            StudioScene(
                sceneNumber = 3,
                title = "Baby Elephant's Water Splash",
                startTimeSeconds = 30.0,
                endTimeSeconds = 45.0,
                durationSeconds = 15.0,
                textPrompt = "Baby Elephant Ellie splashes into a crystal-clear jungle pond. She fills her cute little trunk and sprays water sparkles high into the sunlight, creating mini water rainbows. She toots her floral jungle horn with sheer delight.",
                characterDescriptions = "Baby Elephant Ellie, pastel sky-blue skin, blushing pink cheeks, wide floppy ears flapping happily.",
                backgroundDescription = "Turquoise jungle pond with floating pink water lilies, smooth river pebbles, and dripping mossy vines.",
                animationInstructions = "Ellie stomps happily in shallow water, ripples expanding with the 120 BPM drum kicks. Water spray arches over the screen.",
                cameraMovement = "Panoramic Pan Left",
                transitionType = "Jungle Wipe",
                videoStatus = SceneStatus.READY,
                localThumbnailRes = R.drawable.img_animal_elephant
            ),
            StudioScene(
                sceneNumber = 4,
                title = "Chorus 1 – Group Dance",
                startTimeSeconds = 45.0,
                endTimeSeconds = 60.0,
                durationSeconds = 15.0,
                textPrompt = "All 4 baby animal friends unite on a wooden jungle stage. They dance together in perfect synchrony: clap paws, turn around, jump up high! Confetti petals and musical notes float around them as they sing the main chorus together.",
                characterDescriptions = "Leo, Ellie, Milo, and Gigi in a coordinated dance line, smiling, vibrant preschool energy.",
                backgroundDescription = "Central jungle festival stage with hanging paper lanterns made of glowing fruit, banana leaf roof, festive balloons.",
                animationInstructions = "Synchronized chorus dance: 2 steps left, 2 steps right, 2 hand claps on beats 2 & 4, full 360 spin on beat 8.",
                cameraMovement = "Wide Crane Shot",
                transitionType = "Cross Dissolve",
                videoStatus = SceneStatus.READY,
                localThumbnailRes = R.drawable.img_jungle_stage
            ),
            StudioScene(
                sceneNumber = 5,
                title = "Baby Monkey's Vine Swing",
                startTimeSeconds = 60.0,
                endTimeSeconds = 75.0,
                durationSeconds = 15.0,
                textPrompt = "Baby Monkey Milo swings dynamically from vine to vine across the jungle canopy. In mid-air, he grabs a delicious yellow banana, peels it with his foot, and rattles his coconut maracas with energetic giggles and ooh-ooh-aah-aah cheers.",
                characterDescriptions = "Baby Monkey Milo, chocolate-brown fur, expressive hazel eyes, yellow neck bandana fluttering in wind.",
                backgroundDescription = "High jungle canopy, golden sunlight filtering through emerald tree leaves, hanging braided vines, butterfly swarms.",
                animationInstructions = "Smooth pendulum vine swinging physics, flips onto a sturdy branch, plays a rapid bongo solo on a hollow log.",
                cameraMovement = "Tracking Arc Shot",
                transitionType = "Cut",
                videoStatus = SceneStatus.READY,
                localThumbnailRes = R.drawable.img_animal_friends
            ),
            StudioScene(
                sceneNumber = 6,
                title = "Baby Giraffe Reaching the Sky",
                startTimeSeconds = 75.0,
                endTimeSeconds = 90.0,
                durationSeconds = 15.0,
                textPrompt = "Baby Giraffe Gigi stretches her graceful neck way up into the highest treetops. She gently nibbles sweet acacia blossoms, strums her flower-carved ukulele, and winks playfully at a family of singing tropical parakeets.",
                characterDescriptions = "Baby Giraffe Gigi, tall sunny yellow coat with caramel floral spots, daisy wreath on head, holding mini wooden ukulele.",
                backgroundDescription = "Top of the ancient acacia tree overlooking the whole vast sunny African savanna, fluffy cotton candy clouds.",
                animationInstructions = "Gigi strums ukulele in time with the gentle 120 BPM rhythm, parakeets bob their heads in unison, gentle breeze.",
                cameraMovement = "Vertical Tilt Up",
                transitionType = "Cross Dissolve",
                videoStatus = SceneStatus.READY,
                localThumbnailRes = R.drawable.img_animal_friends
            ),
            StudioScene(
                sceneNumber = 7,
                title = "Grand Finale & Outro",
                startTimeSeconds = 90.0,
                endTimeSeconds = 110.0,
                durationSeconds = 20.0,
                textPrompt = "Grand finale celebration! All animal friends, joined by butterflies, birds, and forest critters, take a deep synchronized bow. Sparkler fireworks burst in the evening golden-hour sky. A friendly wooden sign lowers with 'LIKE, SHARE & SUBSCRIBE!' as the animal friends wave goodbye with warm smiles.",
                characterDescriptions = "All Animal Friends (Leo, Ellie, Milo, Gigi) plus Ziggy Zebra and Pao Panda standing shoulder-to-shoulder, clapping paws.",
                backgroundDescription = "Twilight sunset jungle stage, sparkling fireflies, floating heart emojis and golden stars, gentle twilight glow.",
                animationInstructions = "Grand finale dance pose, jumping high into freeze-frame jump, friendly waves to the camera, fade to glowing studio logo.",
                cameraMovement = "Slow Pull-Back Crane",
                transitionType = "Fade to Black",
                videoStatus = SceneStatus.READY,
                localThumbnailRes = R.drawable.img_jungle_stage
            )
        )

        return Project(
            id = "proj_master_safari_singalong",
            title = "Animal Friends – Jungle Sing-Along Studio",
            description = "The official 110-second, 120 BPM 3D preschool animated nursery rhyme video project.",
            targetAudience = "Preschoolers (3-5)",
            animationStyle = "3D Cartoon Feature Film",
            language = "English",
            totalDurationSeconds = 110,
            bpm = 120,
            aspectRatio = "16:9 Landscape",
            scenes = scenes,
            audioTrack = audioTrack,
            selectedCharacterIds = listOf("lion", "elephant", "monkey", "giraffe", "zebra", "panda")
        )
    }
}
