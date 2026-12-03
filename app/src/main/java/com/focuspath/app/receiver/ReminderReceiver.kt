package com.focuspath.app.receiver

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.focuspath.app.MainActivity
import com.focuspath.app.notification.EngagementReminder
import com.focuspath.app.notification.WaterNotification
import com.focuspath.app.util.ReminderScheduler
import com.focuspath.app.util.ReminderUtil
import com.focuspath.app.util.AppLanguage
import com.focuspath.app.util.REMINDER_TYPE_LESSON
import com.focuspath.app.util.REMINDER_TYPE_MEETING

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val lc = AppLanguage.current(context)

        if (intent.action == EngagementReminder.ACTION_DAILY_REMINDER) {
            EngagementReminder.show(context)
            EngagementReminder.scheduleExact(context)
            return
        }

        if (intent.action == ReminderUtil.ACTION_WATER_TEST) {
            WaterNotification.show(context, isTest = true)
            return
        }

        val reminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1)

        if (reminderId >= 0) {
            handleScheduledReminder(context, intent, reminderId, lc)
            return
        }

        val isWaterReminder = intent.getBooleanExtra("is_water_reminder", false)

        if (isWaterReminder) {
            val prefs = context.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE)
            val interval = prefs.getInt(ReminderUtil.PREF_INTERVAL, 1)
            prefs.edit().putLong(ReminderUtil.PREF_LAST, System.currentTimeMillis()).apply()
            ReminderUtil.scheduleWaterReminder(context, interval, fromNow = true)
            WaterNotification.show(context)
            return
        }

        val title = intent.getStringExtra("task_title")
            ?: AppLanguage.pick(lc, "Focuspath Hatırlatıcı", "Focuspath Reminder", "Recordatorio de Focuspath")

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, "focuspath_channel")
            .setSmallIcon(com.focuspath.app.R.drawable.ic_launcher_foregroundd) 
            .setContentTitle(AppLanguage.pick(lc, "Görev Vakti! 🎯", "Task Time! 🎯", "¡Hora de la tarea! 🎯"))
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun handleScheduledReminder(context: Context, intent: Intent, reminderId: Int, lc: String) {
        if (intent.action == ReminderScheduler.ACTION_SNOOZE) {
            ReminderScheduler.snooze(context, reminderId)
            NotificationManagerCompat.from(context).cancel(reminderId)
            return
        }

        val reminder = ReminderScheduler.all(context).firstOrNull { it.id == reminderId }
        if (reminder == null || !reminder.enabled) return

        if (reminder.isRepeating) {
            ReminderScheduler.schedule(context, reminder)
        }

        val typeTitle = when (reminder.type) {
            REMINDER_TYPE_LESSON -> AppLanguage.pick(lc, "Ders Başlıyor 📚", "Class Starting 📚", "La clase comienza 📚")
            REMINDER_TYPE_MEETING -> AppLanguage.pick(lc, "Toplantı Başlıyor 👥", "Meeting Starting 👥", "La reunión comienza 👥")
            else -> AppLanguage.pick(lc, "Hatırlatıcı 🔔", "Reminder 🔔", "Recordatorio 🔔")
        }

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentIntent = PendingIntent.getActivity(
            context, reminderId, activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderScheduler.ACTION_SNOOZE
            putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context, ReminderScheduler.SNOOZE_REQUEST_BASE + reminderId, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, "focuspath_channel")
            .setSmallIcon(com.focuspath.app.R.drawable.ic_launcher_foregroundd)
            .setContentTitle(typeTitle)
            .setContentText(reminder.title)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .addAction(
                0,
                AppLanguage.pick(lc, "10 dk ertele", "Snooze 10 min", "Posponer 10 min"),
                snoozePendingIntent
            )
            .build()

        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            NotificationManagerCompat.from(context).notify(reminderId, notification)
        }
    }
}
