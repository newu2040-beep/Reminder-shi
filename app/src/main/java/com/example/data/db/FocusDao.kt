package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.FocusSession
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusDao {

    @Query("SELECT * FROM focus_sessions ORDER BY startTimestamp DESC")
    fun getAllFocusSessions(): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions WHERE taskId = :taskId ORDER BY startTimestamp DESC")
    fun getSessionsForTask(taskId: Long): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions WHERE endTimestamp IS NULL ORDER BY startTimestamp DESC LIMIT 1")
    suspend fun getActiveSession(): FocusSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSession): Long

    @Update
    suspend fun updateSession(session: FocusSession)

    @Query("SELECT SUM(durationSeconds) FROM focus_sessions WHERE isCompletedWithProof = 1")
    fun getTotalFocusSeconds(): Flow<Long?>

    @Query("SELECT SUM(distractionAttemptsBlocked) FROM focus_sessions")
    fun getTotalDistractionsBlocked(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE isEmergencyUnlocked = 1")
    fun getEmergencyUnlocksCount(): Flow<Int>

    @Query("DELETE FROM focus_sessions")
    suspend fun clearAllSessions()
}
