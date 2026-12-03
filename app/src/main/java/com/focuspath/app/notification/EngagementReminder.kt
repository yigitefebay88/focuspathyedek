package com.focuspath.app.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.focuspath.app.MainActivity
import com.focuspath.app.R
import com.focuspath.app.receiver.ReminderReceiver
import com.focuspath.app.util.AppLanguage
import com.focuspath.app.util.ReminderUtil
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object EngagementReminder {
    const val CHANNEL_ID = "focuspath_engagement"
    const val WORK_NAME = "focuspath_daily_reminder"
    const val PREF_ENABLED = "is_daily_reminder_enabled"
    const val PREF_HOUR = "daily_reminder_hour"
    const val PREF_LAST_OPEN = "last_app_open_date"
    const val PREF_LAST_NOTIFIED = "last_engagement_notified_date"
    const val NOTIFICATION_ID = 2001
    const val ACTION_DAILY_REMINDER = "com.focuspath.app.ACTION_DAILY_REMINDER"
    const val DAILY_REMINDER_REQUEST_CODE = 3001

    private fun prefs(context: Context) =
        context.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE)

    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(PREF_ENABLED, true)

    fun hour(context: Context): Int = prefs(context).getInt(PREF_HOUR, 19)

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "FocusPath Günlük Hatırlatma",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Günlük odak hatırlatmaları"
                enableLights(true)
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, replace: Boolean = false) {
        ensureChannel(context)
        if (!isEnabled(context)) {
            cancel(context)
            return
        }
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMillis(hour(context)), TimeUnit.MILLISECONDS)
            .addTag(WORK_NAME)
            .build()
        val policy = if (replace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.KEEP
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, request)
        scheduleExact(context)
    }

    fun scheduleExact(context: Context) {
        ensureChannel(context)
        if (!isEnabled(context)) {
            cancelExact(context)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DAILY_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerTime = System.currentTimeMillis() + initialDelayMillis(hour(context))
        ReminderUtil.setExactOrFallback(alarmManager, triggerTime, pendingIntent)
    }

    fun cancelExact(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DAILY_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        cancelExact(context)
    }

    private fun initialDelayMillis(hour: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis - now.timeInMillis
    }

    fun show(context: Context) {
        if (!isEnabled(context)) return
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val p = prefs(context)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        if (p.getString(PREF_LAST_OPEN, "") == today) return
        if (p.getString(PREF_LAST_NOTIFIED, "") == today) return
        val isSameQuestDay = p.getString("LAST_QUEST_DATE", "") == today
        if (isSameQuestDay && p.getBoolean("DAILY_FOCUS_DONE", false)) return

        val lc = AppLanguage.current(context)
        val streak = p.getInt("LOGIN_STREAK", 1)
        val focusMinutes = if (isSameQuestDay) p.getInt("DAILY_FOCUS_CURRENT", 0) else 0
        val daysAway = daysSince(p.getString(PREF_LAST_OPEN, "") ?: "", today)
        if (daysAway >= 4) {
            val sinceLastNotified = daysSince(p.getString(PREF_LAST_NOTIFIED, "") ?: "", today)
            val lastNotified = p.getString(PREF_LAST_NOTIFIED, "") ?: ""
            if (lastNotified.isNotEmpty() && sinceLastNotified < 7) return
        }

        val vaultHours = if (daysAway >= 1) (daysAway * 24).coerceAtMost(8) else 0
        val officeLevel = p.getInt("office_level", 1)
        val vaultCoins = vaultHours * (6 + officeLevel * 4)
        val title = when {
            daysAway in 1..3 && vaultCoins > 0 -> AppLanguage.pick(lc, "Ofisin seni bekliyor 🏢", "Your office is waiting 🏢", "Tu oficina te espera 🏢")
            daysAway >= 2 -> AppLanguage.pick(lc, "Seni özledik 👋", "We missed you 👋", "Te extrañamos 👋")
            streak >= 2 -> AppLanguage.pick(lc, "Serin devam ediyor 🔥", "Your streak is alive 🔥", "Tu racha sigue viva 🔥")
            else -> AppLanguage.pick(lc, "Odak zamanı 🎯", "Focus time 🎯", "Hora de concentrarse 🎯")
        }

        val message = when {
            daysAway in 1..3 && vaultCoins > 0 -> AppLanguage.pick(
                lc,
                "Çalışanlar tembelleşti ve ofis tozlandı. Kasada seni bekleyen altınlar var, gel topla!",
                "Workers got lazy and the office is dusty. Coins are waiting in the vault, come collect them!",
                "Los empleados se han vuelto perezosos y la oficina está polvorienta. ¡Hay monedas en la caja, ven a recogerlas!"
            )
            daysAway >= 2 -> AppLanguage.pick(
                lc,
                "$daysAway gündür yoksun. Bugün 15 dakikalık küçük bir seansla geri dön, serini yeniden başlat.",
                "You have been away for $daysAway days. Come back with a small 15-minute session today and restart your streak.",
                "Llevas $daysAway días sin entrar. Vuelve hoy con una sesión de 15 minutos y reinicia tu racha."
            )
            streak >= 2 -> AppLanguage.pick(
                lc,
                "$streak günlük serini bozma! Bugünkü odak seansını tamamla ve altınlarını topla.",
                "Do not break your $streak-day streak! Complete today's focus session and collect your coins.",
                "¡No rompas tu racha de $streak días! Completa tu sesión de hoy y recoge tus monedas."
            )
            focusMinutes > 0 -> AppLanguage.pick(
                lc,
                "Bugün $focusMinutes dakika odaklandın. 30 dakikaya tamamla, 50 altın kazan.",
                "You focused $focusMinutes minutes today. Reach 30 minutes and earn 50 coins.",
                "Hoy te concentraste $focusMinutes minutos. Llega a 30 minutos y gana 50 monedas."
            )
            else -> AppLanguage.pick(
                lc,
                "Bugünkü odak hedefin seni bekliyor. 25 dakikalık bir seansla güne başla.",
                "Today's focus goal is waiting for you. Start with a 25-minute session.",
                "Tu objetivo de enfoque de hoy te espera. Empieza con una sesión de 25 minutos."
            )
        }

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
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
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            p.edit().putString(PREF_LAST_NOTIFIED, today).apply()
        } catch (_: SecurityException) {
        }
    }

    private fun daysSince(lastOpen: String, today: String): Int {
        if (lastOpen.isEmpty()) return 0
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val last = format.parse(lastOpen) ?: return 0
            val now = format.parse(today) ?: return 0
            ((now.time - last.time) / (24 * 3600 * 1000L)).toInt().coerceAtLeast(0)
        } catch (_: Exception) {
            0
        }
    }
}
