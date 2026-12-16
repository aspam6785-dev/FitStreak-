package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterLogDao {
    @Query("SELECT * FROM water_logs ORDER BY dateIso DESC, createdAt DESC, id DESC")
    fun observeAll(): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WaterLogEntity): Long

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM water_logs WHERE dateIso = :dateIso")
    suspend fun deleteByDate(dateIso: String)

    @Query("DELETE FROM water_logs")
    suspend fun deleteAll()
}
