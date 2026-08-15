package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.ProofPhotoRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface ProofDao {

    @Query("SELECT * FROM proof_photos ORDER BY capturedTimestamp DESC")
    fun getAllProofs(): Flow<List<ProofPhotoRecord>>

    @Query("SELECT * FROM proof_photos WHERE taskId = :taskId LIMIT 1")
    fun getProofForTask(taskId: Long): Flow<ProofPhotoRecord?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProof(proof: ProofPhotoRecord): Long

    @Query("DELETE FROM proof_photos WHERE id = :id")
    suspend fun deleteProofById(id: Long)

    @Query("SELECT COUNT(*) FROM proof_photos")
    fun getTotalProofsCount(): Flow<Int>

    @Query("DELETE FROM proof_photos")
    suspend fun clearAllProofs()
}
