package com.example.fish_edible_test.data

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.fish_edible_test.utils.ImageUtils
import kotlinx.coroutines.flow.Flow

class AssessmentRepository(private val context: Context) {
    private val dao = AppDatabase.getInstance(context).assessmentDao()

    suspend fun insertAssessment(
        fishType: String,
        totalScore: Int,
        isEdible: Boolean,
        notes: String,
        selections: Map<Int, Int>,
        imageUri: String?
    ): Long {
        val selectionsString = selections.entries.joinToString(",") { "${it.key}=${it.value}" }
        val entity = AssessmentEntity(
            timestampMs = System.currentTimeMillis(),
            fishType = fishType,
            totalScore = totalScore,
            isEdible = isEdible,
            notes = notes,
            selections = selectionsString,
            imageUri = imageUri?.let {


                ImageUtils.saveImageToInternalStorage(context, it)
            }



        )
        return dao.insert(entity)
    }

    fun getAllAssessments(): Flow<List<AssessmentEntity>> = dao.getAll()

    suspend fun deleteAssessment(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAllAssessments() {
        dao.deleteAll()
    }


}



