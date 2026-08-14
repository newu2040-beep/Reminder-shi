package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "proof_photos")
data class ProofPhotoRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskId: Long,
    val taskTitle: String,
    val category: String,
    val photoPath: String,
    val capturedTimestamp: Long = System.currentTimeMillis(),
    val note: String = "",
    val streakAtCompletion: Int = 1
)
