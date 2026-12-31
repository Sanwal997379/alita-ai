package com.alita.ai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Fires at a namaz time: shows the alert and sets tomorrow's alarm. */
class NamazReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val owner = ctx.getSharedPreferences("alita_prefs", Context.MODE_PRIVATE)
            .getString("owner_name", "Sanwal") ?: "Sanwal"
        val prayer = intent.getStringExtra(EXTRA_PRAYER) ?: "Namaz"
        showAlert(
            ctx,
            2000 + (prayer.hashCode() and 0xFF),
            "Namaz ka waqt",
            "Ji $owner, $prayer ka waqt ho gaya hai. Namaz ada karein."
        )
        NamazStore.scheduleAll(ctx)
    }
}

/** Fires for a Yaadasht reminder; the reminder is then cleared. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_NOTE_ID, 0L)
        val text = intent.getStringExtra(EXTRA_TEXT) ?: return
        showAlert(ctx, (id % 100000).toInt() + 1000, "ALiTA yaad dilati hai", text)
        val updated = YaadashtStore.load(ctx).map { if (it.id == id) it.copy(remindAt = 0L) else it }
        YaadashtStore.saveAll(ctx, updated)
    }
}

/** Puts the alarms back after the phone restarts. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            NamazStore.scheduleAll(ctx)
            YaadashtStore.rescheduleAll(ctx)
        }
    }
}
