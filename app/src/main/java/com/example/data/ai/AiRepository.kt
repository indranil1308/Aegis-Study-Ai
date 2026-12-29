package com.example.data.ai

enum class ExplanationLevel(val shortLabel: String, val fullLabel: String) {
    FIVE_YEAR_OLD("5-Year-Old", "5-Year-Old (Fun Analogy)"),
    MIDDLE_SCHOOL("Middle", "Middle Schooler (Visual)"),
    HIGH_SCHOOL("High School", "High Schooler (Structured)"),
    UNDERGRAD("Undergrad", "Undergraduate (Clear & Rigorous)"),
}

enum class QuizDifficulty(val shortLabel: String, val fullLabel: String) {
    BEGINNER("Beginner", "Conceptual Beginner"),
    INTERMEDIATE("Intermediate", "Intermediate Application"),
    ADVANCED("Advanced", "Complex Advanced Challenges"),
}

enum class EnergyLevel(val shortLabel: String, val fullLabel: String) {
    FATIGUED("Low Energy", "Extremely Fatigued"),
    CASUAL("Casual", "Casual Review"),
    FOCUSED("Focused", "Highly Focused"),
    EXAM_CRUNCH("Exam Crunch", "Exam Tomorrow"),
}

data class GeneratedFlashcard(
    val front: String,
    val back: String,
)

data class GeneratedQuizQuestion(
    val question: String,
    val options: List<String>,
    val answer: String,
    val explanation: String,
)

data class ChatTurn(
    val role: String,
    val content: String,
)

interface AiRepository {
    val isPlaceholderMode: Boolean

    suspend fun search(query: String): String
    suspend fun simplifyConcept(topic: String, level: ExplanationLevel): String
    suspend fun generateFlashcards(topic: String, count: Int): List<GeneratedFlashcard>
    suspend fun generateQuiz(topic: String, difficulty: QuizDifficulty): List<GeneratedQuizQuestion>
    suspend fun generateStudyPlan(subject: String, minutes: Int, energy: EnergyLevel): String
    suspend fun chat(history: List<ChatTurn>, userMessage: String): String
}
