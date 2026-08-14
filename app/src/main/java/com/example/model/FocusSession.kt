package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskId: Long,
    val taskTitle: String,
    val startTimestamp: Long = System.currentTimeMillis(),
    val endTimestamp: Long? = null,
    val durationSeconds: Long = 0,
    val isCompletedWithProof: Boolean = false,
    val isEmergencyUnlocked: Boolean = false,
    val blockedAppsCount: Int = 0,
    val distractionAttemptsBlocked: Int = 0
)
