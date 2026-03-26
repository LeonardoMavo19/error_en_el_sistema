package com.serverfail.game.data

import com.google.gson.annotations.SerializedName

data class Character(
    val id: Int,
    val name: String,
    @SerializedName("archetype")
    val archetype: String,
    val age: Int,
    val department: String,
    @SerializedName("image")
    val imageName: String,
    @SerializedName("personalityTraits")
    val personalityTraits: List<String>,
    val habits: List<String>
)

data class CharactersData(val characters: List<Character>)

data class Question(
    val id: Int,
    val question: String,
    val category: String
)

data class QuestionsData(val questions: List<Question>)

enum class GamePhase {
    START_MENU,
    RULES_SCREEN,
    TESTIGO_REVEAL,
    TESTIGO_ANSWER,
    DETECTIVE_PHASE,
    VICTORY,
    DEFEAT
}

enum class GameMode {
    NORMAL,
    INVESTIGATOR
}

enum class RandomEvent {
    NONE,
    SERVER_DOWN,
    LEAK,
    SECURITY_BREACH
}

enum class HackType {
    SECURITY_CAMERA,
    PHISHING,
    INNOCENTS
}

data class GameState(
    val characters: List<Character> = emptyList(),
    val questions: List<Question> = emptyList(),
    val culpritId: Int = -1,
    val currentQuestionIndex: Int = 0,
    val currentAnswer: String? = null,
    val fakeQuestion: String? = null,
    val eliminatedIds: Set<Int> = emptySet(),
    val gamePhase: GamePhase = GamePhase.START_MENU,
    val gameMode: GameMode = GameMode.NORMAL,
    val questionsUsed: Int = 0,
    val currentRound: Int = 1,
    val hasEliminatedInRound: Boolean = false,
    val eliminationsInCurrentRound: Int = 0,
    val startTimeMillis: Long = 0,
    val endTimeMillis: Long = 0,
    val totalPausedTimeMillis: Long = 0, // Nuevo: Tiempo total en pausa
    val pauseStartTimeMillis: Long = 0, // Nuevo: Cuándo se inició la pausa actual
    val isPaused: Boolean = false,       // Nuevo: Estado de pausa
    val activeEvent: RandomEvent = RandomEvent.NONE,
    val usedHack: HackType? = null,
    val isHackSpent: Boolean = false
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)
    
    val remainingCount: Int
        get() = characters.size - eliminatedIds.size

    val durationSeconds: Long
        get() {
            val totalTime = if (endTimeMillis > startTimeMillis) {
                endTimeMillis - startTimeMillis - totalPausedTimeMillis
            } else {
                System.currentTimeMillis() - startTimeMillis - totalPausedTimeMillis
            }
            return if (totalTime > 0) totalTime / 1000 else 0
        }

    val requiredEliminations: Int
        get() = if (gameMode == GameMode.INVESTIGATOR && activeEvent == RandomEvent.SECURITY_BREACH) 3 else 1
}
