package com.alita.ai

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

const val EXTRA_PRAYER = "prayer"
const val EXTRA_NOTE_ID = "note_id"
const val EXTRA_TEXT = "text"
private const val CHANNEL_ID = "alita_alerts"

data class Prayer(val key: String, val label: String, val hour: Int, val minute: Int, val enabled: Boolean)

data class Note(val id: Long, val text: String, val remindAt: Long)

/** Next occurrence of hour:minute on the phone's clock (today if still ahead, else tomorrow). */
fun nextTime(hour: Int, minute: Int): Long {
    val c = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (c.timeInMillis <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1)
    return c.timeInMillis
}

fun alarmPending(ctx: Context, code: Int, intent: Intent): PendingIntent =
    PendingIntent.getBroadcast(ctx, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

fun setAlarm(am: AlarmManager, at: Long, pi: PendingIntent) {
    if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    } else {
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }
}

fun showAlert(ctx: Context, id: Int, title: String, body: String) {
    val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.createNotificationChannel(NotificationChannel(CHANNEL_ID, "ALiTA alerts", NotificationManager.IMPORTANCE_HIGH))
    val n = NotificationCompat.Builder(ctx, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()
    nm.notify(id, n)
}

/** Five daily namaz alarms. Times and on/off are chosen by the owner. */
object NamazStore {
    private const val PREF = "alita_namaz"

    private val base = listOf(
        Prayer("fajr", "Fajr", 5, 0, true),
        Prayer("zuhr", "Zuhr", 13, 0, true),
        Prayer("asr", "Asr", 17, 0, true),
        Prayer("maghrib", "Maghrib", 18, 30, true),
        Prayer("isha", "Isha", 20, 0, true)
    )

    fun load(ctx: Context): List<Prayer> {
        val p = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return base.map { d ->
            Prayer(
                d.key, d.label,
                p.getInt("${d.key}_h", d.hour),
                p.getInt("${d.key}_m", d.minute),
                p.getBoolean("${d.key}_on", d.enabled)
            )
        }
    }

    fun save(ctx: Context, list: List<Prayer>) {
        val e = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
        list.forEach {
            e.putInt("${it.key}_h", it.hour)
                .putInt("${it.key}_m", it.minute)
                .putBoolean("${it.key}_on", it.enabled)
        }
        e.apply()
    }

    fun scheduleAll(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        load(ctx).forEachIndexed { i, pr ->
            val intent = Intent(ctx, NamazReceiver::class.java).putExtra(EXTRA_PRAYER, pr.label)
            val pi = alarmPending(ctx, 100 + i, intent)
            am.cancel(pi)
            if (pr.enabled) setAlarm(am, nextTime(pr.hour, pr.minute), pi)
        }
    }
}

/** One-time reminders from Yaadasht. */
object YaadashtStore {
    private const val PREF = "alita_yaadasht"

    fun load(ctx: Context): MutableList<Note> {
        val raw = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("notes", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return MutableList(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Note(o.getLong("id"), o.getString("text"), o.optLong("remindAt", 0L))
        }
    }

    fun saveAll(ctx: Context, notes: List<Note>) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(JSONObject().put("id", n.id).put("text", n.text).put("remindAt", n.remindAt))
        }
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("notes", arr.toString()).apply()
    }

    private fun codeFor(id: Long): Int = (id % 100000).toInt() + 1000

    private fun pending(ctx: Context, note: Note): PendingIntent =
        alarmPending(
            ctx, codeFor(note.id),
            Intent(ctx, ReminderReceiver::class.java)
                .putExtra(EXTRA_NOTE_ID, note.id)
                .putExtra(EXTRA_TEXT, note.text)
        )

    fun schedule(ctx: Context, note: Note) {
        if (note.remindAt <= System.currentTimeMillis()) return
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        setAlarm(am, note.remindAt, pending(ctx, note))
    }

    fun cancel(ctx: Context, note: Note) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pending(ctx, note))
    }

    fun rescheduleAll(ctx: Context) {
        load(ctx).forEach { schedule(ctx, it) }
    }
}
