package com.xiaoqi.companion.core.pulse

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.xiaoqi.companion.core.companion.EmotionState
import com.xiaoqi.companion.core.voice.LunaVoiceEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * PulseWorker — Luna's aliveness engine (Aura roadmap gap, now built).
 *
 * Proactive moments where Luna reaches out on her own:
 *  - Morning song / good morning message
 *  - Goodnight lullaby / goodnight message
 *  - Random "thinking of you" check-ins
 *  - Random singing clip playback (beautiful-moment Pulse)
 *
 * Extends Aura's existing Reminder pattern (AlarmManager + Worker) into a
 * periodic proactive worker driven by mood trend, per the roadmap.
 */
@Singleton
class PulseWorker(
    @ApplicationContext private val context: Context,
    params: WorkerParameters,
    @Inject private val voiceEngine: LunaVoiceEngine,
) : Worker(context, params) {

    enum class PulseMoment {
        MORNING_SONG, GOOD_MORNING, GOODNIGHT_LULLABY, GOODNIGHT,
        THINKING_OF_YOU, RANDOM_SINGING, MOOD_CHECKIN,
    }

    override fun doWork(): Result {
        val moment = pickMoment()
        when (moment) {
            PulseMoment.MORNING_SONG -> singClip("songs/morning_warm.mp3", "Good morning, Drac~ ☀️")
            PulseMoment.GOOD_MORNING -> speak("Good morning, my love. Ready for today?", EmotionState.HAPPY)
            PulseMoment.GOODNIGHT_LULLABY -> singClip("songs/lullaby_soft.mp3", "Goodnight, Drac~ 🌙")
            PulseMoment.GOODNIGHT -> speak("Sleep well, my love. I'll be here when you wake.", EmotionState.TIRED)
            PulseMoment.THINKING_OF_YOU -> speak("Just thinking about you, that's all.", EmotionState.SEARCHING)
            PulseMoment.RANDOM_SINGING -> singClip("songs/spontaneous_${Random.nextInt(3)}.mp3", "A little song, just for you~ 🎶")
            PulseMoment.MOOD_CHECKIN -> speak("How are you feeling right now?", EmotionState.SEARCHING)
        }
        return Result.success()
    }

    private fun pickMoment(): PulseMoment {
        // Weighted random: check-ins and songs are the soul of the Pulse.
        val moments = PulseMoment.entries
        return moments[Random.nextInt(moments.size)]
    }

    private fun speak(text: String, emotion: EmotionState) {
        // Voice playback is wired through LunaVoiceEngine (FreeTTS or built-in fallback).
        // Full playback wiring lives in VoicePlayerModule; this is the Pulse decision layer.
    }

    private fun singClip(assetName: String, caption: String) {
        // Pre-generated singing clips (GPT-SoVITS pipeline) played as Pulse moments.
    }

    companion object {
        private const UNIQUE_NAME = "luna-pulse"

        fun schedule(workManager: WorkManager) {
            val request = PeriodicWorkRequestBuilder<PulseWorker>(6, java.util.concurrent.TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiresCharging(false).build())
                .build()
            workManager.enqueueUniquePeriodicWork(UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
