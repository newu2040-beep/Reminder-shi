package com.example.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.model.TaskItem
import com.example.receiver.ReminderAlarmReceiver

object ReminderScheduler {

    const val ACTION_REMINDER = "com.editingcells.remindershi.ACTION_TASK_REMINDER"
    const val ACTION_START_FOCUS = "com.editingcells.remindershi.ACTION_START_FOCUS_BLOCK"
    const val ACTION_GRACE_EXPIRED = "com.editingcells.remindershi.ACTION_GRACE_PERIOD_EXPIRED"

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val EXTRA_STAGE = "extra_stage" // 1: calm reminder, 2: urgent deadline, 3: grace period / auto-block

    fun scheduleTaskReminders(context: Context, task: TaskItem) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // 1. Advance reminder (e.g. 15 minutes before)
        val advanceTime = task.dueTimestamp - (task.reminderMinutesBefore * 60 * 1000)
        if (advanceTime > System.currentTimeMillis()) {
            val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
                action = ACTION_REMINDER
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_TASK_TITLE, task.title)
                putExtra(EXTRA_STAGE, 1) // Calm nudge
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                (task.id * 10 + 1).toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleExact(alarmManager, advanceTime, pendingIntent)
        }

        // 2. Exact due time (Urgent nudge / Focus prompt)
        if (task.dueTimestamp > System.currentTimeMillis()) {
            val dueIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
                action = ACTION_REMINDER
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_TASK_TITLE, task.title)
                putExtra(EXTRA_STAGE, 2) // Urgent deadline
            }
            val duePendingIntent = PendingIntent.getBroadcast(
                context,
                (task.id * 10 + 2).toInt(),
                dueIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleExact(alarmManager, task.dueTimestamp, duePendingIntent)
        }

        // 3. Grace period expiry (Auto-block activation)
        val graceTime = task.dueTimestamp + (task.gracePeriodMinutes * 60 * 1000)
        if (graceTime > System.currentTimeMillis()) {
            val graceIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
                action = ACTION_GRACE_EXPIRED
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_TASK_TITLE, task.title)
                putExtra(EXTRA_STAGE, 3) // Blocking enforced
            }
            val gracePendingIntent = PendingIntent.getBroadcast(
                context,
                (task.id * 10 + 3).toInt(),
                graceIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleExact(alarmManager, graceTime, gracePendingIntent)
        }
    }

    fun cancelTaskReminders(context: Context, taskId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (stage in 1..3) {
            val intent = Intent(context, ReminderAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                (taskId * 10 + stage).toInt(),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    private fun scheduleExact(alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }
}
