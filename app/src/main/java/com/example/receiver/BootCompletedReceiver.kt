package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.RemindershiApplication
import com.example.util.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val app = RemindershiApplication.instance
            CoroutineScope(Dispatchers.IO).launch {
                // 1. Reschedule all pending task reminders
                val pendingTasks = app.database.taskDao().getPendingTasks().first()
                for (task in pendingTasks) {
                    ReminderScheduler.scheduleTaskReminders(context, task)
                }

                // 2. Check if an active focus session was interrupted
                val activeTaskId = app.preferencesRepository.getActiveFocusTaskIdDirect()
                if (activeTaskId != -1L) {
                    val activeTask = app.taskRepository.getTaskById(activeTaskId)
                    if (activeTask != null && !activeTask.isCompleted) {
                        app.appBlockerRepository.startBlockerService(
                            taskTitle = activeTask.title,
                            taskId = activeTask.id,
                            durationMinutes = activeTask.focusDurationMinutes
                        )
                    }
                }
            }
        }
    }
}
