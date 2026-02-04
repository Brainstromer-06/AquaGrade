package com.example.fish_edible_test.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assessments")
data class AssessmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val fishType: String,
    val totalScore: Int,
    val isEdible: Boolean,
    val notes: String,
    val selections: String,   // format: "1=0,2=1,3=2,..."
    val imageUri: String? = null   // ★ ADD THIS LINE
)

