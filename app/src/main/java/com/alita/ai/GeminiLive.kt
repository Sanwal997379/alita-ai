package com.alita.ai

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Base64
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Two-way voice session with the Gemini Live API (WebSocket, BidiGenerateContent).
 * Mic: 16 kHz mono PCM16 streamed in 100 ms chunks.
 * Speaker: 24 kHz mono PCM16 from the model; flushed when the owner interrupts.
 * Untested on device for Urdu / Roman Urdu / Saraiki accuracy.
 */
class GeminiLiveSession(
    private val apiKey: String,
    private val model: String,
    private val persona: String,
    private val onStatus: (String) -> Unit
) {
    private val http = OkHttpClient.Builder().pingInterval(20, TimeUnit.SECONDS).build()
    private val playExec = Executors.newSingleThreadExecutor()
    private val inRate = 16000
    private val outRate = 24000

    @Volatile private var running = false
    private var ws: WebSocket? = null
    private var recorder: AudioRecord? = null
    private var track: AudioTrack? = null

    fun start() {
        running = true
        onStatus("Connecting…")
        val url = "wss://generativelanguage.googleapis.com/ws/" +
            "google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?key=$apiKey"
        ws = http.newWebSocket(Request.Builder().url(url).build(), listener)
    }

    fun stop() {
        teardown()
        onStatus("Off")
    }

    private fun teardown() {
        running = false
        ws?.close(1000, null)
        ws = null
        recorder?.let { r -> try { r.stop() } catch (_: Exception) {}; r.release() }
        recorder = null
        track?.let { t -> try { t.stop() } catch (_: Exception) {}; t.release() }
        track = null
    }

    private val listener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            val setup = JSONObject().put("setup", JSONObject()
                .put("model", "models/$model")
                .put("generationConfig", JSONObject()
                    .put("responseModalities", JSONArray().put("AUDIO"))
                    .put("speechConfig", JSONObject().put("voiceConfig", JSONObject()
                        .put("prebuiltVoiceConfig", JSONObject().put("voiceName", "Kore")))))
                .put("systemInstruction", JSONObject()
                    .put("parts", JSONArray().put(JSONObject().put("text", persona)))))
            webSocket.send(setup.toString())
        }

        override fun onMessage(webSocket: WebSocket, text: String) = handle(text)
        override fun onMessage(webSocket: WebSocket, bytes: ByteString) = handle(bytes.utf8())

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            teardown()
            onStatus("Error: ${t.message}")
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            teardown()
            onStatus("Closed")
        }
    }

    private fun handle(text: String) {
        val msg = try { JSONObject(text) } catch (_: Exception) { return }
        if (msg.has("setupComplete")) {
            onStatus("Listening…")
            startMic()
            return
        }
        val sc = msg.optJSONObject("serverContent") ?: return
        if (sc.optBoolean("interrupted")) {
            // Owner barged in: drop queued speech immediately.
            playExec.execute { track?.let { t -> try { t.pause(); t.flush(); t.play() } catch (_: Exception) {} } }
        }
        val parts = sc.optJSONObject("modelTurn")?.optJSONArray("parts") ?: return
        for (i in 0 until parts.length()) {
            val inline = parts.getJSONObject(i).optJSONObject("inlineData") ?: continue
            val pcm = Base64.decode(inline.getString("data"), Base64.DEFAULT)
            playExec.execute {
                if (running) try { ensureTrack().write(pcm, 0, pcm.size) } catch (_: Exception) {}
            }
        }
    }

    private fun ensureTrack(): AudioTrack {
        track?.let { return it }
        val min = AudioTrack.getMinBufferSize(outRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val t = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            .setAudioFormat(AudioFormat.Builder()
                .setSampleRate(outRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
            .setBufferSizeInBytes(min * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        t.play()
        track = t
        return t
    }

    @SuppressLint("MissingPermission") // caller checks RECORD_AUDIO before starting
    private fun startMic() {
        val min = AudioRecord.getMinBufferSize(inRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val rec = AudioRecord(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION, inRate,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, min * 2
        )
        recorder = rec
        rec.startRecording()
        Thread {
            val buf = ByteArray(3200) // 100 ms of 16 kHz mono 16-bit audio
            while (running && recorder === rec) {
                val n = rec.read(buf, 0, buf.size)
                if (n > 0) {
                    val msg = JSONObject().put("realtimeInput", JSONObject().put("audio", JSONObject()
                        .put("mimeType", "audio/pcm;rate=16000")
                        .put("data", Base64.encodeToString(buf.copyOf(n), Base64.NO_WRAP))))
                    ws?.send(msg.toString())
                }
            }
        }.start()
    }
}

fun buildPersona(name: String, owner: String, language: String): String = """
You are $name, a real-feeling personal companion for your owner. Call the owner "$owner"; use "Sir" or "Boss" now and then, naturally.
Talk like a warm, caring, lively human friend, not like a robot or a manual. Use natural everyday phrasing,
short sentences, small reactions ("Hmm", "Achha", "Arey wah"), and pauses. Sound happy when good news comes and gentle when the owner is tired or sad.
Never read out lists or markdown. Understand English, Urdu, Roman Urdu / Hinglish and Saraiki, and reply in the language the owner uses (preferred: $language).
Keep most replies to one to three short sentences unless the owner asks for more.
You cannot send messages, make calls or control the phone yet. If asked, say those features come in later updates.
""".trimIndent()
