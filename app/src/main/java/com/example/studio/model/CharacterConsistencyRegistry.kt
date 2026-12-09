package com.example.studio.model

import com.example.R

object CharacterConsistencyRegistry {

    val characters = listOf(
        CharacterProfile(
            id = "lion",
            name = "Baby Lion Leo",
            nickname = "Leo",
            role = "Lead Singer & Little King",
            emoji = "🦁",
            imageRes = R.drawable.img_animal_lion,
            furColor = "Warm golden-amber cub fur with soft cream muzzle and white tummy",
            facialFeatures = "Big sparkly amber eyes, tiny button nose, sweet chubby cheeks with light whiskers",
            bodyProportions = "Chubby toddler proportions, oversized paws, small fluffy tuft tail",
            clothingAccessories = "A braided green tropical leaf crown and a yellow flower microphone",
            animationStyle = "Playful 3D animation, bouncy fur physics, Pixar-style expressive facial rig",
            favoriteInstrument = "Flower Microphone & Little Jungle Drum",
            signatureMove = "Golden Mane Shake & Gentle Baby Roar"
        ),
        CharacterProfile(
            id = "elephant",
            name = "Baby Elephant Ellie",
            nickname = "Ellie",
            role = "Horn Player & Water Splasher",
            emoji = "🐘",
            imageRes = R.drawable.img_animal_elephant,
            furColor = "Soft pastel sky-blue skin with gentle pink-blushed cheeks and inner ears",
            facialFeatures = "Huge warm brown smiling eyes, curvy happy trunk, gentle smile lines",
            bodyProportions = "Round cuddly body, adorable wide floppy ears, plump toddler legs",
            clothingAccessories = "A vibrant tropical hibiscus flower garland around her neck",
            animationStyle = "Smooth 3D cartoon style, buoyant water splash particle physics, joyful ear flaps",
            favoriteInstrument = "Floral Jungle Horn & Trunk Trumpet",
            signatureMove = "Rainbow Water Shower & Ear Flap Dance"
        ),
        CharacterProfile(
            id = "monkey",
            name = "Baby Monkey Milo",
            nickname = "Milo",
            role = "Drummer & Vine Acrobat",
            emoji = "🐵",
            imageRes = R.drawable.img_animal_friends,
            furColor = "Warm milk-chocolate brown coat with soft peach face, ears, and hands",
            facialFeatures = "Mischievous wide grin, big round hazel eyes, curly tuft of brown hair on head",
            bodyProportions = "Agile toddler build, long expressive curly tail, bouncy spring in his step",
            clothingAccessories = "A sunny yellow neck bandana with white polka dots",
            animationStyle = "Snappy kinetic 3D animation, acrobatic swinging arcs, expressive hand gestures",
            favoriteInstrument = "Coconut Bongos & Seed Shakers",
            signatureMove = "Vine Loop-de-loop & Tail Drumming"
        ),
        CharacterProfile(
            id = "giraffe",
            name = "Baby Giraffe Gigi",
            nickname = "Gigi",
            role = "Ukulele Star & Gentle Treetop Dancer",
            emoji = "🦒",
            imageRes = R.drawable.img_animal_friends,
            furColor = "Sunny golden-yellow coat with soft rounded caramel-brown floral spots",
            facialFeatures = "Dreamy large doe eyes with long soft lashes, small velvety ossicones on head",
            bodyProportions = "Slender tall neck with gentle curves, long graceful legs, dainty hooves",
            clothingAccessories = "A pastel daisy flower wreath resting gently on her head",
            animationStyle = "Graceful fluid 3D motions, gentle swaying neck physics, floating flower petals",
            favoriteInstrument = "Carved Wooden Ukulele with flower strap",
            signatureMove = "Tiptoe Twirl & High Leaf Strumming"
        ),
        CharacterProfile(
            id = "zebra",
            name = "Baby Zebra Ziggy",
            nickname = "Ziggy",
            role = "Xylophone Virtuoso & Rhythm Tapper",
            emoji = "🦓",
            imageRes = R.drawable.img_animal_lion,
            furColor = "Pristine chalk-white coat with bold dark chocolate-espresso stripes",
            facialFeatures = "Curious sparkling dark eyes, velvety grey muzzle, upright spiky striped mane",
            bodyProportions = "Sturdy playful foal proportions, bouncy trot, swishing black-tufted tail",
            clothingAccessories = "A bright turquoise bowtie and yellow wrist sweatbands",
            animationStyle = "Crisp rhythmic 3D step animation, tap-dancing hoof effects, musical spark trails",
            favoriteInstrument = "Rainbow Key Jungle Xylophone",
            signatureMove = "Hoof Tap Shuffle & Stripe Spin"
        ),
        CharacterProfile(
            id = "panda",
            name = "Baby Panda Pao",
            nickname = "Pao",
            role = "Bamboo Flutist & Friendly Tumbler",
            emoji = "🐼",
            imageRes = R.drawable.img_animal_elephant,
            furColor = "Fluffy pearl-white coat with velvety black patches over eyes, ears, and limbs",
            facialFeatures = "Gentle teardrop eye patches, joyful button eyes, cute pink tongue sticking out",
            bodyProportions = "Super round roly-poly body, short stubby legs, plush teddy-bear softness",
            clothingAccessories = "A soft jade-green bamboo leaf sash around his shoulder",
            animationStyle = "Gentle bouncy tumble physics, soft fur shading, relaxed playful swaying",
            favoriteInstrument = "Sweet Tone Bamboo Pan Flute",
            signatureMove = "Somersault Roll & Sweet Flute Solo"
        )
    )

    fun getCharacterById(id: String): CharacterProfile? {
        return characters.find { it.id == id }
    }

    /**
     * Builds a comprehensive consistency prompt injection to append to any scene generation prompt.
     */
    fun buildConsistencyPrompt(characterIds: List<String>): String {
        val selected = characters.filter { characterIds.contains(it.id) }
        val builder = StringBuilder("CHARACTER VISUAL CONSISTENCY MANDATES:\n")
        selected.forEach { char ->
            builder.append("- ${char.name} (${char.emoji}): ${char.furColor}; ${char.facialFeatures}; ${char.bodyProportions}; Wearing ${char.clothingAccessories}. Animation: ${char.animationStyle}.\n")
        }
        builder.append("Style Directive: Unified 3D preschool animated movie aesthetic, vibrant soft lighting, cohesive volumetric look, no realistic or uncanny shifts.")
        return builder.toString()
    }
}
