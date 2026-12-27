package com.example.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ReminderSlot
import com.example.data.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "mbs_daily_reminders"
    const val EXTRA_SLOT = "extra_slot"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
            }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, slot: ReminderSlot, timeHHmm: String, enabled: Boolean) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_SLOT, slot.name)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager.cancel(pi)
            return
        }

        val parts = timeHHmm.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        // Play-policy compliant inexact daily alarm (no SCHEDULE_EXACT_ALARM needed)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun rescheduleAll(context: Context) {
        val repo = SettingsRepository(context)
        val settings = runBlocking { repo.settings.first() }
        schedule(context, ReminderSlot.MORNING, settings.morningTime, settings.morningEnabled)
        schedule(context, ReminderSlot.AFTERNOON, settings.afternoonTime, settings.afternoonEnabled)
        schedule(context, ReminderSlot.NIGHT, settings.nightTime, settings.nightEnabled)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.ensureChannel(context)
        val slotName = intent.getStringExtra(ReminderScheduler.EXTRA_SLOT) ?: ReminderSlot.MORNING.name
        val slot = ReminderSlot.entries.firstOrNull { it.name == slotName } ?: ReminderSlot.MORNING

        val (title, text) = when (slot) {
            ReminderSlot.MORNING -> "Morning Intention • सुबह का संकल्प" to
                "Set your focus, visualize your goals, and begin with gratitude."
            ReminderSlot.AFTERNOON -> "Mindful Check-in • शांत विराम" to
                "Take a slow 4-4-4-4 breath and return to the present moment."
            ReminderSlot.NIGHT -> "Night Diary • रात्रि डायरी" to
                "Reflect on today's wins, lessons, and gratitude before sleep."
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            slot.requestCode + 100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPi)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(slot.requestCode, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted; ignore silently
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.rescheduleAll(context)
        }
    }
}
