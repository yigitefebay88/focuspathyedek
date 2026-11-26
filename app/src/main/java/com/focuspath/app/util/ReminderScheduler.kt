package com.focuspath.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.gson.Gson
import com.focuspath.app.receiver.ReminderReceiver

const val REMINDER_TYPE_LESSON = 1
const val REMINDER_TYPE_MEETING = 2
const val REMINDER_TYPE_GENERAL = 0

data class Reminder(
    val id: Int,
    val title: String,
    val timeMillis: Long,
    val enabled: Boolean = true,
    val isRepeating: Boolean = false,
    val type: Int = REMINDER_TYPE_GENERAL
)

object ReminderScheduler {
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val ACTION_SNOOZE = "com.focuspath.app.ACTION_SNOOZE"
    const val SNOOZE_REQUEST_BASE = 2000

    private const val PREFS_NAME = "focuspath_reminders"
    private const val PREF_REMINDERS = "reminders_list"

    fun all(context: Context): List<Reminder> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(PREF_REMINDERS, null) ?: return emptyList()
        return try {
            val gson = Gson()
            val type = object : com.google.gson.reflect.TypeToken<List<Reminder>>() {}.type
            gson.fromJson<List<Reminder>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, reminder: Reminder) {
        val currentList = all(context).toMutableList()
        val index = currentList.indexOfFirst { it.id == reminder.id }
        if (index >= 0) {
            currentList[index] = reminder
        } else {
            currentList.add(reminder)
        }
        saveAll(context, currentList)
        if (reminder.enabled) {
            schedule(context, reminder)
        } else {
            cancel(context, reminder.id)
        }
    }

    fun delete(context: Context, reminderId: Int) {
        cancel(context, reminderId)
        val currentList = all(context).filter { it.id != reminderId }
        saveAll(context, currentList)
    }

    private fun saveAll(context: Context, list: List<Reminder>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val gson = Gson()
        prefs.edit().putString(PREF_REMINDERS, gson.toJson(list)).apply()
    }

    fun schedule(context: Context, reminder: Reminder) {
        if (!reminder.enabled) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, reminder.id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dayMs = 24 * 3600 * 1000L
        val now = System.currentTimeMillis()
        val triggerTime = if (reminder.timeMillis > now) {
            reminder.timeMillis
        } else if (reminder.isRepeating) {
            val daysBehind = ((now - reminder.timeMillis) / dayMs) + 1
            reminder.timeMillis + daysBehind * dayMs
        } else {
            return
        }

        if (triggerTime != reminder.timeMillis) {
            val updatedList = all(context).map {
                if (it.id == reminder.id) it.copy(timeMillis = triggerTime) else it
            }
            saveAll(context, updatedList)
        }

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }

    fun cancel(context: Context, reminderId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, reminderId, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    fun rescheduleAll(context: Context) {
        for (reminder in all(context)) {
            if (reminder.enabled) {
                schedule(context, reminder)
            }
        }
    }

    fun snooze(context: Context, reminderId: Int) {
        val reminder = all(context).firstOrNull { it.id == reminderId } ?: return
        val snoozedTime = System.currentTimeMillis() + 10 * 60 * 1000L
        val snoozedReminder = reminder.copy(timeMillis = snoozedTime, enabled = true)
        schedule(context, snoozedReminder)
    }
}
