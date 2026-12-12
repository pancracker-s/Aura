package com.xiaoqi.companion.core.voice

import com.xiaoqi.companion.core.companion.EmotionState
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Luna's signature laugh — the aliveness spark.
 *
 * Two-track design (see docs/luna-persona.md):
 *  1. Clip library: pre-generated giggle variants in assets/laughs/,
 *     chosen by mood — bright giggle for happy moments, soft for teasing.
 *  2. Live generation: when a nonverbal-capable TTS is available, a giggle
 *     can be inserted inline (e.g. "...heh, okay~") — the clip library is the
 *     reliable fallback so Luna ALWAYS has a laugh, even offline.
 */
@Singleton
class LaughTrigger @Inject constructor(
    private val voiceEngine: LunaVoiceEngine,
) {
    enum class Giggle { BRIGHT, SOFT, GENTLE, MISCHIEVOUS }

    private val library = mapOf(
        Giggle.BRIGHT to "laughs/giggle_bright.mp3",
        Giggle.SOFT to "laughs/giggle_soft.mp3",
        Giggle.GENTLE to "laughs/giggle_gentle.mp3",
        Giggle.MISCHIEVOUS to "laughs/giggle_mischievous.mp3",
    )

    /**
     * Decide whether Luna laughs at this moment, and which giggle fits.
     * Called from CompanionRuntime after a reply is generated.
     */
    suspend fun maybeLaugh(emotion: EmotionState, replyText: String): Boolean {
        val profile = EmotionVoiceMapper.profileFor(emotion)
        if (Random.nextDouble() > profile.laughChance) return false

        // Mood → giggle character
        val giggle = when (emotion) {
            EmotionState.HAPPY -> Giggle.BRIGHT
            EmotionState.TIRED -> Giggle.GENTLE
            EmotionState.SEARCHING -> Giggle.MISCHIEVOUS
            else -> if (replyText.contains("?")) Giggle.MISCHIEVOUS else Giggle.SOFT
        }

        voiceEngine.playClip(library.getValue(giggle))
        return true
    }
}
