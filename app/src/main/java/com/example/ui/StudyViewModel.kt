package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.ChatTurn
import com.example.data.ai.EnergyLevel
import com.example.data.ai.ExplanationLevel
import com.example.data.ai.GeneratedFlashcard
import com.example.data.ai.GeneratedQuizQuestion
import com.example.data.ai.QuizDifficulty
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DeckWithCards
import com.example.data.local.QuizHistoryEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.StudyPlanEntity
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LastSearchResult(
    val id: Long,
    val query: String,
    val answer: String,
    val timestampMillis: Long,
)

data class PomodoroState(
    val isFocusPhase: Boolean = true,
    val focusMinutes: Int = 25,
    val breakMinutes: Int = 5,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
)

data class StudyUiState(
    // Global Search
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val lastSearch: LastSearchResult? = null,
    val historyFilter: String = "",

    // Concept Simplifier (ELI5)
    val simplifyTopic: String = "",
    val simplifyLevel: ExplanationLevel = ExplanationLevel.FIVE_YEAR_OLD,
    val simplifyResult: String? = null,
    val isSimplifying: Boolean = false,

    // Flashcards
    val flashcardTopic: String = "",
    val flashcardCount: Int = 5,
    val activeDeckTopic: String = "",
    val activeCards: List<GeneratedFlashcard> = emptyList(),
    val currentCardIndex: Int = 0,
    val isCardFlipped: Boolean = false,
    val isGeneratingCards: Boolean = false,

    // Quiz
    val quizTopic: String = "",
    val quizDifficulty: QuizDifficulty = QuizDifficulty.BEGINNER,
    val activeQuizTopic: String = "",
    val currentQuiz: List<GeneratedQuizQuestion> = emptyList(),
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val isQuizSubmitted: Boolean = false,
    val quizScore: Int = 0,
    val isGeneratingQuiz: Boolean = false,

    // Study Planner
    val planSubject: String = "",
    val planMinutes: Int = 120,
    val planEnergy: EnergyLevel = EnergyLevel.FOCUSED,
    val planResult: String? = null,
    val isGeneratingPlan: Boolean = false,
    val pomodoro: PomodoroState = PomodoroState(),

    // Chat
    val isSendingChat: Boolean = false,

    // Transient error / status
    val errorMessage: String? = null,
    val isPlaceholderMode: Boolean = true,
)

class StudyViewModel(
    private val studyRepository: StudyRepository,
    private val aiRepository: AiRepository,
    private val welcomeMessage: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StudyUiState(isPlaceholderMode = aiRepository.isPlaceholderMode)
    )
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    val searchHistory: StateFlow<List<SearchHistoryEntity>> =
        studyRepository.searchHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val savedDecks: StateFlow<List<DeckWithCards>> =
        studyRepository.decksWithCards.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val quizHistory: StateFlow<List<QuizHistoryEntity>> =
        studyRepository.quizHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val savedPlans: StateFlow<List<StudyPlanEntity>> =
        studyRepository.studyPlans.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val chatMessages: StateFlow<List<ChatMessageEntity>> =
        studyRepository.chatMessages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private var timerJob: Job? = null
    private var seededWelcome = false

    init {
        viewModelScope.launch {
            studyRepository.chatMessages.collect { messages ->
                if (!seededWelcome && messages.isEmpty()) {
                    seededWelcome = true
                    studyRepository.addChatMessage("assistant", welcomeMessage)
                } else if (messages.isNotEmpty()) {
                    seededWelcome = true
                }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // --- Global Search & History ---
    fun onSearchQueryChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun runSearch(explicitQuery: String? = null) {
        val query = (explicitQuery ?: _uiState.value.searchQuery).trim()
        if (query.isEmpty() || _uiState.value.isSearching) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, searchQuery = "", errorMessage = null) }
            try {
                val answer = aiRepository.search(query)
                val now = System.currentTimeMillis()
                val id = studyRepository.saveSearch(query, answer)
                _uiState.update {
                    it.copy(
                        isSearching = false,
                        lastSearch = LastSearchResult(id, query, answer, now),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSearching = false, errorMessage = e.localizedMessage ?: "Search failed.")
                }
            }
        }
    }

    fun closeLastSearch() {
        _uiState.update { it.copy(lastSearch = null) }
    }

    fun onHistoryFilterChange(value: String) {
        _uiState.update { it.copy(historyFilter = value) }
    }

    fun deleteSearch(id: Long) {
        viewModelScope.launch {
            studyRepository.deleteSearch(id)
            _uiState.update { state ->
                if (state.lastSearch?.id == id) state.copy(lastSearch = null) else state
            }
        }
    }

    fun clearAllSearches() {
        viewModelScope.launch {
            studyRepository.clearSearches()
            _uiState.update { it.copy(lastSearch = null, historyFilter = "") }
        }
    }

    fun buildHistoryExportJson(): String = studyRepository.exportHistoryAsJson(searchHistory.value)

    // --- Concept Simplifier (ELI5) ---
    fun onSimplifyTopicChange(value: String) {
        _uiState.update { it.copy(simplifyTopic = value) }
    }

    fun onSimplifyLevelChange(level: ExplanationLevel) {
        _uiState.update { it.copy(simplifyLevel = level) }
    }

    fun simplifyConcept(explicitTopic: String? = null) {
        val topic = (explicitTopic ?: _uiState.value.simplifyTopic).trim()
        if (topic.isEmpty() || _uiState.value.isSimplifying) return
        val level = _uiState.value.simplifyLevel
        viewModelScope.launch {
            _uiState.update { it.copy(simplifyTopic = topic, isSimplifying = true, errorMessage = null) }
            try {
                val result = aiRepository.simplifyConcept(topic, level)
                _uiState.update { it.copy(isSimplifying = false, simplifyResult = result) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSimplifying = false, errorMessage = e.localizedMessage ?: "Simplification failed.")
                }
            }
        }
    }

    // --- Flashcards ---
    fun onFlashcardTopicChange(value: String) {
        _uiState.update { it.copy(flashcardTopic = value) }
    }

    fun onFlashcardCountChange(count: Int) {
        _uiState.update { it.copy(flashcardCount = count.coerceIn(3, 10)) }
    }

    fun generateFlashcards(explicitTopic: String? = null) {
        val topic = (explicitTopic ?: _uiState.value.flashcardTopic).trim()
        if (topic.isEmpty() || _uiState.value.isGeneratingCards) return
        val count = _uiState.value.flashcardCount
        viewModelScope.launch {
            _uiState.update { it.copy(flashcardTopic = topic, isGeneratingCards = true, errorMessage = null) }
            try {
                val cards = aiRepository.generateFlashcards(topic, count)
                studyRepository.saveDeck(topic, cards.map { it.front to it.back })
                _uiState.update {
                    it.copy(
                        isGeneratingCards = false,
                        activeDeckTopic = topic,
                        activeCards = cards,
                        currentCardIndex = 0,
                        isCardFlipped = false,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isGeneratingCards = false, errorMessage = e.localizedMessage ?: "Deck generation failed.")
                }
            }
        }
    }

    fun openSavedDeck(deckWithCards: DeckWithCards) {
        val sorted = deckWithCards.cards.sortedBy { it.orderIndex }
        _uiState.update {
            it.copy(
                activeDeckTopic = deckWithCards.deck.topic,
                activeCards = sorted.map { card -> GeneratedFlashcard(card.front, card.back) },
                currentCardIndex = 0,
                isCardFlipped = false,
            )
        }
    }

    fun deleteSavedDeck(deckId: Long) {
        viewModelScope.launch {
            studyRepository.deleteDeck(deckId)
        }
    }

    fun flipCard() {
        _uiState.update { it.copy(isCardFlipped = !it.isCardFlipped) }
    }

    fun nextCard() {
        _uiState.update { state ->
            if (state.currentCardIndex < state.activeCards.lastIndex) {
                state.copy(currentCardIndex = state.currentCardIndex + 1, isCardFlipped = false)
            } else {
                state
            }
        }
    }

    fun prevCard() {
        _uiState.update { state ->
            if (state.currentCardIndex > 0) {
                state.copy(currentCardIndex = state.currentCardIndex - 1, isCardFlipped = false)
            } else {
                state
            }
        }
    }

    // --- Quiz ---
    fun onQuizTopicChange(value: String) {
        _uiState.update { it.copy(quizTopic = value) }
    }

    fun onQuizDifficultyChange(difficulty: QuizDifficulty) {
        _uiState.update { it.copy(quizDifficulty = difficulty) }
    }

    fun generateQuiz(explicitTopic: String? = null) {
        val topic = (explicitTopic ?: _uiState.value.quizTopic).trim()
        if (topic.isEmpty() || _uiState.value.isGeneratingQuiz) return
        val difficulty = _uiState.value.quizDifficulty
        viewModelScope.launch {
            _uiState.update { it.copy(quizTopic = topic, isGeneratingQuiz = true, errorMessage = null) }
            try {
                val questions = aiRepository.generateQuiz(topic, difficulty)
                _uiState.update {
                    it.copy(
                        isGeneratingQuiz = false,
                        activeQuizTopic = topic,
                        currentQuiz = questions,
                        selectedAnswers = emptyMap(),
                        isQuizSubmitted = false,
                        quizScore = 0,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isGeneratingQuiz = false, errorMessage = e.localizedMessage ?: "Quiz generation failed.")
                }
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        if (_uiState.value.isQuizSubmitted) return
        _uiState.update { state ->
            val updated = state.selectedAnswers.toMutableMap().apply { put(questionIndex, optionIndex) }
            state.copy(selectedAnswers = updated)
        }
    }

    fun submitQuiz() {
        val state = _uiState.value
        if (state.currentQuiz.isEmpty() || state.isQuizSubmitted) return
        val score = state.currentQuiz.indices.count { i ->
            val pickedIdx = state.selectedAnswers[i] ?: -1
            val picked = state.currentQuiz[i].options.getOrNull(pickedIdx)
            picked == state.currentQuiz[i].answer
        }
        _uiState.update { it.copy(isQuizSubmitted = true, quizScore = score) }
        viewModelScope.launch {
            studyRepository.saveQuizResult(
                topic = state.activeQuizTopic.ifBlank { "General Study" },
                difficulty = state.quizDifficulty.shortLabel,
                score = score,
                total = state.currentQuiz.size,
            )
        }
    }

    fun resetQuiz() {
        _uiState.update {
            it.copy(
                currentQuiz = emptyList(),
                activeQuizTopic = "",
                selectedAnswers = emptyMap(),
                isQuizSubmitted = false,
                quizScore = 0,
            )
        }
    }

    fun deleteQuizHistory(id: Long) {
        viewModelScope.launch {
            studyRepository.deleteQuizHistory(id)
        }
    }

    // --- Study Planner & Pomodoro Timer ---
    fun onPlanSubjectChange(value: String) {
        _uiState.update { it.copy(planSubject = value) }
    }

    fun onPlanMinutesChange(minutes: Int) {
        _uiState.update { it.copy(planMinutes = minutes.coerceIn(30, 480)) }
    }

    fun onPlanEnergyChange(energy: EnergyLevel) {
        _uiState.update { it.copy(planEnergy = energy) }
    }

    fun generateStudyPlan() {
        val subject = _uiState.value.planSubject.trim()
        if (subject.isEmpty() || _uiState.value.isGeneratingPlan) return
        val minutes = _uiState.value.planMinutes
        val energy = _uiState.value.planEnergy
        val (focusMins, breakMins) = when (energy) {
            EnergyLevel.FATIGUED -> 20 to 7
            EnergyLevel.CASUAL -> 25 to 5
            EnergyLevel.FOCUSED -> 40 to 8
            EnergyLevel.EXAM_CRUNCH -> 30 to 5
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPlan = true, errorMessage = null) }
            try {
                val plan = aiRepository.generateStudyPlan(subject, minutes, energy)
                studyRepository.saveStudyPlan(subject, minutes, energy.shortLabel, plan)
                _uiState.update {
                    it.copy(
                        isGeneratingPlan = false,
                        planResult = plan,
                        pomodoro = PomodoroState(
                            isFocusPhase = true,
                            focusMinutes = focusMins,
                            breakMinutes = breakMins,
                            remainingSeconds = focusMins * 60,
                            isRunning = false,
                        ),
                    )
                }
                timerJob?.cancel()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isGeneratingPlan = false, errorMessage = e.localizedMessage ?: "Plan generation failed.")
                }
            }
        }
    }

    fun openSavedPlan(plan: StudyPlanEntity) {
        _uiState.update {
            it.copy(
                planSubject = plan.subject,
                planMinutes = plan.totalMinutes,
                planResult = plan.contentMarkdown,
            )
        }
    }

    fun deleteSavedPlan(id: Long) {
        viewModelScope.launch { studyRepository.deleteStudyPlan(id) }
    }

    fun togglePomodoroTimer() {
        val current = _uiState.value.pomodoro
        if (current.isRunning) {
            timerJob?.cancel()
            _uiState.update { it.copy(pomodoro = it.pomodoro.copy(isRunning = false)) }
        } else {
            _uiState.update { it.copy(pomodoro = it.pomodoro.copy(isRunning = true)) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1_000L)
                    val p = _uiState.value.pomodoro
                    if (!p.isRunning) break
                    if (p.remainingSeconds > 1) {
                        _uiState.update {
                            it.copy(pomodoro = it.pomodoro.copy(remainingSeconds = p.remainingSeconds - 1))
                        }
                    } else {
                        val nextFocus = !p.isFocusPhase
                        val nextSeconds = (if (nextFocus) p.focusMinutes else p.breakMinutes) * 60
                        _uiState.update {
                            it.copy(
                                pomodoro = p.copy(
                                    isFocusPhase = nextFocus,
                                    remainingSeconds = nextSeconds,
                                    isRunning = false,
                                )
                            )
                        }
                        break
                    }
                }
            }
        }
    }

    fun resetPomodoroTimer() {
        timerJob?.cancel()
        _uiState.update { state ->
            val p = state.pomodoro
            val secs = (if (p.isFocusPhase) p.focusMinutes else p.breakMinutes) * 60
            state.copy(pomodoro = p.copy(remainingSeconds = secs, isRunning = false))
        }
    }

    fun switchPomodoroPhase(focusPhase: Boolean) {
        timerJob?.cancel()
        _uiState.update { state ->
            val p = state.pomodoro
            val secs = (if (focusPhase) p.focusMinutes else p.breakMinutes) * 60
            state.copy(pomodoro = p.copy(isFocusPhase = focusPhase, remainingSeconds = secs, isRunning = false))
        }
    }

    // --- Chat / Study Buddy ---
    fun sendChatMessage(text: String) {
        val message = text.trim()
        if (message.isEmpty() || _uiState.value.isSendingChat) return
        val recentHistory = chatMessages.value.takeLast(6).map { ChatTurn(it.role, it.content) }
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingChat = true, errorMessage = null) }
            try {
                studyRepository.addChatMessage("user", message)
                val reply = aiRepository.chat(recentHistory, message)
                studyRepository.addChatMessage("assistant", reply)
                _uiState.update { it.copy(isSendingChat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSendingChat = false, errorMessage = e.localizedMessage ?: "Failed to send message.")
                }
            }
        }
    }

    fun resetChat() {
        viewModelScope.launch {
            studyRepository.resetChat(welcomeMessage)
        }
    }

    companion object {
        fun provideFactory(
            studyRepository: StudyRepository,
            aiRepository: AiRepository,
            welcomeMessage: String,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StudyViewModel(studyRepository, aiRepository, welcomeMessage) as T
            }
        }
    }
}
