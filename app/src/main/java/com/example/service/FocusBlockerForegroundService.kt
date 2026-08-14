package com.example.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.RemindershiApplication
import com.example.ui.overlay.BlockOverlayActivity
import com.example.util.AppScanner
import com.example.util.AudioHapticHelper
import com.example.util.PermissionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FocusBlockerForegroundService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var pollerJob: Job? = null
    private var currentTaskId: Long = -1L
    private var currentTaskTitle: String = "Focus Task"
    private var lastBlockedPackage: String? = null
    private var lastBlockedTime: Long = 0L

    companion object {
        const val NOTIFICATION_ID = 1001
        const val ACTION_START_BLOCKING = "com.editingcells.remindershi.action.START_BLOCKING"
        const val ACTION_STOP_BLOCKING = "com.editingcells.remindershi.action.STOP_BLOCKING"

        const val EXTRA_TASK_TITLE = "extra_task_title"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_DURATION_MINUTES = "extra_duration_minutes"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_BLOCKING -> {
                stopPolling()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START_BLOCKING, null -> {
                currentTaskId = intent?.getLongExtra(EXTRA_TASK_ID, -1L) ?: currentTaskId
                currentTaskTitle = intent?.getStringExtra(EXTRA_TASK_TITLE) ?: currentTaskTitle

                val notification = buildForegroundNotification(currentTaskTitle)
                startForeground(NOTIFICATION_ID, notification)

                startPolling()
            }
        }
        return START_STICKY
    }

    private fun startPolling() {
        pollerJob?.cancel()
        pollerJob = serviceScope.launch {
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            val app = RemindershiApplication.instance

            while (isActive) {
                try {
                    val activeTaskId = app.preferencesRepository.getActiveFocusTaskIdDirect()
                    if (activeTaskId == -1L) {
                        // Focus ended
                        stopSelf()
                        break
                    }

                    if (usageStatsManager != null && PermissionHelper.hasUsageStatsPermission(applicationContext)) {
                        val endTime = System.currentTimeMillis()
                        val beginTime = endTime - 2000
                        val usageEvents = usageStatsManager.queryEvents(beginTime, endTime)
                        val event = UsageEvents.Event()

                        var foregroundPackage: String? = null
                        while (usageEvents.hasNextEvent()) {
                            usageEvents.getNextEvent(event)
                            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                                foregroundPackage = event.packageName
                            }
                        }

                        if (foregroundPackage != null && !AppScanner.isPackageWhitelisted(foregroundPackage, packageName)) {
                            val blockedPackages = app.preferencesRepository.getBlockedPackagesDirect()
                            if (blockedPackages.contains(foregroundPackage)) {
                                val now = System.currentTimeMillis()
                                if (foregroundPackage != lastBlockedPackage || (now - lastBlockedTime) > 2000) {
                                    lastBlockedPackage = foregroundPackage
                                    lastBlockedTime = now

                                    app.taskRepository.recordDistractionAttempt()
                                    AudioHapticHelper.playLockTriggerHaptic(applicationContext)

                                    val blockIntent = Intent(applicationContext, BlockOverlayActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                                Intent.FLAG_ACTIVITY_NO_ANIMATION
                                        putExtra(BlockOverlayActivity.EXTRA_BLOCKED_PACKAGE, foregroundPackage)
                                        putExtra(BlockOverlayActivity.EXTRA_TASK_ID, activeTaskId)
                                        putExtra(BlockOverlayActivity.EXTRA_TASK_TITLE, currentTaskTitle)
                                    }
                                    startActivity(blockIntent)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Ignore exceptions during polling
                }
                delay(800)
            }
        }
    }

    private fun stopPolling() {
        pollerJob?.cancel()
        pollerJob = null
    }

    private fun buildForegroundNotification(taskTitle: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, RemindershiApplication.CHANNEL_FOCUS_SERVICE)
            .setSmallIcon(R.drawable.remindershi_logo)
            .setContentTitle("🔒 Focus Lock Active: $taskTitle")
            .setContentText("Distracting apps are blocked. Complete your task & take photo proof to unlock.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Distracting apps are currently locked down. Submit your photo proof in REMINDERSHI to unlock your apps."))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPendingIntent)
            .build()
    }

    override fun onDestroy() {
        stopPolling()
        super.onDestroy()
    }
}
