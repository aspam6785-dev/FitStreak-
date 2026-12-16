package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StepLogDao {
    @Query("SELECT * FROM step_logs ORDER BY dateIso DESC, createdAt DESC, id DESC")
    fun observeAll(): Flow<List<StepLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StepLogEntity): Long

    @Query("DELETE FROM step_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM step_logs WHERE dateIso = :dateIso")
    suspend fun deleteByDate(dateIso: String)

    @Query("DELETE FROM step_logs")
    suspend fun deleteAll()
}
