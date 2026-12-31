package com.alita.ai

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** runtime = normal Android permission dialog; special = opens the matching Settings screen. */
data class PermItem(
    val title: String,
    val why: String,
    val runtime: String? = null,
    val special: String? = null,
    val check: (Context) -> Boolean
)

private fun granted(ctx: Context, perm: String) =
    ContextCompat.checkSelfPermission(ctx, perm) == PackageManager.PERMISSION_GRANTED

private fun accessibilityOn(ctx: Context): Boolean {
    val enabled = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        ?: return false
    return enabled.contains(ctx.packageName)
}

fun permissionItems(): List<PermItem> = listOf(
    PermItem("Microphone", "Aapki awaaz sunne ke liye",
        runtime = Manifest.permission.RECORD_AUDIO) { granted(it, Manifest.permission.RECORD_AUDIO) },
    PermItem("Notifications", "Alerts aur namaz notification dikhane ke liye",
        runtime = Manifest.permission.POST_NOTIFICATIONS) {
        Build.VERSION.SDK_INT < 33 || granted(it, Manifest.permission.POST_NOTIFICATIONS)
    },
    PermItem("Contacts", "Naam se call/SMS karne ke liye",
        runtime = Manifest.permission.READ_CONTACTS) { granted(it, Manifest.permission.READ_CONTACTS) },
    PermItem("Phone Calls", "Call lagane ke liye",
        runtime = Manifest.permission.CALL_PHONE) { granted(it, Manifest.permission.CALL_PHONE) },
    PermItem("SMS Read", "SMS padhne ke liye",
        runtime = Manifest.permission.READ_SMS) { granted(it, Manifest.permission.READ_SMS) },
    PermItem("SMS Send", "SMS bhejne ke liye",
        runtime = Manifest.permission.SEND_SMS) { granted(it, Manifest.permission.SEND_SMS) },
    PermItem("Camera", "Camera dekhne aur photo lene ke liye",
        runtime = Manifest.permission.CAMERA) { granted(it, Manifest.permission.CAMERA) },
    PermItem("Location", "Location ke kaam ke liye",
        runtime = Manifest.permission.ACCESS_FINE_LOCATION) { granted(it, Manifest.permission.ACCESS_FINE_LOCATION) },
    PermItem("Accessibility", "Apps chalane / song play karne ke liye (system Settings mein ON karein)",
        special = "accessibility") { accessibilityOn(it) },
    PermItem("Notification Access", "WhatsApp/SMS message padhne aur auto reply ke liye (system Settings mein ON karein)",
        special = "notif_access") {
        NotificationManagerCompat.getEnabledListenerPackages(it).contains(it.packageName)
    },
    PermItem("Display over other apps", "Background se apps kholne ke liye (system Settings mein ON karein)",
        special = "overlay") { Settings.canDrawOverlays(it) },
    PermItem("Alarms & reminders", "Namaz aur reminder theek time par bajane ke liye (system Settings mein ON karein)",
        special = "exact_alarm") {
        Build.VERSION.SDK_INT < 31 ||
            (it.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
    },
    PermItem("Battery unrestricted", "Background mein hamesha chalne ke liye (system Settings mein ON karein)",
        special = "battery") {
        (it.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(it.packageName)
    }
)

fun openSpecialPermission(ctx: Context, id: String) {
    val pkgUri = Uri.parse("package:${ctx.packageName}")
    val intent = when (id) {
        "accessibility" -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        "notif_access" -> Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
        "overlay" -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri)
        "exact_alarm" -> Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkgUri)
        else -> Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkgUri)
    }
    ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
