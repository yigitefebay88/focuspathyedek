package com.focuspath.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class FocusPathApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(this)
        } catch (e: Exception) {
            android.util.Log.e("FocusPathApp", "PDFBox init failed", e)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "focuspath_channel",
                "FocusPath Hatırlatıcı",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Görev ve odaklanma bildirimleri"
                enableLights(true)
                enableVibration(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
        try {
            com.focuspath.app.notification.EngagementReminder.schedule(this)
        } catch (e: Exception) {
            android.util.Log.e("FocusPathApp", "Engagement reminder schedule failed", e)
        }
        try {
            val prefs = getSharedPreferences("focuspath_prefs", MODE_PRIVATE)
            if (prefs.getBoolean("is_water_reminder_enabled", false)) {
                com.focuspath.app.util.ReminderUtil.ensureWaterReminderScheduled(
                    this,
                    prefs.getInt("water_reminder_interval", 1)
                )
            }
            com.focuspath.app.util.ReminderScheduler.rescheduleAll(this)
        } catch (e: Exception) {
            android.util.Log.e("FocusPathApp", "Reminder reschedule failed", e)
        }
    }
}
