package com.example.data.repository

import com.example.data.db.FocusDao
import com.example.data.db.ProofDao
import com.example.data.db.TaskDao
import com.example.data.preferences.UserPreferencesRepository
import com.example.model.FocusSession
import com.example.model.ProofPhotoRecord
import com.example.model.TaskItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class TaskRepository(
    private val taskDao: TaskDao,
    private val proofDao: ProofDao,
    private val focusDao: FocusDao,
    private val preferencesRepository: UserPreferencesRepository
) {

    val allTasks: Flow<List<TaskItem>> = taskDao.getAllTasks()
    val pendingTasks: Flow<List<TaskItem>> = taskDao.getPendingTasks()
    val completedTasks: Flow<List<TaskItem>> = taskDao.getCompletedTasks()
    val allProofs: Flow<List<ProofPhotoRecord>> = proofDao.getAllProofs()
    val allFocusSessions: Flow<List<FocusSession>> = focusDao.getAllFocusSessions()
    val activeFocusTask: Flow<TaskItem?> = taskDao.getActiveFocusTask()

    val totalCompletedCount: Flow<Int> = taskDao.getCompletedTasksCount()
    val totalTasksCount: Flow<Int> = taskDao.getTotalTasksCount()
    val totalProofsCount: Flow<Int> = proofDao.getTotalProofsCount()
    val emergencyUnlocksCount: Flow<Int> = focusDao.getEmergencyUnlocksCount()

    // Calculate Focus Productivity Score (0 - 100)
    val productivityScore: Flow<Int> = combine(
        totalTasksCount,
        totalCompletedCount,
        preferencesRepository.currentStreak
    ) { total, completed, streak ->
        if (total == 0) 100
        else {
            val completionRate = (completed.toFloat() / total.toFloat()) * 70f
            val streakBonus = (streak.coerceAtMost(10) * 3f)
            (completionRate + streakBonus).toInt().coerceIn(0, 100)
        }
    }

    suspend fun getTaskById(id: Long): TaskItem? = taskDao.getTaskByIdDirect(id)

    suspend fun getActiveFocusTaskDirect(): TaskItem? = taskDao.getActiveFocusTaskDirect()

    suspend fun insertTask(task: TaskItem): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: TaskItem) = taskDao.updateTask(task)

    suspend fun deleteTask(task: TaskItem) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(id: Long) = taskDao.deleteTaskById(id)

    suspend fun startFocusSession(task: TaskItem, blockedCount: Int): Long {
        taskDao.clearAllActiveFocus()
        taskDao.setTaskActiveFocus(task.id)
        preferencesRepository.setActiveFocusSession(
            taskId = task.id,
            startTime = System.currentTimeMillis(),
            durationMinutes = task.focusDurationMinutes
        )
        return focusDao.insertSession(
            FocusSession(
                taskId = task.id,
                taskTitle = task.title,
                startTimestamp = System.currentTimeMillis(),
                blockedAppsCount = blockedCount
            )
        )
    }

    suspend fun completeTaskWithPhotoProof(
        task: TaskItem,
        photoPath: String,
        note: String = ""
    ): Int {
        val newStreak = preferencesRepository.updateStreakOnTaskCompletion()
        val now = System.currentTimeMillis()

        // 1. Insert photo proof record
        proofDao.insertProof(
            ProofPhotoRecord(
                taskId = task.id,
                taskTitle = task.title,
                category = task.category.displayName,
                photoPath = photoPath,
                capturedTimestamp = now,
                note = note,
                streakAtCompletion = newStreak
            )
        )

        // 2. Mark task completed
        taskDao.updateTask(
            task.copy(
                isCompleted = true,
                completedTimestamp = now,
                proofPhotoPath = photoPath,
                isFocusActive = false
            )
        )

        // 3. Update focus session
        val activeSession = focusDao.getActiveSession()
        if (activeSession != null && activeSession.taskId == task.id) {
            val duration = (now - activeSession.startTimestamp) / 1000
            focusDao.updateSession(
                activeSession.copy(
                    endTimestamp = now,
                    durationSeconds = duration,
                    isCompletedWithProof = true
                )
            )
        }

        // 4. Clear active focus preferences
        preferencesRepository.clearActiveFocusSession()

        return newStreak
    }

    suspend fun emergencyUnlock(task: TaskItem?) {
        val now = System.currentTimeMillis()
        if (task != null) {
            taskDao.updateTask(task.copy(isFocusActive = false))
        }
        val activeSession = focusDao.getActiveSession()
        if (activeSession != null) {
            val duration = (now - activeSession.startTimestamp) / 1000
            focusDao.updateSession(
                activeSession.copy(
                    endTimestamp = now,
                    durationSeconds = duration,
                    isEmergencyUnlocked = true
                )
            )
        }
        preferencesRepository.clearActiveFocusSession()
    }

    suspend fun recordDistractionAttempt() {
        val activeSession = focusDao.getActiveSession()
        if (activeSession != null) {
            focusDao.updateSession(
                activeSession.copy(
                    distractionAttemptsBlocked = activeSession.distractionAttemptsBlocked + 1
                )
            )
        }
    }

    suspend fun clearAllData() {
        taskDao.clearAllTasks()
        proofDao.clearAllProofs()
        focusDao.clearAllSessions()
    }
}
