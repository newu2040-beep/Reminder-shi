package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.preferences.UserPreferencesRepository
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.service.FocusBlockerForegroundService
import com.example.util.AppScanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppBlockerRepository(
    private val context: Context,
    private val preferencesRepository: UserPreferencesRepository
) {

    val blockedPackages: Flow<Set<String>> = preferencesRepository.blockedPackages

    suspend fun getInstalledApps(): List<AppInfo> {
        val blockedSet = preferencesRepository.getBlockedPackagesDirect()
        return AppScanner.getInstalledApps(context, blockedSet)
    }

    suspend fun toggleBlockPackage(packageName: String) {
        preferencesRepository.toggleBlockedPackage(packageName)
    }

    suspend fun blockCategory(category: AppCategory, block: Boolean) {
        val apps = getInstalledApps()
        val currentBlocked = preferencesRepository.getBlockedPackagesDirect().toMutableSet()
        apps.filter { it.category == category && !it.isSystemWhitelisted }.forEach { app ->
            if (block) {
                currentBlocked.add(app.packageName)
            } else {
                currentBlocked.remove(app.packageName)
            }
        }
        preferencesRepository.setBlockedPackages(currentBlocked)
    }

    suspend fun blockAllApps(block: Boolean) {
        val apps = getInstalledApps()
        val currentBlocked = if (block) {
            apps.filter { !it.isSystemWhitelisted }.map { it.packageName }.toSet()
        } else {
            emptySet()
        }
        preferencesRepository.setBlockedPackages(currentBlocked)
    }

    suspend fun startBlockerService(taskTitle: String, taskId: Long, durationMinutes: Int) {
        val intent = Intent(context, FocusBlockerForegroundService::class.java).apply {
            action = FocusBlockerForegroundService.ACTION_START_BLOCKING
            putExtra(FocusBlockerForegroundService.EXTRA_TASK_TITLE, taskTitle)
            putExtra(FocusBlockerForegroundService.EXTRA_TASK_ID, taskId)
            putExtra(FocusBlockerForegroundService.EXTRA_DURATION_MINUTES, durationMinutes)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopBlockerService() {
        val intent = Intent(context, FocusBlockerForegroundService::class.java).apply {
            action = FocusBlockerForegroundService.ACTION_STOP_BLOCKING
        }
        context.startService(intent)
    }
}
