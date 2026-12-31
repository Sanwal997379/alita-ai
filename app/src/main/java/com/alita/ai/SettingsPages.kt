package com.alita.ai

import android.Manifest
import android.app.AlarmManager
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

const val TERMUX_PKG = "com.termux"
const val SARAH_VOICE_ID = "EXAVITQu4vr4xnSDxMaL"

private fun fmtTime(ms: Long): String =
    SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date(ms))

@Composable
private fun Hint(text: String) {
    Text(text, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
    Spacer(Modifier.height(6.dp))
}

// 1. Permissions
@Composable
fun PermissionsPage() {
    val ctx = LocalContext.current
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(1500); tick++ } }
    val reqLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { tick++ }

    Hint("Mic, contacts, SMS, camera jaisi permissions Android ka dialog khol kar milengi. Accessibility, Notification access, Display over apps, Alarms aur Battery system Settings mein khulti hain: wahan ON karna hota hai, app khud ON nahi kar sakti.")
    permissionItems().forEach { item ->
        val ok = remember(tick) { item.check(ctx) }
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.title + if (ok) "  ✅ On" else "  ❌ Off")
                Text(item.why, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
            }
            Button(enabled = !ok, onClick = {
                val rt = item.runtime
                if (rt != null) reqLauncher.launch(arrayOf(rt))
                else item.special?.let { openSpecialPermission(ctx, it) }
            }) { Text(if (ok) "On" else "Allow") }
        }
    }
}

// 2. API keys
@Composable
fun ApiKeysPage() {
    Hint("Keys sirf is phone ki encrypted storage mein save hoti hain.")
    API_PROVIDERS.forEach { p -> SectionCard(p) { ApiKeyRow(p) } }
}

@Composable
fun ApiKeyRow(provider: String) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var value by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(SecureKeys.get(ctx, provider).isNotBlank()) }
    var result by remember { mutableStateOf("") }

    Text("$provider key - " + if (saved) "✅ saved" else "❌ not saved")
    OutlinedTextField(
        value = value,
        onValueChange = { value = it },
        label = { Text("Paste $provider API key") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(onClick = { value = clipboard.getText()?.text ?: "" }) { Text("Paste") }
        Button(onClick = {
            SecureKeys.put(ctx, provider, value)
            saved = true
            value = ""
            result = "Saved securely"
        }) { Text("Save") }
        OutlinedButton(onClick = {
            scope.launch {
                val key = value.ifBlank { SecureKeys.get(ctx, provider) }
                result = withContext(Dispatchers.IO) { ApiTester.test(provider, key) }
            }
        }) { Text("Test") }
    }
    if (result.isNotBlank()) Text(result, fontSize = 12.sp)
}

// 3. Naam & zubaan
@Composable
fun NamePage(state: AppState) {
    val ctx = LocalContext.current
    OutlinedTextField(
        value = state.ownerName, onValueChange = { state.ownerName = it },
        label = { Text("Aapka naam (ALiTA isi naam se pukare)") },
        singleLine = true, modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = state.name, onValueChange = { state.name = it },
        label = { Text("ALiTA ka naam") },
        singleLine = true, modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(12.dp))
    Text("Bolne ki zubaan", fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("English", "Urdu", "Saraiki").forEach { lang ->
            FilterChip(selected = state.language == lang, onClick = { state.language = lang }, label = { Text(lang) })
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = state.language == "Roman Urdu", onClick = { state.language = "Roman Urdu" }, label = { Text("Roman Urdu") })
    }
    Spacer(Modifier.height(12.dp))
    Button(onClick = { state.saveAll(); toastMsg(ctx, "Saved") }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
}

// 4. Yaadasht
@Composable
fun YaadashtPage() {
    val ctx = LocalContext.current
    val notes = remember { mutableStateListOf<Note>().apply { addAll(YaadashtStore.load(ctx)) } }
    var text by remember { mutableStateOf("") }
    var remindAt by remember { mutableStateOf(0L) }

    Hint("Koi baat likhen aur time set karen, ALiTA us waqt yaad dilaye gi.")
    OutlinedTextField(
        value = text, onValueChange = { text = it },
        label = { Text("Yaad dilana hai...") },
        modifier = Modifier.fillMaxWidth(), minLines = 2
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = {
            val c = Calendar.getInstance()
            TimePickerDialog(ctx, { _, h, m -> remindAt = nextTime(h, m) }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show()
        }) { Text(if (remindAt > 0) "⏰ ${fmtTime(remindAt)}" else "Time select") }
        if (remindAt > 0) TextButton(onClick = { remindAt = 0L }) { Text("Clear") }
    }
    Button(enabled = text.isNotBlank(), onClick = {
        val note = Note(System.currentTimeMillis(), text.trim(), remindAt)
        notes.add(0, note)
        YaadashtStore.saveAll(ctx, notes)
        YaadashtStore.schedule(ctx, note)
        text = ""
        remindAt = 0L
    }) { Text("Yaad rakhen") }

    notes.toList().forEach { n ->
        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0x22FFFFFF)), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text(n.text)
                if (n.remindAt > 0) Text("⏰ ${fmtTime(n.remindAt)}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                TextButton(onClick = {
                    YaadashtStore.cancel(ctx, n)
                    notes.remove(n)
                    YaadashtStore.saveAll(ctx, notes)
                }) { Text("Delete") }
            }
        }
    }
}

// 5. ALiTA model (14 designs with preview)
@Composable
fun ModelPage(state: AppState) {
    val ctx = LocalContext.current
    Text("Current: ${ALITA_THEMES[state.theme.coerceIn(0, ALITA_THEMES.lastIndex)].name}", fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    ALITA_THEMES.chunked(2).forEachIndexed { row, pair ->
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEachIndexed { i, t ->
                val idx = row * 2 + i
                val selected = state.theme == idx
                Column(
                    Modifier.weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(if (selected) 3.dp else 1.dp, Color(t.accent), RoundedCornerShape(16.dp))
                        .clickable {
                            state.theme = idx
                            state.saveAll()
                            toastMsg(ctx, "${t.name} select ho gaya")
                        }
                ) {
                    Image(
                        painter = painterResource(ALITA_MODEL_IMAGES[idx]),
                        contentDescription = t.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                    Text("${idx + 1}. ${t.name}", color = Color(t.accent), fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                }
            }
        }
    }
}

// 6. Terminal (app sandbox shell)
fun runShell(cmd: String): String = try {
    val p = ProcessBuilder("sh", "-c", cmd).redirectErrorStream(true).start()
    val text = p.inputStream.bufferedReader().readText()
    p.waitFor(20, TimeUnit.SECONDS)
    text.ifBlank { "(koi output nahi)" }
} catch (e: Exception) {
    "❌ ${e.message}"
}

@Composable
fun TerminalPage() {
    val scope = rememberCoroutineScope()
    var cmd by remember { mutableStateOf("") }
    var out by remember { mutableStateOf("Command likhen aur Run dabayen. Yeh ALiTA ki app sandbox mein chalti hai, poora Termux nahi.") }
    var busy by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = cmd, onValueChange = { cmd = it },
        label = { Text("Command (jaise: ls, date, uname -a)") },
        singleLine = true, modifier = Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(enabled = !busy && cmd.isNotBlank(), onClick = {
            busy = true
            scope.launch {
                out = withContext(Dispatchers.IO) { runShell(cmd) }
                busy = false
            }
        }) { Text(if (busy) "Chal raha hai..." else "Run") }
        OutlinedButton(onClick = { out = "" }) { Text("Clear") }
    }
    Text(out, fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
}

// 7. Live screen share (placeholder until MediaProjection build)
@Composable
fun ScreenSharePage() {
    val ctx = LocalContext.current
    Hint("ALiTA Termux ki live screen share karegi taaki aap kahin se bhi dekh sakein.")
    Hint("Status: next build mein aayega (Android screen capture permission ke saath).")
    Button(onClick = { toastMsg(ctx, "Live screen share next build mein aayega") }, modifier = Modifier.fillMaxWidth()) {
        Text("Live screen share shuru karein")
    }
}

// 8. Termux activity
@Composable
fun TermuxPage() {
    val ctx = LocalContext.current
    val installed = ctx.packageManager.getLaunchIntentForPackage(TERMUX_PKG) != null
    Text(if (installed) "Termux installed ✅" else "Termux installed nahi ❌ (F-Droid se install karen)")
    Spacer(Modifier.height(8.dp))
    Button(onClick = {
        val launch = ctx.packageManager.getLaunchIntentForPackage(TERMUX_PKG)
        if (launch == null) toastMsg(ctx, "Termux install nahi hai")
        else ctx.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }, modifier = Modifier.fillMaxWidth()) { Text("Termux kholen") }
    Spacer(Modifier.height(8.dp))
    Hint("ALiTA ka Termux se command chalane wala agent next build mein aayega.")
}

// 9. Voice engine
@Composable
fun VoicePage(state: AppState) {
    val ctx = LocalContext.current
    Text("Voice engine chunen", fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Gemini Fast", "ElevenLabs Sarah").forEach { v ->
            FilterChip(selected = state.voiceEngine == v, onClick = { state.voiceEngine = v }, label = { Text(v) })
        }
    }
    Spacer(Modifier.height(8.dp))
    Hint(
        if (state.voiceEngine == "Gemini Fast")
            "Gemini Fast: built-in, Gemini Live API se bolti hai (Kore awaaz)."
        else
            "ElevenLabs Sarah: voice ID $SARAH_VOICE_ID set hai. ElevenLabs ki playback abhi next build mein connect hogi; tab tak Gemini hi bolegi."
    )
    OutlinedTextField(
        value = state.liveModel, onValueChange = { state.liveModel = it },
        label = { Text("Live model name") }, singleLine = true, modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    Button(onClick = { state.saveAll(); toastMsg(ctx, "Saved") }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
}

// 10. Namaz alarms
@Composable
fun NamazPage() {
    val ctx = LocalContext.current
    var list by remember { mutableStateOf(NamazStore.load(ctx)) }
    val exactOk = Build.VERSION.SDK_INT < 31 ||
        (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()

    fun update(p: Prayer) {
        list = list.map { if (it.key == p.key) p else it }
        NamazStore.save(ctx, list)
        NamazStore.scheduleAll(ctx)
    }

    Hint("5 namaz ke alarm roz chalte hain. Time apni marzi se set karen aur on/off karen. Time apne shehar ke hisab se rakhen.")
    if (!exactOk) {
        Button(onClick = {
            ctx.startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }, modifier = Modifier.fillMaxWidth()) { Text("Alarm permission allow karen") }
        Spacer(Modifier.height(8.dp))
    }
    list.forEach { p ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(p.label, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = {
                    TimePickerDialog(ctx, { _, h, m -> update(p.copy(hour = h, minute = m)) }, p.hour, p.minute, false).show()
                }) { Text("⏰ %02d:%02d".format(p.hour, p.minute)) }
            }
            Switch(checked = p.enabled, onCheckedChange = { update(p.copy(enabled = it)) })
        }
    }
}

// 11. WhatsApp auto reply (settings + reply texts; engine next build)
@Composable
fun WhatsAppPage(state: AppState) {
    val ctx = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("WhatsApp auto reply", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Switch(checked = state.waEnabled, onCheckedChange = { state.waEnabled = it })
    }
    Hint("Customer ke hisab se alag reply. Notification access ON honi chahiye. Message padh kar reply bhejne ka engine next build mein connect hoga.")
    OutlinedTextField(value = state.waCustomer, onValueChange = { state.waCustomer = it }, label = { Text("Customer / business") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), minLines = 2)
    OutlinedTextField(value = state.waFriends, onValueChange = { state.waFriends = it }, label = { Text("Dost") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), minLines = 2)
    OutlinedTextField(value = state.waFamily, onValueChange = { state.waFamily = it }, label = { Text("Family") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), minLines = 2)
    OutlinedTextField(value = state.waUnknown, onValueChange = { state.waUnknown = it }, label = { Text("Unknown number") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), minLines = 2)
    Spacer(Modifier.height(8.dp))
    Button(onClick = { state.saveAll(); toastMsg(ctx, "Saved") }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
}
