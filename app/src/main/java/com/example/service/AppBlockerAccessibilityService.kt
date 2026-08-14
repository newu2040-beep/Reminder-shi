package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.example.RemindershiApplication
import com.example.ui.overlay.BlockOverlayActivity
import com.example.util.AppScanner
import com.example.util.AudioHapticHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppBlockerAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var lastBlockedPackageTime: Long = 0
    private var lastBlockedPackage: String? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
        if (packageName.isBlank()) return

        // Skip our app or system whitelisted packages
        if (AppScanner.isPackageWhitelisted(packageName, applicationContext.packageName)) {
            return
        }

        checkAndBlockApp(packageName)
    }

    private fun checkAndBlockApp(packageName: String) {
        val app = RemindershiApplication.instance ?: return

        serviceScope.launch {
            val activeTaskId = app.preferencesRepository.getActiveFocusTaskIdDirect()
            if (activeTaskId == -1L) return@launch

            val blockedPackages = app.preferencesRepository.getBlockedPackagesDirect()
            if (!blockedPackages.contains(packageName)) return@launch

            // Throttle overlay launches to avoid rapid duplicate triggers
            val now = System.currentTimeMillis()
            if (packageName == lastBlockedPackage && (now - lastBlockedPackageTime) < 1500) {
                return@launch
            }
            lastBlockedPackage = packageName
            lastBlockedPackageTime = now

            // Record distraction attempt in database
            app.taskRepository.recordDistractionAttempt()

            // Trigger lock haptic
            AudioHapticHelper.playLockTriggerHaptic(applicationContext)

            // Get active task title
            val activeTask = app.taskRepository.getTaskById(activeTaskId)
            val taskTitle = activeTask?.title ?: "Your Active Task"

            // Launch block overlay activity
            val intent = Intent(applicationContext, BlockOverlayActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION
                putExtra(BlockOverlayActivity.EXTRA_BLOCKED_PACKAGE, packageName)
                putExtra(BlockOverlayActivity.EXTRA_TASK_ID, activeTaskId)
                putExtra(BlockOverlayActivity.EXTRA_TASK_TITLE, taskTitle)
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {
        // Accessibility service interrupted
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
