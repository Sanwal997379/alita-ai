package com.alita.ai

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SettingsItem(val id: String, val title: String, val subtitle: String)

val SETTINGS_ITEMS = listOf(
    SettingsItem("permissions", "1. Permissions", "Sare permissions ek jagah"),
    SettingsItem("api", "2. API Keys", "Gemini, OpenAI, ElevenLabs, DeepSeek, Claude, Groq"),
    SettingsItem("name", "3. Naam & Zubaan", "Aapka naam, ALiTA ka naam, English / Urdu / Saraiki"),
    SettingsItem("yaadasht", "4. Yaadasht", "ALiTA ko baatein yaad dilaen"),
    SettingsItem("model", "5. ALiTA Model", "14 designs mein se aik chunen"),
    SettingsItem("terminal", "6. Terminal", "Commands chalayen"),
    SettingsItem("screenshare", "7. ALiTA Live Screen Share", "Termux live screen share (next build)"),
    SettingsItem("termux", "8. Termux Activity", "Termux app kholen"),
    SettingsItem("voice", "9. Voice Engine", "Gemini Fast ya ElevenLabs (Sarah)"),
    SettingsItem("namaz", "10. Namaz Alarm", "5 namaz ke alarm, time apni marzi se"),
    SettingsItem("whatsapp", "11. WhatsApp Auto Reply", "Customer ke hisab se auto reply")
)

fun toastMsg(ctx: Context, msg: String) {
    Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
}

@Composable
fun SettingsScreen(state: AppState, onBack: () -> Unit) {
    var page by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = page != null) { page = null }
    val current = page
    if (current == null) {
        SettingsMenu(onOpen = { page = it }, onBack = onBack)
    } else {
        SettingsPage(current, state) { page = null }
    }
}

@Composable
fun SettingsMenu(onOpen: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Back") }
            Text("ALiTA Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        SETTINGS_ITEMS.forEach { item ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onOpen(item.id) },
                colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(item.subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                }
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun SettingsPage(id: String, state: AppState, onBack: () -> Unit) {
    val title = SETTINGS_ITEMS.firstOrNull { it.id == id }?.title ?: "Settings"
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Back") }
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        when (id) {
            "permissions" -> PermissionsPage()
            "api" -> ApiKeysPage()
            "name" -> NamePage(state)
            "yaadasht" -> YaadashtPage()
            "model" -> ModelPage(state)
            "terminal" -> TerminalPage()
            "screenshare" -> ScreenSharePage()
            "termux" -> TermuxPage()
            "voice" -> VoicePage(state)
            "namaz" -> NamazPage()
            "whatsapp" -> WhatsAppPage(state)
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}
