package com.xiaoqi.companion.core.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.xiaoqi.companion.core.companion.EmotionState
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Luna's voice engine.
 *
 * Two implementations, one interface:
 *  - AndroidTtsEngine  — zero-cost, offline, always works (built-in TTS)
 *  - FreeTtsEngine     — Luna's real voice (FreeTTS Ava, speed -8), remote
 *
 * The EmotionVoiceMapper turns Aura's emotion state machine into
 * pace/tone so Luna's delivery changes with the mood — Lucia-style.
 */
interface LunaVoiceEngine {
    /** Speak [text] with the mood implied by [emotion]. Resumes when playback finishes. */
    suspend fun speak(text: String, emotion: EmotionState)

    /** Play a pre-generated clip (e.g. a giggle) — used by the LaughTrigger. */
    suspend fun playClip(assetName: String)

    fun shutdown()
}

/** Maps Aura's emotion states to Luna's voice pace/tone (see docs/luna-persona.md). */
data class LunaVoiceProfile(
    val speed: Float,   // 1.0 = normal; HAPPY brighter/faster, TIRED slower/softer
    val pitch: Float,   // 1.0 = normal; playful moments lift it slightly
    val laughChance: Float, // probability of inserting a natural giggle
)

object EmotionVoiceMapper {
    fun profileFor(emotion: EmotionState): LunaVoiceProfile = when (emotion) {
        EmotionState.HAPPY -> LunaVoiceProfile(speed = 1.05f, pitch = 1.08f, laughChance = 0.35f)
        EmotionState.TIRED -> LunaVoiceProfile(speed = 0.85f, pitch = 0.95f, laughChance = 0.10f)
        EmotionState.SEARCHING -> LunaVoiceProfile(speed = 1.0f, pitch = 1.05f, laughChance = 0.20f)
        else -> LunaVoiceProfile(speed = 0.92f, pitch = 1.0f, laughChance = 0.15f) // DEFAULT: warm, soft
    }
}

/** Zero-cost fallback: Android built-in TTS. Works offline, no keys, no network. */
@Singleton
class AndroidTtsEngine @Inject constructor(context: Context) : LunaVoiceEngine {

    private val tts: TextToSpeech = TextToSpeech(context) { status ->
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(java.util.Locale.US)
        }
    }

    override suspend fun speak(text: String, emotion: EmotionState) {
        val profile = EmotionVoiceMapper.profileFor(emotion)
        tts.setSpeechRate(profile.speed)
        tts.setPitch(profile.pitch)
        suspendCoroutine { cont ->
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "luna-${System.currentTimeMillis()}")
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { cont.resume(Unit) }
                @Deprecated("onStart")
                override fun onError(utteranceId: String?) { cont.resume(Unit) }
            })
        }
    }

    override suspend fun playClip(assetName: String) {
        // Built-in TTS can't play arbitrary clips; no-op fallback for the offline path.
    }

    override fun shutdown() { tts.shutdown() }
}
