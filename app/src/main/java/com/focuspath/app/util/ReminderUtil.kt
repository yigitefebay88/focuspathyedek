package com.focuspath.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.focuspath.app.notification.WaterReminderWorker
import com.focuspath.app.receiver.ReminderReceiver
import java.util.concurrent.TimeUnit

object ReminderUtil {
    const val WATER_REMINDER_ID = 1001
    const val WATER_WORK_NAME = "focuspath_water_reminder"
    const val ACTION_WATER_TEST = "com.focuspath.app.ACTION_WATER_TEST"
    const val PREF_ENABLED = "is_water_reminder_enabled"
    const val PREF_INTERVAL = "water_reminder_interval"
    const val PREF_LAST = "last_water_reminder_time"

    private fun prefs(context: Context) =
        context.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE)

    private fun waterPendingIntent(context: Context, flags: Int): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("is_water_reminder", true)
        }
        return PendingIntent.getBroadcast(context, WATER_REMINDER_ID, intent, flags)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    fun isWaterReminderScheduled(context: Context): Boolean =
        waterPendingIntent(
            context,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) != null

    /**
     * @param fromNow true ise sayaç şu andan başlar (kullanıcı anahtarı açtı / aralığı değiştirdi).
     *                false ise son bildirimden itibaren aralık korunur, böylece uygulamayı her
     *                açışta hatırlatıcı ileriye ötelenmez.
     */
    fun scheduleWaterReminder(context: Context, intervalHours: Int, fromNow: Boolean = false) {
        val safeInterval = intervalHours.coerceAtLeast(1)
        val intervalMs = safeInterval * 3600 * 1000L
        val now = System.currentTimeMillis()

        val triggerTime = if (fromNow) {
            now + intervalMs
        } else {
            val last = prefs(context).getLong(PREF_LAST, 0L)
            val candidate = if (last > 0L) last + intervalMs else now + intervalMs
            // Süresi geçmişse hemen değil, en az 1 dakika sonra göster.
            if (candidate <= now) now + 60_000L else candidate
        }

        val pendingIntent = waterPendingIntent(
            context,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        ) ?: return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        setExactOrFallback(alarmManager, triggerTime, pendingIntent)

        scheduleWaterWork(context, safeInterval)
    }

    /** Uygulama açılışında çağrılır: alarm zaten kuruluysa dokunmaz. */
    fun ensureWaterReminderScheduled(context: Context, intervalHours: Int) {
        if (isWaterReminderScheduled(context)) {
            scheduleWaterWork(context, intervalHours.coerceAtLeast(1))
            return
        }
        scheduleWaterReminder(context, intervalHours, fromNow = false)
    }

    fun cancelWaterReminder(context: Context) {
        val pendingIntent = waterPendingIntent(
            context,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        WorkManager.getInstance(context).cancelUniqueWork(WATER_WORK_NAME)
    }

    /** Ayarlar ekranındaki "Şimdi test et" düğmesi için anlık bildirim. */
    fun showWaterReminderNow(context: Context) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_WATER_TEST
        }
        context.sendBroadcast(intent)
    }

    private fun scheduleWaterWork(context: Context, intervalHours: Int) {
        val intervalMinutes = (intervalHours * 60L).coerceAtLeast(15L)
        val request = PeriodicWorkRequestBuilder<WaterReminderWorker>(
            intervalMinutes, TimeUnit.MINUTES
        )
            .addTag(WATER_WORK_NAME)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WATER_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun setExactOrFallback(
        alarmManager: AlarmManager,
        triggerTime: Long,
        pendingIntent: PendingIntent
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
        } catch (_: SecurityException) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            } catch (_: SecurityException) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
        }
    }
}
