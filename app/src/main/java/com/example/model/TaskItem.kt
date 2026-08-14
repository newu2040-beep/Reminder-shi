package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskPriority(val title: String, val level: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent 🔥", 4)
}

enum class TaskRecurrence(val label: String) {
    NONE("One-time"),
    DAILY("Every day"),
    WEEKLY("Every week"),
    WORKDAYS("Mon – Fri");

    val displayName: String get() = label

    companion object {
        val ONCE = NONE
    }
}

enum class TaskCategory(val displayName: String, val iconName: String) {
    WORK("Work", "work"),
    STUDY("Study", "school"),
    FITNESS("Fitness", "fitness_center"),
    CHORES("Chores", "cleaning_services"),
    HEALTH("Health", "favorite"),
    PROJECT("Project", "rocket_launch"),
    OTHER("Other", "task_alt")
}

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.WORK,
    val dueTimestamp: Long, // Epoch millis
    val reminderMinutesBefore: Int = 15,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val recurrence: TaskRecurrence = TaskRecurrence.NONE,
    val blockedPackages: List<String> = emptyList(), // Specific apps to block, or empty for master list
    val isCompleted: Boolean = false,
    val completedTimestamp: Long? = null,
    val proofPhotoPath: String? = null,
    val completionNote: String = "",
    val focusDurationMinutes: Int = 25,
    val gracePeriodMinutes: Int = 5,
    val isFocusActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
