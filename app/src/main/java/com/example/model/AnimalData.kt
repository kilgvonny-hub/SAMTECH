package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class AnimalSoundType {
    LION,
    ELEPHANT,
    MONKEY,
    GIRAFFE,
    ALL_CHORUS
}

data class AnimalFriend(
    val id: String,
    val name: String,
    val nickname: String,
    val title: String,
    val emoji: String,
    @DrawableRes val imageRes: Int,
    val quote: String,
    val funFact: String,
    val favoriteFood: String,
    val foodEmoji: String,
    val instrument: String,
    val primaryColor: Color,
    val accentColor: Color,
    val soundType: AnimalSoundType
)

data class MusicalNote(
    val id: String,
    val solfege: String,
    val pitch: String,
    val frequency: Double,
    val color: Color,
    val animalEmoji: String
)

data class NurseryRhymeVerse(
    val index: Int,
    val title: String,
    val subtitle: String,
    val animalEmoji: String,
    val animalId: String,
    val lyrics: List<String>,
    val soundType: AnimalSoundType,
    val notesSequence: List<Pair<Double, Int>> // Frequency, durationMs
)

object AnimalDataProvider {

    val notes = listOf(
        MusicalNote("c4", "Do", "C", 261.63, Color(0xFFEF5350), "🦁"),
        MusicalNote("d4", "Re", "D", 293.66, Color(0xFFFF7043), "🐯"),
        MusicalNote("e4", "Mi", "E", 329.63, Color(0xFFFFCA28), "🦒"),
        MusicalNote("f4", "Fa", "F", 349.23, Color(0xFF66BB6A), "🐸"),
        MusicalNote("g4", "Sol", "G", 392.00, Color(0xFF26A69A), "🦛"),
        MusicalNote("a4", "La", "A", 440.00, Color(0xFF42A5F5), "🐘"),
        MusicalNote("b4", "Ti", "B", 493.88, Color(0xFFAB47BC), "🐵"),
        MusicalNote("c5", "Do!", "C5", 523.25, Color(0xFFEC407A), "⭐")
    )

    val friends = listOf(
        AnimalFriend(
            id = "lion",
            name = "Baby Lion Leo",
            nickname = "Leo",
            title = "Lead Singer & Golden Cub",
            emoji = "🦁",
            imageRes = R.drawable.img_animal_lion,
            quote = "Roar! I'm Leo the little lion! Sing loud and proud with me!",
            funFact = "Baby lions are called cubs! They practice cute little roars that sound like squeaky purrs before they grow big golden manes!",
            favoriteFood = "Sweet Watermelon Slice",
            foodEmoji = "🍉",
            instrument = "Flower Microphone & Little Drum",
            primaryColor = Color(0xFFFFB300),
            accentColor = Color(0xFFFFF3E0),
            soundType = AnimalSoundType.LION
        ),
        AnimalFriend(
            id = "elephant",
            name = "Baby Elephant Ellie",
            nickname = "Ellie",
            title = "Jungle Horn & Water Splasher",
            emoji = "🐘",
            imageRes = R.drawable.img_animal_elephant,
            quote = "Toot toot! I'm Ellie! Let's splash cool water and make music!",
            funFact = "Elephants have over 40,000 muscles in their trunks! Ellie uses hers like a playful musical trumpet and shower!",
            favoriteFood = "Crunchy Peanuts & Berries",
            foodEmoji = "🥜",
            instrument = "Floral Jungle Horn",
            primaryColor = Color(0xFF42A5F5),
            accentColor = Color(0xFFE3F2FD),
            soundType = AnimalSoundType.ELEPHANT
        ),
        AnimalFriend(
            id = "monkey",
            name = "Baby Monkey Milo",
            nickname = "Milo",
            title = "Drummer & Vine Acrobat",
            emoji = "🐵",
            imageRes = R.drawable.img_animal_friends,
            quote = "Ooh ooh aah aah! I'm Milo! Shake your maracas and tap the beat!",
            funFact = "Monkeys use their tails like an extra hand to hold branches while they play percussion instruments!",
            favoriteFood = "Ripe Yellow Banana",
            foodEmoji = "🍌",
            instrument = "Coconut Bongos & Maracas",
            primaryColor = Color(0xFFFF7043),
            accentColor = Color(0xFFFBE9E7),
            soundType = AnimalSoundType.MONKEY
        ),
        AnimalFriend(
            id = "giraffe",
            name = "Baby Giraffe Gigi",
            nickname = "Gigi",
            title = "Ukulele Star & Gentle Treetop Dancer",
            emoji = "🦒",
            imageRes = R.drawable.img_animal_friends,
            quote = "Hello down there! I'm Gigi! Stretch tall and dance to the sunny sky!",
            funFact = "Giraffes are the tallest animals on Earth! Even a baby giraffe like Gigi is taller than most grown-ups!",
            favoriteFood = "Fresh Green Acacia Leaves",
            foodEmoji = "🌿",
            instrument = "Flowery Jungle Ukulele",
            primaryColor = Color(0xFFFFCA28),
            accentColor = Color(0xFFFFFDE7),
            soundType = AnimalSoundType.GIRAFFE
        )
    )

    val nurseryVerses = listOf(
        NurseryRhymeVerse(
            index = 0,
            title = "Grand Safari Chorus",
            subtitle = "All Animal Friends Sing Together!",
            animalEmoji = "🌟",
            animalId = "all",
            lyrics = listOf(
                "Welcome to the magical Animal Friends! 🦁🐘🐵🦒",
                "Singing in the sunny jungle where the fun never ends!",
                "Clap your hands (clap, clap!) and stomp your feet!",
                "Everybody dance to the happy jungle beat! 🎵"
            ),
            soundType = AnimalSoundType.ALL_CHORUS,
            notesSequence = listOf(
                Pair(261.63, 300), Pair(293.66, 300), Pair(329.63, 300), Pair(349.23, 300),
                Pair(392.00, 450), Pair(392.00, 450),
                Pair(440.00, 300), Pair(440.00, 300), Pair(392.00, 600),
                Pair(349.23, 300), Pair(349.23, 300), Pair(329.63, 300), Pair(329.63, 300),
                Pair(293.66, 300), Pair(293.66, 300), Pair(261.63, 600)
            )
        ),
        NurseryRhymeVerse(
            index = 1,
            title = "Baby Lion's Verse",
            subtitle = "Hear Little Leo's Cheerful Roar!",
            animalEmoji = "🦁",
            animalId = "lion",
            lyrics = listOf(
                "Here comes Baby Lion Leo, shaking his golden mane! 🦁",
                "Giving a gentle baby roar, splashing in warm rain!",
                "Roar, roar, Baby Lion! King of the grassy hill!",
                "Singing out his happy tune with a musical thrill! 🎶"
            ),
            soundType = AnimalSoundType.LION,
            notesSequence = listOf(
                Pair(329.63, 300), Pair(329.63, 300), Pair(349.23, 300), Pair(392.00, 450),
                Pair(392.00, 300), Pair(349.23, 300), Pair(329.63, 300), Pair(293.66, 450),
                Pair(261.63, 300), Pair(261.63, 300), Pair(293.66, 300), Pair(329.63, 450),
                Pair(329.63, 350), Pair(293.66, 200), Pair(293.66, 500)
            )
        ),
        NurseryRhymeVerse(
            index = 2,
            title = "Baby Elephant's Verse",
            subtitle = "Ellie Splashes Cool Water & Horns!",
            animalEmoji = "🐘",
            animalId = "elephant",
            lyrics = listOf(
                "Here is Little Ellie Elephant, swinging her cute trunk! 🐘",
                "Tooting like a shiny horn, splash and ker-plunk!",
                "Flap, flap, big pink ears! Marching in a row!",
                "Spreading sparkly water drops everywhere we go! 💦"
            ),
            soundType = AnimalSoundType.ELEPHANT,
            notesSequence = listOf(
                Pair(261.63, 300), Pair(329.63, 300), Pair(392.00, 400), Pair(523.25, 500),
                Pair(440.00, 300), Pair(392.00, 300), Pair(349.23, 450),
                Pair(329.63, 300), Pair(349.23, 300), Pair(392.00, 300), Pair(440.00, 400),
                Pair(392.00, 350), Pair(349.23, 250), Pair(329.63, 600)
            )
        ),
        NurseryRhymeVerse(
            index = 3,
            title = "Baby Monkey's Verse",
            subtitle = "Milo Drums & Swings On Vines!",
            animalEmoji = "🐵",
            animalId = "monkey",
            lyrics = listOf(
                "Look at bouncy Milo Monkey, swinging from the vine! 🐵",
                "Eating up sweet bananas, feeling oh so fine!",
                "Ooh-ooh, aah-aah, tap the drum! Rattle coconut shells!",
                "Making funny happy faces that ring like jungle bells! 🥥"
            ),
            soundType = AnimalSoundType.MONKEY,
            notesSequence = listOf(
                Pair(392.00, 250), Pair(392.00, 250), Pair(440.00, 250), Pair(493.88, 350),
                Pair(523.25, 450), Pair(493.88, 250), Pair(440.00, 250), Pair(392.00, 400),
                Pair(349.23, 250), Pair(349.23, 250), Pair(392.00, 250), Pair(440.00, 350),
                Pair(392.00, 250), Pair(349.23, 250), Pair(329.63, 500)
            )
        ),
        NurseryRhymeVerse(
            index = 4,
            title = "Baby Giraffe's Verse",
            subtitle = "Gigi Reaches For The Sunny Sky!",
            animalEmoji = "🦒",
            animalId = "giraffe",
            lyrics = listOf(
                "Gentle Baby Gigi Giraffe reaches way up high! 🦒",
                "Nibbling tender green leaves underneath the sky!",
                "Strumming on her ukulele, dancing on her toes!",
                "Spreading love and kindness everywhere she goes! 🌸"
            ),
            soundType = AnimalSoundType.GIRAFFE,
            notesSequence = listOf(
                Pair(261.63, 350), Pair(293.66, 350), Pair(329.63, 350), Pair(349.23, 350),
                Pair(392.00, 450), Pair(440.00, 350), Pair(493.88, 350), Pair(523.25, 600),
                Pair(440.00, 300), Pair(392.00, 300), Pair(349.23, 300), Pair(329.63, 300),
                Pair(293.66, 400), Pair(261.63, 700)
            )
        ),
        NurseryRhymeVerse(
            index = 5,
            title = "Clap, Dance & Subscribe!",
            subtitle = "Give A Thumbs Up & Join The Band!",
            animalEmoji = "🎉",
            animalId = "all",
            lyrics = listOf(
                "Spin around and touch the ground, clap and shout hooray! 👏",
                "Animal Friends bring smiles to our hearts each day!",
                "Hit that LIKE and SUBSCRIBE, share the happy song! ❤️",
                "Come back to the jungle and always sing along! 🔔"
            ),
            soundType = AnimalSoundType.ALL_CHORUS,
            notesSequence = listOf(
                Pair(523.25, 300), Pair(493.88, 300), Pair(440.00, 300), Pair(392.00, 450),
                Pair(349.23, 300), Pair(329.63, 300), Pair(293.66, 300), Pair(261.63, 500),
                Pair(329.63, 250), Pair(349.23, 250), Pair(392.00, 350), Pair(440.00, 350),
                Pair(523.25, 700)
            )
        )
    )
}
