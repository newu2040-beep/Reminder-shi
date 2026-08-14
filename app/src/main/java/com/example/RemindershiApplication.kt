package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.data.db.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.AppBlockerRepository
import com.example.data.repository.TaskRepository

class RemindershiApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var taskRepository: TaskRepository
        private set

    lateinit var appBlockerRepository: AppBlockerRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        database = AppDatabase.getDatabase(this)
        preferencesRepository = UserPreferencesRepository(this)
        taskRepository = TaskRepository(
            taskDao = database.taskDao(),
            proofDao = database.proofDao(),
            focusDao = database.focusDao(),
            preferencesRepository = preferencesRepository
        )
        appBlockerRepository = AppBlockerRepository(this, preferencesRepository)

        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Focus Blocker Foreground Service Channel
            val focusChannel = NotificationChannel(
                CHANNEL_FOCUS_SERVICE,
                "Focus Session & App Blocker",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows active focus session status and quick unlock actions"
                setShowBadge(false)
            }

            // Reminders Channel (Escalating Nudges)
            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Task Reminders & Smart Nudges",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Task deadline alerts, escalating urgency nudges, and grace period countdowns"
                enableVibration(true)
                setShowBadge(true)
            }

            // Summary Channel
            val summaryChannel = NotificationChannel(
                CHANNEL_SUMMARY,
                "Weekly Productivity Summaries",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Weekly accomplishments and streak milestone updates"
            }

            notificationManager.createNotificationChannels(
                listOf(focusChannel, remindersChannel, summaryChannel)
            )
        }
    }

    companion object {
        const val CHANNEL_FOCUS_SERVICE = "remindershi_focus_service_channel"
        const val CHANNEL_REMINDERS = "remindershi_task_reminders_channel"
        const val CHANNEL_SUMMARY = "remindershi_summary_channel"

        lateinit var instance: RemindershiApplication
            private set
    }
}
