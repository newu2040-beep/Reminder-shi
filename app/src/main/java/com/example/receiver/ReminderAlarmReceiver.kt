package com.example.receiver

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.RemindershiApplication
import com.example.util.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(ReminderScheduler.EXTRA_TASK_ID, -1L)
        val taskTitle = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_TITLE) ?: "Your Task"
        val stage = intent.getIntExtra(ReminderScheduler.EXTRA_STAGE, 1)

        val app = RemindershiApplication.instance

        CoroutineScope(Dispatchers.IO).launch {
            val task = app.taskRepository.getTaskById(taskId)
            // If task is completed, ignore
            if (task != null && task.isCompleted) return@launch

            when (stage) {
                1 -> {
                    // Stage 1: Calm advance reminder
                    showNotification(
                        context = context,
                        notificationId = (taskId * 10 + 1).toInt(),
                        title = "Upcoming: $taskTitle",
                        message = "Starting soon. Prepare your workspace and avoid distractions!",
                        urgency = NotificationCompat.PRIORITY_DEFAULT
                    )
                }
                2 -> {
                    // Stage 2: Urgent deadline nudge
                    showNotification(
                        context = context,
                        notificationId = (taskId * 10 + 2).toInt(),
                        title = "🔥 Due Now: $taskTitle",
                        message = "Deadline reached! Focus mode & app blocker activating shortly.",
                        urgency = NotificationCompat.PRIORITY_HIGH
                    )
                }
                3 -> {
                    // Stage 3: Grace period expired - Auto block activation
                    if (task != null && !task.isCompleted) {
                        val blockedCount = app.preferencesRepository.getBlockedPackagesDirect().size
                        app.taskRepository.startFocusSession(task, blockedCount)
                        app.appBlockerRepository.startBlockerService(task.title, task.id, task.focusDurationMinutes)

                        showNotification(
                            context = context,
                            notificationId = (taskId * 10 + 3).toInt(),
                            title = "🔒 Focus Lock Active: $taskTitle",
                            message = "Distracting apps are now blocked until you submit a photo proof!",
                            urgency = NotificationCompat.PRIORITY_MAX
                        )
                    }
                }
            }
        }
    }

    private fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        urgency: Int
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, RemindershiApplication.CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.remindershi_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(urgency)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
