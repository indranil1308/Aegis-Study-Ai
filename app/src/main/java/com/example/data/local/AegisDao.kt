package com.example.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class DeckWithCards(
    @Embedded val deck: FlashcardDeckEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "deckId",
    )
    val cards: List<FlashcardItemEntity>,
)

@Dao
interface AegisDao {
    // Search History
    @Query("SELECT * FROM search_history ORDER BY timestampMillis DESC LIMIT 200")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(entry: SearchHistoryEntity): Long

    @Query("DELETE FROM search_history WHERE id = :id")
    suspend fun deleteSearchById(id: Long)

    @Query("DELETE FROM search_history")
    suspend fun clearAllSearches()

    // Flashcards
    @Transaction
    @Query("SELECT * FROM flashcard_decks ORDER BY createdAtMillis DESC")
    fun observeDecksWithCards(): Flow<List<DeckWithCards>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: FlashcardDeckEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<FlashcardItemEntity>)

    @Transaction
    suspend fun insertDeckWithCards(topic: String, cards: List<Pair<String, String>>): Long {
        val deckId = insertDeck(FlashcardDeckEntity(topic = topic))
        val items = cards.mapIndexed { index, pair ->
            FlashcardItemEntity(
                deckId = deckId,
                front = pair.first,
                back = pair.second,
                orderIndex = index,
            )
        }
        insertCards(items)
        return deckId
    }

    @Query("DELETE FROM flashcard_decks WHERE id = :deckId")
    suspend fun deleteDeckById(deckId: Long)

    // Quiz History
    @Query("SELECT * FROM quiz_history ORDER BY createdAtMillis DESC LIMIT 50")
    fun observeQuizHistory(): Flow<List<QuizHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizHistory(entry: QuizHistoryEntity)

    @Query("DELETE FROM quiz_history WHERE id = :id")
    suspend fun deleteQuizHistoryById(id: Long)

    // Study Plans
    @Query("SELECT * FROM study_plans ORDER BY createdAtMillis DESC LIMIT 30")
    fun observeStudyPlans(): Flow<List<StudyPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlan(plan: StudyPlanEntity): Long

    @Query("DELETE FROM study_plans WHERE id = :id")
    suspend fun deleteStudyPlanById(id: Long)

    // Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY timestampMillis ASC, id ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()
}
