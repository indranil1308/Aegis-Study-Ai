package com.example.data.repository

import com.example.data.local.AegisDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DeckWithCards
import com.example.data.local.QuizHistoryEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.StudyPlanEntity
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudyRepository(private val dao: AegisDao) {
    val searchHistory: Flow<List<SearchHistoryEntity>> = dao.observeSearchHistory()
    val decksWithCards: Flow<List<DeckWithCards>> = dao.observeDecksWithCards()
    val quizHistory: Flow<List<QuizHistoryEntity>> = dao.observeQuizHistory()
    val studyPlans: Flow<List<StudyPlanEntity>> = dao.observeStudyPlans()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeChatMessages()

    suspend fun saveSearch(query: String, answer: String): Long =
        dao.insertSearch(SearchHistoryEntity(query = query.trim(), answer = answer))

    suspend fun deleteSearch(id: Long) = dao.deleteSearchById(id)

    suspend fun clearSearches() = dao.clearAllSearches()

    suspend fun saveDeck(topic: String, cards: List<Pair<String, String>>): Long =
        dao.insertDeckWithCards(topic.trim(), cards)

    suspend fun deleteDeck(deckId: Long) = dao.deleteDeckById(deckId)

    suspend fun saveQuizResult(topic: String, difficulty: String, score: Int, total: Int) =
        dao.insertQuizHistory(
            QuizHistoryEntity(
                topic = topic.trim(),
                difficulty = difficulty,
                score = score,
                totalQuestions = total,
            )
        )

    suspend fun deleteQuizHistory(id: Long) = dao.deleteQuizHistoryById(id)

    suspend fun saveStudyPlan(
        subject: String,
        minutes: Int,
        energyLevel: String,
        contentMarkdown: String,
    ): Long = dao.insertStudyPlan(
        StudyPlanEntity(
            subject = subject.trim(),
            totalMinutes = minutes,
            energyLevel = energyLevel,
            contentMarkdown = contentMarkdown,
        )
    )

    suspend fun deleteStudyPlan(id: Long) = dao.deleteStudyPlanById(id)

    suspend fun addChatMessage(role: String, content: String) =
        dao.insertChatMessage(ChatMessageEntity(role = role, content = content))

    suspend fun resetChat(welcomeMessage: String) {
        dao.clearChatMessages()
        dao.insertChatMessage(ChatMessageEntity(role = "assistant", content = welcomeMessage))
    }

    fun exportHistoryAsJson(items: List<SearchHistoryEntity>): String {
        val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("query", item.query)
                .put("answer", item.answer)
                .put("timestamp", formatter.format(Date(item.timestampMillis)))
            array.put(obj)
        }
        return array.toString(2)
    }
}
