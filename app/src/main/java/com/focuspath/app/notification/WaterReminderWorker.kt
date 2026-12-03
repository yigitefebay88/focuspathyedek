package com.focuspath.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.focuspath.app.util.ReminderUtil

/**
 * AlarmManager'a yedek: cihaz alarmı ötelerse (pil optimizasyonu, üretici ROM'ları)
 * WorkManager en geç 15 dakika içinde çalışıp süresi geçmiş hatırlatıcıyı gösterir.
 */
class WaterReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("is_water_reminder_enabled", false)) return Result.success()

        val interval = prefs.getInt("water_reminder_interval", 1).coerceAtLeast(1)
        val last = prefs.getLong("last_water_reminder_time", 0L)
        val elapsed = System.currentTimeMillis() - last
        val intervalMs = interval * 3600 * 1000L

        if (last <= 0L || elapsed >= intervalMs) {
            WaterNotification.show(applicationContext)
            prefs.edit().putLong("last_water_reminder_time", System.currentTimeMillis()).apply()
            ReminderUtil.scheduleWaterReminder(applicationContext, interval, fromNow = true)
        }

        return Result.success()
    }
}
