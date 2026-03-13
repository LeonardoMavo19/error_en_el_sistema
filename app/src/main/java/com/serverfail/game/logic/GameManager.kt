package com.serverfail.game.logic

import android.content.Context
import com.google.gson.Gson
import com.serverfail.game.data.*
import java.io.InputStreamReader

class GameManager(private val context: Context) {
    
    private val gson = Gson()
    private var gameState = GameState()
    
    fun loadGameData(): GameState {
        val characters = loadCharacters()
        val questions = loadQuestions()
        
        gameState = GameState(
            characters = characters,
            questions = questions
        )
        
        return gameState
    }
    
    private fun loadCharacters(): List<Character> {
        return try {
            context.assets.open("characters_data.json").use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    val data = gson.fromJson(reader, CharactersData::class.java)
                    data.characters
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    private fun loadQuestions(): List<Question> {
        return try {
            context.assets.open("questions_data.json").use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    val data = gson.fromJson(reader, QuestionsData::class.java)
                    data.questions
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    fun startGame(): GameState {
        if (gameState.characters.isEmpty() || gameState.questions.isEmpty()) {
            loadGameData()
        }
        
        val shuffledQuestions = gameState.questions.shuffled()
        val randomCulprit = gameState.characters.random().id
        
        gameState = gameState.copy(
            questions = shuffledQuestions,
            culpritId = randomCulprit,
            gamePhase = GamePhase.RULES_SCREEN, // Nueva fase: Reglas
            eliminatedIds = emptySet(),
            currentQuestionIndex = 0,
            questionsUsed = 1,
            currentRound = 1,
            currentAnswer = null,
            hasEliminatedInRound = false,
            startTimeMillis = System.currentTimeMillis(),
            endTimeMillis = 0
        )
        
        return gameState
    }

    fun proceedToWitnessReveal(): GameState {
        gameState = gameState.copy(gamePhase = GamePhase.TESTIGO_REVEAL)
        return gameState
    }
    
    fun answerQuestion(isYes: Boolean): GameState {
        gameState = gameState.copy(
            currentAnswer = isYes,
            gamePhase = GamePhase.DETECTIVE_PHASE,
            hasEliminatedInRound = false
        )
        return gameState
    }
    
    fun eliminateSuspect(characterId: Int): GameState {
        if (characterId == gameState.culpritId) {
            gameState = gameState.copy(
                eliminatedIds = gameState.eliminatedIds + characterId,
                gamePhase = GamePhase.DEFEAT,
                endTimeMillis = System.currentTimeMillis()
            )
            return gameState
        }
        
        val newEliminatedIds = gameState.eliminatedIds + characterId
        
        gameState = gameState.copy(
            eliminatedIds = newEliminatedIds,
            hasEliminatedInRound = true
        )
        
        if (gameState.characters.size - gameState.eliminatedIds.size <= 1) {
            gameState = gameState.copy(
                gamePhase = GamePhase.VICTORY,
                endTimeMillis = System.currentTimeMillis()
            )
        }
        
        return gameState
    }
    
    fun nextRound(): GameState {
        if (!gameState.hasEliminatedInRound) return gameState
        
        val nextIndex = (gameState.currentQuestionIndex + 1) % gameState.questions.size
        
        gameState = gameState.copy(
            currentQuestionIndex = nextIndex,
            gamePhase = GamePhase.TESTIGO_ANSWER,
            currentAnswer = null,
            currentRound = gameState.currentRound + 1,
            questionsUsed = gameState.questionsUsed + 1,
            hasEliminatedInRound = false
        )
        
        return gameState
    }
    
    fun resetGame(): GameState {
        return startGame()
    }
}
