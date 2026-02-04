package com.example.fish_edible_test.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AssessmentEntity): Long

    @Query("SELECT * FROM assessments ORDER BY timestampMs DESC")
    fun getAll(): Flow<List<AssessmentEntity>>

    @Query("DELETE FROM assessments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM assessments")
    suspend fun deleteAll()
}





