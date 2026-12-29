package com.example.data.ai

import kotlinx.coroutines.delay

/**
 * Placeholder implementation used while Firebase AI Logic is disabled.
 * Returns clearly labeled sample responses so every study workflow remains
 * interactive without embedding API keys or making direct Gemini REST calls.
 */
class PlaceholderAiRepository : AiRepository {
    override val isPlaceholderMode: Boolean = true

    override suspend fun search(query: String): String {
        delay(350)
        val clean = query.trim()
        return """
### Sample Quick Answer: $clean

*Sample response — connect Firebase to enable live Gemini answers.*

**Overview**
This is a sample study summary for **$clean**. Once connected to Firebase AI Logic, this card provides a concise, accurate explanation tailored to your question.

**Key points to remember**
* The core definition and intuition behind **$clean**
* The primary mechanism, governing equation, or causal chain
* One common misconception students confuse during exams

**Next step**
Tap **Create Flashcards** or **Quiz Me** below to practice active recall on this topic.
        """.trimIndent()
    }

    override suspend fun simplifyConcept(topic: String, level: ExplanationLevel): String {
        delay(450)
        val clean = topic.trim()
        val analogy = when (level) {
            ExplanationLevel.FIVE_YEAR_OLD ->
                "Imagine **$clean** like a friendly **toy-sorting machine**. Whenever a messy pile of blocks comes in, it groups matching colors into neat baskets so you can grab the right block right away."
            ExplanationLevel.MIDDLE_SCHOOL ->
                "Think of **$clean** like an **organized post office**. Instead of leaving every letter in one giant heap, postal clerks sort each piece by zip-code bin so delivery routes stay fast and predictable."
            ExplanationLevel.HIGH_SCHOOL ->
                "Picture **$clean** as a **modular pipeline**: raw inputs enter a clear rule-based stage, get transformed by a core mechanism, and produce structured outputs you can verify step by step."
            ExplanationLevel.UNDERGRAD ->
                "Treat **$clean** as an **abstraction layer** separating invariant theoretical principles from boundary conditions, allowing systematic analysis without losing interpretability."
        }
        return """
### Simplified Breakdown: $clean
*Tailored for: ${level.fullLabel} · Sample Mode*

#### 1. Core Analogy
$analogy

#### 2. Step-by-Step Walkthrough
* **The Input:** Raw, unfamiliar information enters the system.
* **The Mechanism:** Key relationships and constraints organize what changes and what stays constant.
* **The Output:** A compact mental model you can recall and apply under exam pressure.

#### 3. Why It Matters
Mastering **$clean** reduces cognitive overload and connects surface facts to deeper cause-and-effect reasoning.
        """.trimIndent()
    }

    override suspend fun generateFlashcards(topic: String, count: Int): List<GeneratedFlashcard> {
        delay(450)
        val clean = topic.trim().replaceFirstChar { it.uppercase() }
        val pool = listOf(
            GeneratedFlashcard(
                front = "Core Definition of $clean",
                back = "Sample card: The primary conceptual model, framework, or foundational rule that defines $clean.",
            ),
            GeneratedFlashcard(
                front = "Key Mechanism in $clean",
                back = "Sample card: The active process, causal step, or mathematical relationship driving how $clean works.",
            ),
            GeneratedFlashcard(
                front = "Common Misconception about $clean",
                back = "Sample card: Beginners often confuse surface symptoms with the underlying cause—check assumptions and boundary conditions first.",
            ),
            GeneratedFlashcard(
                front = "Real-World Application of $clean",
                back = "Sample card: Engineers, scientists, and analysts apply $clean to solve structured problems and predict outcomes.",
            ),
            GeneratedFlashcard(
                front = "Key Formula or Rule for $clean",
                back = "Sample card: Summarize the governing relationship, units, or sequence of stages required to analyze $clean accurately.",
            ),
            GeneratedFlashcard(
                front = "Prerequisites for Mastering $clean",
                back = "Sample card: Identify the two earlier concepts you must recall fluently before tackling advanced $clean problems.",
            ),
            GeneratedFlashcard(
                front = "Boundary Case in $clean",
                back = "Sample card: What happens at extreme inputs, zero load, or ideal assumptions when applying $clean?",
            ),
            GeneratedFlashcard(
                front = "How $clean Compares to Alternatives",
                back = "Sample card: Explain one advantage and one trade-off when choosing $clean over a neighboring method.",
            ),
            GeneratedFlashcard(
                front = "Self-Test Prompt for $clean",
                back = "Sample card: Close your notes and explain $clean out loud in 60 seconds using one concrete analogy.",
            ),
            GeneratedFlashcard(
                front = "Exam Trap to Watch in $clean",
                back = "Sample card: Double-check sign conventions, definitions, and units—these account for most avoidable errors.",
            ),
        )
        return pool.take(count.coerceIn(3, 10))
    }

    override suspend fun generateQuiz(
        topic: String,
        difficulty: QuizDifficulty,
    ): List<GeneratedQuizQuestion> {
        delay(450)
        val clean = topic.trim()
        return listOf(
            GeneratedQuizQuestion(
                question = "[Sample · ${difficulty.shortLabel}] Which best describes the core structural advantage of $clean?",
                options = listOf(
                    "Maximum conceptual efficiency with manageable overhead",
                    "Complete absence of trade-offs or constraints",
                    "Relying only on memorization without mental models",
                    "Ignoring boundary cases during evaluation",
                ),
                answer = "Maximum conceptual efficiency with manageable overhead",
                explanation = "Strong frameworks around $clean balance accuracy, clarity, and real-world constraints rather than ignoring trade-offs.",
            ),
            GeneratedQuizQuestion(
                question = "[Sample · ${difficulty.shortLabel}] What is the most common challenge students face when applying $clean?",
                options = listOf(
                    "Handling complex edge cases under time pressure",
                    "Reading the title of the chapter",
                    "Writing down simple definitions verbatim",
                    "Highlighting paragraphs in multiple colors",
                ),
                answer = "Handling complex edge cases under time pressure",
                explanation = "Passive reading feels easy, whereas applying $clean to unfamiliar edge cases tests genuine transfer and recall.",
            ),
            GeneratedQuizQuestion(
                question = "[Sample · ${difficulty.shortLabel}] When studying $clean, which method produces the strongest long-term retention?",
                options = listOf(
                    "Active recall combined with spaced repetition",
                    "Re-reading notes once right before sleep",
                    "Copying textbook pages word for word",
                    "Watching summaries passively without self-testing",
                ),
                answer = "Active recall combined with spaced repetition",
                explanation = "Forcing your brain to retrieve concepts in $clean across spaced intervals builds durable memory pathways.",
            ),
        )
    }

    override suspend fun generateStudyPlan(
        subject: String,
        minutes: Int,
        energy: EnergyLevel,
    ): String {
        delay(450)
        val clean = subject.trim()
        val p1 = (minutes * 0.25).toInt().coerceAtLeast(10)
        val p2 = (minutes * 0.35).toInt().coerceAtLeast(10)
        val p3 = (minutes * 0.25).toInt().coerceAtLeast(5)
        val p4 = (minutes - p1 - p2 - p3).coerceAtLeast(5)
        val cadence = when (energy) {
            EnergyLevel.FATIGUED -> "20 min focus / 7 min gentle break"
            EnergyLevel.CASUAL -> "25 min focus / 5 min break"
            EnergyLevel.FOCUSED -> "40 min deep work / 8 min reset"
            EnergyLevel.EXAM_CRUNCH -> "30 min timed sprint / 5 min rapid review"
        }
        return """
### Sample Study Plan: $clean
*Duration: $minutes min · Energy: ${energy.fullLabel} · Cadence: $cadence*

| Phase | Focus Block | Time | Strategy |
| :--- | :--- | :--- | :--- |
| **01 Foundation** | Core terms & big picture | $p1 min | ELI5 simplification & quick outline |
| **02 Deep Dive** | Mechanisms, formulas & rules | $p2 min | Active recall flashcards & sketch diagrams |
| **03 Practice** | Tough sample problems | $p3 min | Closed-book quiz under timer |
| **04 Consolidate** | Fix weak spots | $p4 min | Explain errors aloud (Feynman method) |

**Key Study Heuristics for $clean**
* **Space your review:** Revisit this material again in 24 hours, then in 3 days.
* **Retrieve, don't re-read:** Cover the answer before flipping cards or checking solutions.
* **Protect breaks:** Step away from screens during rest blocks so memory consolidates.
        """.trimIndent()
    }

    override suspend fun chat(history: List<ChatTurn>, userMessage: String): String {
        delay(400)
        val clean = userMessage.trim()
        return """
Great question! *(Sample response — enable Firebase to connect live Gemini AI.)*

Regarding **"$clean"**, academic tutors typically tackle this in three steps:
* **Anchor the intuition:** State what problem the concept solves in one plain sentence.
* **Separate core rules from edge cases:** Note which assumptions must hold true.
* **Test yourself immediately:** Try applying it to one small concrete example.

Would you like to turn this topic into a **flashcard deck** or a **3-question quiz**?
        """.trimIndent()
    }
}
