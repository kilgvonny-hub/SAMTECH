package com.example

import com.example.model.AnimalDataProvider
import com.example.studio.data.DefaultProjectProvider
import com.example.studio.model.CharacterConsistencyRegistry
import com.example.studio.model.StoryGenerationParams
import com.example.studio.service.StoryGeneratorService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun animalFriends_containsAllFourJungleStars() {
        val friends = AnimalDataProvider.friends
        assertEquals(4, friends.size)

        val ids = friends.map { it.id }.toSet()
        assertTrue(ids.contains("lion"))
        assertTrue(ids.contains("elephant"))
        assertTrue(ids.contains("monkey"))
        assertTrue(ids.contains("giraffe"))
    }

    @Test
    fun nurseryVerses_containsAllVersesWithLyrics() {
        val verses = AnimalDataProvider.nurseryVerses
        assertTrue(verses.size >= 5)

        for (verse in verses) {
            assertTrue(verse.lyrics.isNotEmpty())
            assertTrue(verse.notesSequence.isNotEmpty())
            assertNotNull(verse.soundType)
        }
    }

    @Test
    fun xylophoneNotes_scaleHasEightNotes() {
        val notes = AnimalDataProvider.notes
        assertEquals(8, notes.size)
        assertEquals("Do", notes[0].solfege)
        assertEquals("Do!", notes.last().solfege)
    }

    @Test
    fun masterProject_adheresTo110SecondsAnd120BpmSpecification() {
        val project = DefaultProjectProvider.createMasterJungleProject()
        assertEquals(110, project.totalDurationSeconds)
        assertEquals(120, project.bpm)
        assertEquals(7, project.scenes.size)

        // Verify scene timestamps
        assertEquals(0.0, project.scenes[0].startTimeSeconds, 0.01)
        assertEquals(15.0, project.scenes[0].endTimeSeconds, 0.01)
        assertEquals(110.0, project.scenes.last().endTimeSeconds, 0.01)
    }

    @Test
    fun characterConsistency_containsAllSixAnimalProfiles() {
        val chars = CharacterConsistencyRegistry.characters
        assertEquals(6, chars.size)

        val ids = chars.map { it.id }.toSet()
        assertTrue(ids.contains("lion"))
        assertTrue(ids.contains("elephant"))
        assertTrue(ids.contains("monkey"))
        assertTrue(ids.contains("giraffe"))
        assertTrue(ids.contains("zebra"))
        assertTrue(ids.contains("panda"))

        val prompt = CharacterConsistencyRegistry.buildConsistencyPrompt(listOf("lion", "elephant"))
        assertTrue(prompt.contains("Baby Lion Leo"))
        assertTrue(prompt.contains("Baby Elephant Ellie"))
    }

    @Test
    fun storyGeneratorService_generatesCompleteStructuredStory() = runBlocking {
        val service = StoryGeneratorService()
        val params = StoryGenerationParams(
            title = "Savanna Sing-Along",
            numberOfCharacters = 4,
            videoDurationSeconds = 110
        )
        val story = service.generateStory(params)
        assertTrue(story.introduction.isNotBlank())
        assertTrue(story.characterScenes.isNotEmpty())
        assertTrue(story.musicalChorus.isNotBlank())
        assertTrue(story.groupDancing.isNotBlank())
        assertTrue(story.grandFinale.isNotBlank())
        assertTrue(story.outro.isNotBlank())
    }
}
