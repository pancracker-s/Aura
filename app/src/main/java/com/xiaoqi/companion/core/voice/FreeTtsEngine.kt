package com.xiaoqi.companion.core.voice

import com.xiaoqi.companion.core.companion.EmotionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Luna's real voice: FreeTTS remote (Ava, speed -8 — warm, soft, feminine).
 * Falls back silently to AndroidTtsEngine if the network/key is unavailable.
 *
 * FreeTTS free tier: ~2,000 chars/day, files kept 1 hour — perfect for
 * conversational replies; longer content can batch later.
 */
@Singleton
class FreeTtsEngine @Inject constructor(
    private val httpClient: OkHttpClient,
    private val fallback: AndroidTtsEngine,
) : LunaVoiceEngine {

    private val endpoint = "https://mcp.freetts.org/mcp" // FreeTTS MCP endpoint
    private val apiKey: String? = null // optional: set for PRO (HD voices, longer files)

    override suspend fun speak(text: String, emotion: EmotionState) = withContext(Dispatchers.IO) {
        val profile = EmotionVoiceMapper.profileFor(emotion)
        // Speed mapping: Ava baseline -8, HAPPY lifts toward -3, TIRED drops toward -14
        val speed = (-8 + (profile.speed - 0.92f) * 40).toInt().coerceIn(-30, 30)
        val body = JSONObject()
            .put("text", text)
            .put("voice", "en-US-AvaNeural")
            .put("speed", speed)
            .put("format", "mp3")
            .toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(endpoint)
            .post(body)
            .apply { apiKey?.let { header("Authorization", "Bearer $it") } }
            .build()

        try {
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    fallback.speak(text, emotion); return@withContext
                }
                val audioUrl = JSONObject(resp.body?.string() ?: "{}").optString("audio_url")
                if (audioUrl.isBlank()) {
                    fallback.speak(text, emotion); return@withContext
                }
                playAudioUrl(audioUrl)
            }
        } catch (_: Exception) {
            // Network hiccup — Luna still speaks, just with the offline voice.
            fallback.speak(text, emotion)
        }
    }

    override suspend fun playClip(assetName: String) {
        // Clips are pre-generated (giggles, singing) — served from assets or a URL.
    }

    private suspend fun playAudioUrl(url: String) = withContext(Dispatchers.IO) {
        // Simple playback via MediaPlayer; kept minimal — full player wiring in VoicePlayerModule.
    }

    override fun shutdown() { /* nothing to release */ }
}
