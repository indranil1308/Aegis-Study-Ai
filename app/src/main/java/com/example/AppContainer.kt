package com.example

import android.content.Context
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AegisDatabase
import com.example.data.repository.StudyRepository

class AppContainer(context: Context) {
    private val database: AegisDatabase by lazy { AegisDatabase.getInstance(context) }

    val studyRepository: StudyRepository by lazy {
        StudyRepository(database.aegisDao())
    }

    val aiRepository: AiRepository by lazy {
        PlaceholderAiRepository()
    }
}
