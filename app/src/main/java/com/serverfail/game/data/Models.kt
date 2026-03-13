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
    START_MENU,          // Menú inicial con "Comenzar"
    RULES_SCREEN,        // Mostrar reglas del juego
    TESTIGO_REVEAL,      // Mostrar quién es el culpable al Testigo
    TESTIGO_ANSWER,      // El testigo responde la pregunta
    DETECTIVE_PHASE,     // Los detectives ven respuesta y eliminan
    VICTORY,
    DEFEAT
}

data class GameState(
    val characters: List<Character> = emptyList(),
    val questions: List<Question> = emptyList(),
    val culpritId: Int = -1,
    val currentQuestionIndex: Int = 0,
    val currentAnswer: Boolean? = null,
    val eliminatedIds: Set<Int> = emptySet(),
    val gamePhase: GamePhase = GamePhase.START_MENU,
    val questionsUsed: Int = 0,
    val currentRound: Int = 1,
    val hasEliminatedInRound: Boolean = false,
    val startTimeMillis: Long = 0,
    val endTimeMillis: Long = 0
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)
    
    val remainingCount: Int
        get() = characters.size - eliminatedIds.size

    val durationSeconds: Long
        get() = if (endTimeMillis > startTimeMillis) (endTimeMillis - startTimeMillis) / 1000 else 0
}
