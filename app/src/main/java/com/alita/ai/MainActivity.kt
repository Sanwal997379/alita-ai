package com.alita.ai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = AppState(this)
        setContent { AlitaRoot(state) }
    }
}

@Composable
fun AlitaRoot(state: AppState) {
    val ctx = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var screen by remember { mutableStateOf("main") }
    var status by remember { mutableStateOf("Off") }
    var session by remember { mutableStateOf<GeminiLiveSession?>(null) }
    val voiceOn = session != null

    val theme = ALITA_THEMES[state.theme.coerceIn(0, ALITA_THEMES.lastIndex)]
    val accent = Color(theme.accent)
    val colors = darkColorScheme(
        primary = accent,
        background = Color(theme.bg),
        surface = Color(theme.bg),
        onBackground = Color.White,
        onSurface = Color.White
    )

    fun startVoice() {
        val key = SecureKeys.get(ctx, "Gemini")
        if (key.isBlank()) {
            status = "Gemini API key missing - Settings me save karein"
            return
        }
        val s = GeminiLiveSession(key, state.liveModel, buildPersona(state.name, state.ownerName, state.language)) { msg ->
            mainHandler.post { status = msg }
        }
        session = s
        s.start()
    }

    fun stopVoice() {
        session?.stop()
        session = null
    }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startVoice() else status = "Microphone permission denied"
    }

    fun toggleVoice() {
        if (voiceOn) {
            stopVoice()
        } else if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED) {
            startVoice()
        } else {
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) { onDispose { session?.stop() } }

    MaterialTheme(colorScheme = colors) {
        BackHandler(enabled = screen != "main") { screen = "main" }
        if (screen == "settings") {
            SettingsScreen(state) { screen = "main" }
        } else {
            MainScreen(
                state = state,
                accent = accent,
                bg = Color(theme.bg),
                status = status,
                voiceOn = voiceOn,
                onToggle = { toggleVoice() },
                onSettings = { screen = "settings" }
            )
        }
    }
}

@Composable
fun MainScreen(
    state: AppState,
    accent: Color,
    bg: Color,
    status: String,
    voiceOn: Boolean,
    onToggle: () -> Unit,
    onSettings: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black, bg, Color.Black)))) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onSettings) { Text("Settings") }
            }
            Spacer(Modifier.height(12.dp))
            // Living avatar: gentle breathing, glow pulse and slow float, so she never looks frozen.
            val breathe = rememberInfiniteTransition(label = "alita-breathe")
            val scale by breathe.animateFloat(
                initialValue = 0.97f, targetValue = 1.03f,
                animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "scale"
            )
            val glow by breathe.animateFloat(
                initialValue = 0.25f, targetValue = 0.7f,
                animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
                label = "glow"
            )
            val floatY by breathe.animateFloat(
                initialValue = -6f, targetValue = 6f,
                animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "float"
            )
            Box(
                Modifier
                    .size(190.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale; translationY = floatY }
                    .drawBehind {
                        drawCircle(color = accent.copy(alpha = glow), radius = size.minDimension / 2f)
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.alita_logo),
                    contentDescription = "ALiTA logo",
                    modifier = Modifier.size(170.dp)
                )
            }
            Text(state.name, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = accent)
            Text("Your Voice, My World", color = Color.White.copy(alpha = 0.7f))

            Spacer(Modifier.weight(1f))
            Text(status, color = Color.White)
            Spacer(Modifier.height(16.dp))

            Box(
                Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(if (voiceOn) accent else accent.copy(alpha = 0.25f))
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                Text(if (voiceOn) "■" else "🎤", fontSize = 40.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Voice ", color = Color.White)
                Switch(checked = voiceOn, onCheckedChange = { onToggle() })
                Text(if (voiceOn) " ON" else " OFF", color = accent)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Urdu · Roman Urdu · English · Saraiki",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
