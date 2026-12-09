package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AnimalDataProvider
import com.example.model.AnimalFriend
import com.example.model.AnimalSoundType
import com.example.model.MusicalNote
import com.example.model.NurseryRhymeVerse
import com.example.sound.SoundEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimalFriendsUiState(
    val currentTab: Int = 0,
    val isPlayingRhyme: Boolean = false,
    val currentVerseIndex: Int = 0,
    val activeLyricLineIndex: Int = 0,
    val activeNotePitch: String? = null,
    val tempoMultiplier: Float = 1.0f,
    val isAutoPlay: Boolean = true,
    val isLiked: Boolean = false,
    val isSubscribed: Boolean = false,
    val likeCount: Int = 1248,
    val totalClaps: Int = 0,
    val selectedFriend: AnimalFriend? = null,
    val friendHappiness: Map<String, Int> = mapOf("lion" to 80, "elephant" to 85, "monkey" to 90, "giraffe" to 85),
    // Quiz state
    val quizTarget: AnimalFriend = AnimalDataProvider.friends[0],
    val quizOptions: List<AnimalFriend> = AnimalDataProvider.friends.shuffled(),
    val quizScore: Int = 0,
    val quizStreak: Int = 0,
    val quizFeedback: String? = null,
    val isQuizAnsweredCorrectly: Boolean = false,
    // Feeding game
    val feedHungryAnimal: AnimalFriend = AnimalDataProvider.friends[0],
    val feedFeedback: String? = null,
    // Band state
    val lastPlayedSolfege: String? = null,
    val recordedNotes: List<MusicalNote> = emptyList(),
    val isRecording: Boolean = false,
    // Toddler Lock
    val isToddlerLock: Boolean = false,
    val confettiTrigger: Int = 0
)

class AnimalFriendsViewModel(application: Application) : AndroidViewModel(application) {

    val soundEngine = SoundEngine(application.applicationContext)

    private val _uiState = MutableStateFlow(AnimalFriendsUiState())
    val uiState: StateFlow<AnimalFriendsUiState> = _uiState.asStateFlow()

    private var rhymePlaybackJob: Job? = null

    init {
        startNewQuizRound()
    }

    fun selectTab(tabIndex: Int) {
        soundEngine.vibrate(25)
        _uiState.update { it.copy(currentTab = tabIndex) }
    }

    fun toggleRhymePlayback() {
        if (_uiState.value.isPlayingRhyme) {
            stopRhyme()
        } else {
            playRhyme()
        }
    }

    fun setVerseIndex(index: Int) {
        val clamped = index.coerceIn(0, AnimalDataProvider.nurseryVerses.size - 1)
        _uiState.update { it.copy(currentVerseIndex = clamped, activeLyricLineIndex = 0) }
        if (_uiState.value.isPlayingRhyme) {
            playRhyme()
        }
    }

    fun playRhyme() {
        rhymePlaybackJob?.cancel()
        _uiState.update { it.copy(isPlayingRhyme = true) }

        rhymePlaybackJob = viewModelScope.launch {
            val currentVerse = AnimalDataProvider.nurseryVerses[_uiState.value.currentVerseIndex]

            // Play animal character sound intro
            when (currentVerse.soundType) {
                AnimalSoundType.LION -> soundEngine.playLionRoar()
                AnimalSoundType.ELEPHANT -> soundEngine.playElephantTrumpet()
                AnimalSoundType.MONKEY -> soundEngine.playMonkeyChatter()
                AnimalSoundType.GIRAFFE -> soundEngine.playGiraffeHum()
                AnimalSoundType.ALL_CHORUS -> soundEngine.playSparkle()
            }
            delay(500)

            val notes = currentVerse.notesSequence
            val totalNotes = notes.size
            val tempo = _uiState.value.tempoMultiplier

            for ((i, notePair) in notes.withIndex()) {
                if (!_uiState.value.isPlayingRhyme) break

                val (freq, durationMs) = notePair
                val adjustedDuration = (durationMs / tempo).toInt()

                // Calculate which lyric line is highlighted
                val lineIndex = ((i.toFloat() / totalNotes) * currentVerse.lyrics.size).toInt()
                    .coerceIn(0, currentVerse.lyrics.size - 1)

                _uiState.update {
                    it.copy(
                        activeLyricLineIndex = lineIndex,
                        activeNotePitch = "${freq.toInt()}Hz"
                    )
                }

                soundEngine.playNote(freq, adjustedDuration)
                delay(adjustedDuration.toLong())
            }

            // Verse finished
            _uiState.update { it.copy(activeNotePitch = null) }
            delay(400)

            if (_uiState.value.isAutoPlay) {
                val nextIndex = (_uiState.value.currentVerseIndex + 1) % AnimalDataProvider.nurseryVerses.size
                _uiState.update { it.copy(currentVerseIndex = nextIndex, activeLyricLineIndex = 0) }
                playRhyme()
            } else {
                _uiState.update { it.copy(isPlayingRhyme = false) }
            }
        }
    }

    fun stopRhyme() {
        rhymePlaybackJob?.cancel()
        _uiState.update { it.copy(isPlayingRhyme = false, activeNotePitch = null) }
    }

    fun setTempo(tempo: Float) {
        soundEngine.vibrate(20)
        _uiState.update { it.copy(tempoMultiplier = tempo) }
        if (_uiState.value.isPlayingRhyme) {
            playRhyme()
        }
    }

    fun toggleAutoPlay() {
        soundEngine.vibrate(20)
        _uiState.update { it.copy(isAutoPlay = !it.isAutoPlay) }
    }

    fun toggleLike() {
        soundEngine.playSparkle()
        _uiState.update {
            val newLiked = !it.isLiked
            it.copy(
                isLiked = newLiked,
                likeCount = if (newLiked) it.likeCount + 1 else it.likeCount - 1,
                confettiTrigger = it.confettiTrigger + 1
            )
        }
    }

    fun toggleSubscribe() {
        soundEngine.playHorn()
        _uiState.update {
            val newSub = !it.isSubscribed
            it.copy(
                isSubscribed = newSub,
                confettiTrigger = it.confettiTrigger + 1
            )
        }
    }

    fun clapHands() {
        soundEngine.playClap()
        _uiState.update {
            it.copy(
                totalClaps = it.totalClaps + 1,
                confettiTrigger = it.confettiTrigger + 1
            )
        }
    }

    fun selectFriend(friend: AnimalFriend?) {
        soundEngine.vibrate(20)
        _uiState.update { it.copy(selectedFriend = friend) }
    }

    fun playAnimalSound(type: AnimalSoundType) {
        when (type) {
            AnimalSoundType.LION -> soundEngine.playLionRoar()
            AnimalSoundType.ELEPHANT -> soundEngine.playElephantTrumpet()
            AnimalSoundType.MONKEY -> soundEngine.playMonkeyChatter()
            AnimalSoundType.GIRAFFE -> soundEngine.playGiraffeHum()
            AnimalSoundType.ALL_CHORUS -> soundEngine.playSparkle()
        }
    }

    fun speakFriendQuote(friend: AnimalFriend) {
        soundEngine.speak(friend.quote)
    }

    fun feedFriend(friend: AnimalFriend) {
        soundEngine.playSparkle()
        _uiState.update { state ->
            val cur = state.friendHappiness[friend.id] ?: 80
            val updated = (cur + 10).coerceAtMost(100)
            state.copy(
                friendHappiness = state.friendHappiness + (friend.id to updated),
                confettiTrigger = state.confettiTrigger + 1
            )
        }
        soundEngine.speak("Yummy ${friend.favoriteFood}! Thank you!")
    }

    fun tickleFriend(friend: AnimalFriend) {
        playAnimalSound(friend.soundType)
        soundEngine.speak("Tee-hee! That tickles!")
        _uiState.update { it.copy(confettiTrigger = it.confettiTrigger + 1) }
    }

    // Band interactions
    fun playXylophoneKey(note: MusicalNote) {
        soundEngine.playNote(note.frequency, 400)
        _uiState.update { state ->
            val newRecorded = if (state.isRecording) state.recordedNotes + note else state.recordedNotes
            state.copy(lastPlayedSolfege = note.solfege, recordedNotes = newRecorded)
        }
    }

    fun playDrumPad() {
        soundEngine.playDrum()
    }

    fun playClapPad() {
        soundEngine.playClap()
    }

    fun playHornPad() {
        soundEngine.playHorn()
    }

    fun playShakerPad() {
        soundEngine.playMonkeyChatter()
    }

    fun toggleRecording() {
        soundEngine.vibrate(30)
        _uiState.update {
            if (!it.isRecording) {
                it.copy(isRecording = true, recordedNotes = emptyList())
            } else {
                it.copy(isRecording = false)
            }
        }
    }

    fun playRecordedMelody() {
        val notes = _uiState.value.recordedNotes
        if (notes.isEmpty()) {
            soundEngine.speak("Tap the keys to record your tune first!")
            return
        }
        viewModelScope.launch {
            for (note in notes) {
                soundEngine.playNote(note.frequency, 300)
                _uiState.update { it.copy(lastPlayedSolfege = note.solfege) }
                delay(320)
            }
            _uiState.update { it.copy(lastPlayedSolfege = null) }
        }
    }

    // Quiz Game
    fun startNewQuizRound() {
        val target = AnimalDataProvider.friends.random()
        val others = AnimalDataProvider.friends.filter { it.id != target.id }.shuffled().take(2)
        val options = (others + target).shuffled()
        _uiState.update {
            it.copy(
                quizTarget = target,
                quizOptions = options,
                quizFeedback = null,
                isQuizAnsweredCorrectly = false
            )
        }
        playAnimalSound(target.soundType)
    }

    fun replayQuizSound() {
        playAnimalSound(_uiState.value.quizTarget.soundType)
    }

    fun answerQuiz(chosen: AnimalFriend) {
        val target = _uiState.value.quizTarget
        if (chosen.id == target.id) {
            soundEngine.playSparkle()
            soundEngine.speak("Super! That is ${target.name}!")
            _uiState.update {
                it.copy(
                    quizScore = it.quizScore + 10,
                    quizStreak = it.quizStreak + 1,
                    quizFeedback = "🌟 Hooray! That's ${target.name}! 🌟",
                    isQuizAnsweredCorrectly = true,
                    confettiTrigger = it.confettiTrigger + 1
                )
            }
            viewModelScope.launch {
                delay(1800)
                startNewQuizRound()
            }
        } else {
            soundEngine.playDrum()
            soundEngine.speak("Try again! Listen closely!")
            _uiState.update {
                it.copy(
                    quizStreak = 0,
                    quizFeedback = "Oops! Listen closely to the sound again! 👂"
                )
            }
        }
    }

    // Feeding Adventure
    fun feedSnackToAnimal(friend: AnimalFriend) {
        val currentTarget = _uiState.value.feedHungryAnimal
        if (friend.id == currentTarget.id) {
            soundEngine.playSparkle()
            feedFriend(friend)
            _uiState.update {
                it.copy(
                    feedFeedback = "Mmm! ${friend.name} loved the ${friend.favoriteFood}! 😋",
                    feedHungryAnimal = AnimalDataProvider.friends.random()
                )
            }
        } else {
            soundEngine.vibrate(30)
            _uiState.update {
                it.copy(feedFeedback = "Oops! ${currentTarget.name} is the hungry one! Give food to ${currentTarget.emoji}")
            }
        }
    }

    fun toggleToddlerLock() {
        soundEngine.vibrate(40)
        _uiState.update { it.copy(isToddlerLock = !it.isToddlerLock) }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
