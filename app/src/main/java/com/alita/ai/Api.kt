package com.alita.ai

import okhttp3.OkHttpClient
import okhttp3.Request

/** Every API key ALiTA can use. Keys are stored encrypted on the device only. */
val API_PROVIDERS = listOf("Gemini", "OpenAI", "ElevenLabs", "DeepSeek", "Claude", "Groq")

/** Connection test. Call from a background thread only. */
object ApiTester {
    private val http = OkHttpClient()

    fun test(provider: String, key: String): String {
        if (key.isBlank()) return "❌ No key saved"
        val req = when (provider) {
            "Gemini" -> Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models?key=$key").build()
            "OpenAI" -> Request.Builder()
                .url("https://api.openai.com/v1/models")
                .header("Authorization", "Bearer $key").build()
            "DeepSeek" -> Request.Builder()
                .url("https://api.deepseek.com/models")
                .header("Authorization", "Bearer $key").build()
            "Groq" -> Request.Builder()
                .url("https://api.groq.com/openai/v1/models")
                .header("Authorization", "Bearer $key").build()
            "Claude" -> Request.Builder()
                .url("https://api.anthropic.com/v1/models")
                .header("x-api-key", key)
                .header("anthropic-version", "2023-06-01").build()
            else -> Request.Builder()
                .url("https://api.elevenlabs.io/v1/user")
                .header("xi-api-key", key).build()
        }
        return try {
            http.newCall(req).execute().use { r ->
                if (r.isSuccessful) "✅ Connected ($provider)" else "❌ HTTP ${r.code} - check the key"
            }
        } catch (e: Exception) {
            "❌ Network error: ${e.message}"
        }
    }
}
