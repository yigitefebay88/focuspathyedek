package com.focuspath.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.focuspath.app.MainActivity
import com.focuspath.app.R
import com.focuspath.app.util.AppLanguage

/**
 * Su hatırlatıcısı bildirimini tek bir yerden üretir.
 * Hem AlarmManager yolu (ReminderReceiver) hem de WorkManager yedeği
 * (WaterReminderWorker) burayı kullanır.
 */
object WaterNotification {
    const val CHANNEL_ID = "focuspath_channel"
    const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing != null) {
                // Kanal önemi kullanıcı tarafından düşürülmüş olabilir; sessizce devam et.
                return
            }
            val channel = NotificationChannel(
                CHANNEL_ID,
                "FocusPath Hatırlatıcı",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Görev, odaklanma ve su hatırlatmaları"
                enableLights(true)
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun canPost(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun show(context: Context, isTest: Boolean = false) {
        ensureChannel(context)
        if (!canPost(context)) return

        val lc = AppLanguage.current(context)
        val title = AppLanguage.pick(lc, "Su İçme Vakti! 💧", "Time to Drink Water! 💧", "¡Hora de beber agua! 💧")
        val body = if (isTest) {
            AppLanguage.pick(
                lc,
                "Test bildirimi çalışıyor. Hatırlatıcın sorunsuz görünüyor.",
                "Test notification works. Your reminder is set up correctly.",
                "La notificación de prueba funciona. Tu recordatorio está configurado."
            )
        } else {
            AppLanguage.pick(
                lc,
                "Sağlığın için bir bardak su içmeyi unutma.",
                "Don't forget to drink a glass of water for your health.",
                "No olvides beber un vaso de agua por tu salud."
            )
        }

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foregroundd)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS izni yok; sessizce çık.
        }
    }
}
