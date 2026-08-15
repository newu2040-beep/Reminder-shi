package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RemindershiApplication
import com.example.data.preferences.UserPreferencesRepository
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.DarkModeConfig
import com.example.model.FocusSession
import com.example.model.ProofPhotoRecord
import com.example.model.TaskCategory
import com.example.model.TaskItem
import com.example.model.TaskPriority
import com.example.model.TaskRecurrence
import com.example.model.ThemePreset
import com.example.util.AudioHapticHelper
import com.example.util.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class RemindershiViewModel(application: Application) : AndroidViewModel(application) {

    private val app = getApplication<RemindershiApplication>()
    private val taskRepo = app.taskRepository
    private val appBlockerRepo = app.appBlockerRepository
    private val prefs = app.preferencesRepository

    val isOnboardingCompleted: StateFlow<Boolean> = prefs.isOnboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val themePreset: StateFlow<ThemePreset> = prefs.themePreset
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePreset.NATURAL_TONES)

    val darkModeConfig: StateFlow<DarkModeConfig> = prefs.darkModeConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DarkModeConfig.SYSTEM)

    val emergencyPin: StateFlow<String> = prefs.emergencyPin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "1234")

    val isCommitmentLockEnabled: StateFlow<Boolean> = prefs.isCommitmentLockEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val defaultGracePeriodMinutes: StateFlow<Int> = prefs.defaultGracePeriodMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    val isEscalatingNudgesEnabled: StateFlow<Boolean> = prefs.isEscalatingNudgesEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val currentStreak: StateFlow<Int> = prefs.currentStreak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bestStreak: StateFlow<Int> = prefs.bestStreak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // User Profile Customization
    val userName: StateFlow<String> = prefs.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "RS")

    val userEmail: StateFlow<String> = prefs.userEmail
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "hello@focus.app")

    val userBio: StateFlow<String> = prefs.userBio
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Locking distractions & staying accountable.")

    val userProfilePhotoUri: StateFlow<String?> = prefs.userProfilePhotoUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userDailyGoalMinutes: StateFlow<Int> = prefs.userDailyGoalMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 120)

    val userEmergencyContactName: StateFlow<String> = prefs.userEmergencyContactName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Accountability Partner")

    val userEmergencyContactInfo: StateFlow<String> = prefs.userEmergencyContactInfo
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val userCommitmentLevel: StateFlow<String> = prefs.userCommitmentLevel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Strict Lockdown")

    val emergencyUnlocksCount: StateFlow<Int> = taskRepo.emergencyUnlocksCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val blockedPackages: StateFlow<Set<String>> = prefs.blockedPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferencesRepository.defaultDistractingPackages)

    val activeFocusTaskId: StateFlow<Long> = prefs.activeFocusTaskId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), -1L)

    val activeFocusStartTime: StateFlow<Long> = prefs.activeFocusStartTime
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val activeFocusDurationMinutes: StateFlow<Int> = prefs.activeFocusDurationMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 25)

    val defaultFocusDurationMinutes: StateFlow<Int> = activeFocusDurationMinutes
    val notificationsEnabled: StateFlow<Boolean> = isEscalatingNudgesEnabled
    val strictModeEnabled: StateFlow<Boolean> = isCommitmentLockEnabled

    val pendingTasks: StateFlow<List<TaskItem>> = taskRepo.pendingTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedTasks: StateFlow<List<TaskItem>> = taskRepo.completedTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProofs: StateFlow<List<ProofPhotoRecord>> = taskRepo.allProofs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFocusSessions: StateFlow<List<FocusSession>> = taskRepo.allFocusSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeFocusTask: StateFlow<TaskItem?> = taskRepo.activeFocusTask
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val productivityScore: StateFlow<Int> = taskRepo.productivityScore
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    // Installed apps for blocker settings
    private val _installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val installedApps: StateFlow<List<AppInfo>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(false)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    // Timer seconds elapsed during active focus
    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    init {
        loadInstalledApps()
        startFocusTimerLoop()
    }

    fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoadingApps.value = true
            val apps = appBlockerRepo.getInstalledApps()
            _installedApps.value = apps
            _isLoadingApps.value = false
        }
    }

    private fun startFocusTimerLoop() {
        viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                val start = prefs.activeFocusStartTime.first()
                if (start > 0) {
                    val now = System.currentTimeMillis()
                    _elapsedSeconds.value = (now - start) / 1000
                } else {
                    _elapsedSeconds.value = 0L
                }
                delay(1000)
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefs.setOnboardingCompleted(true)
        }
    }

    fun setThemePreset(preset: ThemePreset) {
        viewModelScope.launch {
            prefs.setThemePreset(preset)
        }
    }

    fun setDarkModeConfig(config: DarkModeConfig) {
        viewModelScope.launch {
            prefs.setDarkModeConfig(config)
        }
    }

    fun setEmergencyPin(pin: String) {
        viewModelScope.launch {
            prefs.setEmergencyPin(pin)
        }
    }

    fun setCommitmentLock(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setCommitmentLock(enabled)
        }
    }

    fun setGracePeriod(minutes: Int) {
        viewModelScope.launch {
            prefs.setGracePeriodMinutes(minutes)
        }
    }

    fun setEscalatingNudges(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setEscalatingNudges(enabled)
        }
    }

    fun updateThemePreset(preset: ThemePreset) = setThemePreset(preset)
    fun updateDarkModeConfig(config: DarkModeConfig) = setDarkModeConfig(config)
    fun updateEmergencyPin(pin: String) = setEmergencyPin(pin)
    fun updateStrictMode(enabled: Boolean) = setCommitmentLock(enabled)
    fun updateNotificationsEnabled(enabled: Boolean) = setEscalatingNudges(enabled)
    fun updateDefaultFocusDuration(minutes: Int) {
        viewModelScope.launch {
            prefs.setActiveFocusSession(-1L, 0L, minutes)
        }
    }

    fun toggleAppBlock(packageName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            appBlockerRepo.toggleBlockPackage(packageName)
            // Update local list
            val updated = _installedApps.value.map {
                if (it.packageName == packageName) it.copy(isBlocked = !it.isBlocked) else it
            }
            _installedApps.value = updated
        }
    }

    fun blockAllInCategory(category: AppCategory, block: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            appBlockerRepo.blockCategory(category, block)
            loadInstalledApps()
        }
    }

    fun blockAllApps(block: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            appBlockerRepo.blockAllApps(block)
            loadInstalledApps()
        }
    }

    fun refreshInstalledApps() {
        loadInstalledApps()
    }

    fun saveTask(
        id: Long = 0,
        title: String,
        description: String,
        category: TaskCategory,
        dueTimestamp: Long,
        reminderMinutes: Int,
        priority: TaskPriority,
        recurrence: TaskRecurrence,
        focusDurationMinutes: Int,
        gracePeriodMinutes: Int,
        blockedPackages: List<String>
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val task = TaskItem(
                id = id,
                title = title.trim(),
                description = description.trim(),
                category = category,
                dueTimestamp = dueTimestamp,
                reminderMinutesBefore = reminderMinutes,
                priority = priority,
                recurrence = recurrence,
                focusDurationMinutes = focusDurationMinutes,
                gracePeriodMinutes = gracePeriodMinutes,
                blockedPackages = blockedPackages
            )
            val newId = taskRepo.insertTask(task)
            val savedTask = task.copy(id = if (id == 0L) newId else id)
            ReminderScheduler.scheduleTaskReminders(getApplication(), savedTask)
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch(Dispatchers.IO) {
            ReminderScheduler.cancelTaskReminders(getApplication(), task.id)
            taskRepo.deleteTask(task)
        }
    }

    fun updateUserProfile(
        name: String,
        email: String,
        bio: String,
        photoUri: String?,
        dailyGoalMinutes: Int,
        emergencyContactName: String,
        emergencyContactInfo: String,
        commitmentLevel: String
    ) {
        viewModelScope.launch {
            prefs.setUserProfile(
                name = name.trim().ifBlank { "RS" },
                email = email.trim(),
                bio = bio.trim(),
                photoUri = photoUri,
                dailyGoalMinutes = dailyGoalMinutes,
                emergencyContactName = emergencyContactName.trim(),
                emergencyContactInfo = emergencyContactInfo.trim(),
                commitmentLevel = commitmentLevel
            )
        }
    }

    fun updateUserPhoto(photoUri: String?) {
        viewModelScope.launch {
            prefs.setUserPhotoUri(photoUri)
        }
    }

    fun startCustomFocusSession(
        customTaskTitle: String,
        durationMinutes: Int,
        category: TaskCategory = TaskCategory.WORK,
        priority: TaskPriority = TaskPriority.HIGH,
        dueTimestamp: Long = System.currentTimeMillis() + (durationMinutes * 60 * 1000L),
        onStarted: (Long) -> Unit = {}
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val title = customTaskTitle.trim().ifBlank { "Focus Session (${durationMinutes}m)" }
            val task = TaskItem(
                id = 0,
                title = title,
                description = "Custom Focus Timer Lock ($durationMinutes min)",
                category = category,
                dueTimestamp = dueTimestamp,
                reminderMinutesBefore = 10,
                priority = priority,
                recurrence = TaskRecurrence.ONCE,
                focusDurationMinutes = durationMinutes,
                gracePeriodMinutes = 5,
                blockedPackages = emptyList()
            )
            val newId = taskRepo.insertTask(task)
            val createdTask = task.copy(id = newId)
            ReminderScheduler.scheduleTaskReminders(getApplication(), createdTask)

            val blockedCount = prefs.getBlockedPackagesDirect().size
            taskRepo.startFocusSession(createdTask, blockedCount)
            appBlockerRepo.startBlockerService(
                taskTitle = createdTask.title,
                taskId = createdTask.id,
                durationMinutes = durationMinutes
            )
            AudioHapticHelper.playLockTriggerHaptic(getApplication())
            onStarted(newId)
        }
    }

    fun startFocusSession(task: TaskItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val blockedCount = prefs.getBlockedPackagesDirect().size
            taskRepo.startFocusSession(task, blockedCount)
            appBlockerRepo.startBlockerService(
                taskTitle = task.title,
                taskId = task.id,
                durationMinutes = task.focusDurationMinutes
            )
            AudioHapticHelper.playLockTriggerHaptic(getApplication())
        }
    }

    fun submitPhotoProof(
        task: TaskItem,
        photoPath: String,
        note: String = "",
        onCompleted: (Int) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val newStreak = taskRepo.completeTaskWithPhotoProof(task, photoPath, note)
            appBlockerRepo.stopBlockerService()
            ReminderScheduler.cancelTaskReminders(getApplication(), task.id)
            AudioHapticHelper.playUnlockSuccessHaptic(getApplication())
            onCompleted(newStreak)
        }
    }

    fun emergencyUnlock(task: TaskItem?) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepo.emergencyUnlock(task)
            appBlockerRepo.stopBlockerService()
            AudioHapticHelper.playButtonClickHaptic(getApplication())
        }
    }

    fun resetAppData(onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepo.clearAllData()
            prefs.clearAll()
            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }

    fun generateReportCsv(context: android.content.Context, uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val tasks = taskRepo.allTasks.firstOrNull() ?: emptyList()
                val proofs = taskRepo.allProofs.firstOrNull() ?: emptyList()
                val sessions = taskRepo.allFocusSessions.firstOrNull() ?: emptyList()
                
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                    writer.write("--- REMINDERSHI EXPORT REPORT ---\n\n")
                    writer.write("TASKS\n")
                    writer.write("ID,Title,Category,Priority,Completed\n")
                    tasks.forEach { t ->
                        writer.write("${t.id},\"${t.title}\",${t.category.name},${t.priority.name},${t.isCompleted}\n")
                    }
                    
                    writer.write("\nFOCUS SESSIONS\n")
                    writer.write("ID,TaskTitle,Duration(s),DistractionsBlocked\n")
                    sessions.forEach { s ->
                        writer.write("${s.id},\"${s.taskTitle}\",${s.durationSeconds},${s.distractionAttemptsBlocked}\n")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
