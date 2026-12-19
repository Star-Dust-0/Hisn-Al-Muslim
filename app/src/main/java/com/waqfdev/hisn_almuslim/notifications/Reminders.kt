package com.waqfdev.hisn_almuslim.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.waqfdev.hisn_almuslim.MainActivity
import com.waqfdev.hisn_almuslim.R
import com.waqfdev.hisn_almuslim.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Morning/evening/sleeping azkar reminders at user-chosen fixed times.
 * Uses inexact alarms (setAndAllowWhileIdle) so no exact-alarm
 * permission is needed; each firing reschedules the next day.
 * No location permission: times are fixed, not sunrise/sunset based.
 */
object ReminderScheduler {

    const val EXTRA_KIND = "kind"
    const val KIND_MORNING = "morning"
    const val KIND_EVENING = "evening"
    const val KIND_SLEEPING = "sleeping"
    private const val REQUEST_MORNING = 1001
    private const val REQUEST_EVENING = 1002
    private const val REQUEST_SLEEPING = 1003
    private const val CHANNEL_ID = "azkar_reminders"

    fun schedule(context: Context, morningMinutes: Int, eveningMinutes: Int) {
        scheduleOne(context, KIND_MORNING, REQUEST_MORNING, morningMinutes)
        scheduleOne(context, KIND_EVENING, REQUEST_EVENING, eveningMinutes)
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(pendingIntent(context, KIND_MORNING, REQUEST_MORNING))
        alarmManager.cancel(pendingIntent(context, KIND_EVENING, REQUEST_EVENING))
    }

    /** Sleeping azkar (category "28") reminder, independent toggle/time. */
    fun scheduleSleeping(context: Context, sleepingMinutes: Int) {
        scheduleOne(context, KIND_SLEEPING, REQUEST_SLEEPING, sleepingMinutes)
    }

    fun cancelSleeping(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(pendingIntent(context, KIND_SLEEPING, REQUEST_SLEEPING))
    }

    private fun scheduleOne(context: Context, kind: String, requestCode: Int, minutes: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, minutes / 60)
            set(Calendar.MINUTE, minutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            trigger.timeInMillis,
            pendingIntent(context, kind, requestCode)
        )
    }

    private fun pendingIntent(context: Context, kind: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_KIND, kind)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showNotification(context: Context, kind: String) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        manager.createNotificationChannel(channel)

        val requestCode = when (kind) {
            KIND_EVENING -> REQUEST_EVENING
            KIND_SLEEPING -> REQUEST_SLEEPING
            else -> REQUEST_MORNING
        }
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_KIND, kind)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            requestCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(
                context.getString(
                    when (kind) {
                        KIND_EVENING -> R.string.reminder_evening_title
                        KIND_SLEEPING -> R.string.reminder_sleeping_title
                        else -> R.string.reminder_morning_title
                    }
                )
            )
            .setContentText(
                context.getString(
                    when (kind) {
                        KIND_EVENING -> R.string.reminder_evening_text
                        KIND_SLEEPING -> R.string.reminder_sleeping_text
                        else -> R.string.reminder_morning_text
                    }
                )
            )
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()
        manager.notify(requestCode, notification)
    }

    /** Re-arm alarms from stored settings (after boot or after firing). */
    fun rescheduleFromSettings(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val settings = UserPreferences(context).settings.first()
            if (settings.remindersEnabled) {
                schedule(context, settings.morningMinutes, settings.eveningMinutes)
            }
            if (settings.sleepingReminderEnabled) {
                scheduleSleeping(context, settings.sleepingMinutes)
            }
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(ReminderScheduler.EXTRA_KIND)
            ?: ReminderScheduler.KIND_MORNING
        ReminderScheduler.showNotification(context, kind)
        ReminderScheduler.rescheduleFromSettings(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.rescheduleFromSettings(context)
        }
    }
}
