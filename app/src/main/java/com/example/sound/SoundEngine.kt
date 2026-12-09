package com.example.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * High-performance, zero-latency procedural audio engine for Animal Friends.
 * Uses native AudioTrack for cheerful xylophone, percussion, and animal sounds,
 * paired with TextToSpeech for toddler character voices.
 */
class SoundEngine(private val context: Context) : TextToSpeech.OnInitListener {

    private val sampleRate = 44100
    private val scope = CoroutineScope(Dispatchers.Default)
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {}
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setPitch(1.35f) // Cheerful kid-friendly pitch
            tts?.setSpeechRate(0.95f) // Slightly slower for toddlers
            isTtsReady = true
        }
    }

    fun speak(text: String) {
        if (isTtsReady) {
            tts?.stop()
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "animal_tts")
        }
    }

    fun vibrate(durationMs: Long = 30) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    /**
     * Plays a musical note with warm xylophone / bell harmonics.
     */
    fun playNote(frequency: Double, durationMs: Int = 400) {
        vibrate(20)
        scope.launch {
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)
            val decayRate = 4.0 / numSamples

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val envelope = exp(-i * decayRate)
                // Fundamental + 2nd harmonic + 3rd harmonic for rich marimba/xylophone timbre
                val wave = 0.7 * sin(2 * PI * frequency * t) +
                        0.2 * sin(2 * PI * (frequency * 2) * t) +
                        0.1 * sin(2 * PI * (frequency * 3) * t)
                buffer[i] = (wave * envelope * Short.MAX_VALUE * 0.85).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    fun playAnimalSound(type: com.example.model.AnimalSoundType) {
        when (type) {
            com.example.model.AnimalSoundType.LION -> playLionRoar()
            com.example.model.AnimalSoundType.ELEPHANT -> playElephantTrumpet()
            com.example.model.AnimalSoundType.MONKEY -> playMonkeyChatter()
            com.example.model.AnimalSoundType.GIRAFFE -> playGiraffeHum()
            com.example.model.AnimalSoundType.ALL_CHORUS -> playSparkle()
        }
    }

    /**
     * Sound effect: Baby Lion Roar
     */
    fun playLionRoar() {
        vibrate(60)
        scope.launch {
            val durationMs = 850
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                // Pitch bends from 160Hz down to 95Hz
                val freq = 160.0 - 65.0 * progress
                // Growl vibrato
                val growl = 1.0 + 0.35 * sin(2 * PI * 28.0 * t)
                val envelope = when {
                    progress < 0.15 -> progress / 0.15
                    progress > 0.7 -> (1.0 - progress) / 0.3
                    else -> 1.0
                }
                val wave = (sin(2 * PI * freq * t) + 0.5 * sin(2 * PI * freq * 1.5 * t)) * growl
                buffer[i] = (wave * envelope * Short.MAX_VALUE * 0.5).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(buffer)
        }
    }

    /**
     * Sound effect: Baby Elephant Trumpet
     */
    fun playElephantTrumpet() {
        vibrate(50)
        scope.launch {
            val durationMs = 700
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                // Trumpet pitch swells from 260Hz up to 520Hz
                val freq = 260.0 + 260.0 * sin(progress * PI / 2.0)
                val vibrato = 1.0 + 0.1 * sin(2 * PI * 18.0 * t)
                val envelope = when {
                    progress < 0.2 -> progress / 0.2
                    progress > 0.8 -> (1.0 - progress) / 0.2
                    else -> 1.0
                }
                val wave = (sin(2 * PI * freq * t * vibrato) + 0.4 * sin(2 * PI * freq * 2.0 * t))
                buffer[i] = (wave * envelope * Short.MAX_VALUE * 0.6).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(buffer)
        }
    }

    /**
     * Sound effect: Baby Monkey Chatter
     */
    fun playMonkeyChatter() {
        vibrate(40)
        scope.launch {
            val durationMs = 600
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                // Fast chirping bursts
                val chirpIndex = ((t * 12).toInt()) % 2
                val freq = if (chirpIndex == 0) 950.0 + 400.0 * sin(2 * PI * 40 * t) else 1350.0
                val env = (sin(2 * PI * 12.0 * t) + 1.0) / 2.0
                val wave = sin(2 * PI * freq * t) * env
                buffer[i] = (wave * Short.MAX_VALUE * 0.5).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(buffer)
        }
    }

    /**
     * Sound effect: Baby Giraffe Munch / Gentle Hum
     */
    fun playGiraffeHum() {
        vibrate(30)
        scope.launch {
            val durationMs = 650
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                val freq = 330.0 + 40.0 * sin(2 * PI * 4.0 * t)
                val envelope = sin(progress * PI)
                val wave = sin(2 * PI * freq * t) * 0.8 + sin(2 * PI * (freq * 0.5) * t) * 0.4
                buffer[i] = (wave * envelope * Short.MAX_VALUE * 0.5).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(buffer)
        }
    }

    /**
     * Jungle Drum Thump
     */
    fun playDrum() {
        vibrate(40)
        scope.launch {
            val durationMs = 300
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                val freq = 140.0 * exp(-progress * 8.0) + 45.0
                val envelope = exp(-progress * 10.0)
                val wave = sin(2 * PI * freq * t)
                buffer[i] = (wave * envelope * Short.MAX_VALUE * 0.9).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    /**
     * Hand Clap Sound
     */
    fun playClap() {
        vibrate(25)
        scope.launch {
            val durationMs = 180
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples
                val envelope = exp(-progress * 14.0)
                val noise = (Math.random() * 2.0 - 1.0)
                buffer[i] = (noise * envelope * Short.MAX_VALUE * 0.75).toInt().toShort()
            }
            playPcm(buffer)
        }
    }

    /**
     * Twinkle Sparkle for Stars / Badges
     */
    fun playSparkle() {
        vibrate(30)
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
            for (freq in notes) {
                playNote(freq, 120)
                delay(60)
            }
        }
    }

    /**
     * Party Horn / Whistle
     */
    fun playHorn() {
        vibrate(40)
        scope.launch {
            playNote(440.0, 150)
            delay(100)
            playNote(554.37, 250)
        }
    }

    private fun playPcm(pcmData: ShortArray) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcmData.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcmData, 0, pcmData.size)
            track.play()
            // Release track after playback completes
            scope.launch {
                val delayTime = (pcmData.size.toDouble() / sampleRate * 1000).toLong() + 50
                delay(delayTime)
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }
}
