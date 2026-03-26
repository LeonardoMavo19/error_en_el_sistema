package com.serverfail.game.logic

import android.content.Context
import com.google.gson.Gson
import com.serverfail.game.data.*
import java.io.InputStreamReader
import kotlin.random.Random

class GameManager(private val context: Context) {
    
    private val gson = Gson()
    private var allCharacters: List<Character> = emptyList()
    private var allQuestions: List<Question> = emptyList()
    private var gameState = GameState()
    
    fun loadGameData(): GameState {
        allCharacters = loadCharacters()
        allQuestions = loadQuestions()
        
        gameState = GameState(
            characters = emptyList(),
            questions = allQuestions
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
    
    fun startGame(mode: GameMode): GameState {
        if (allCharacters.isEmpty() || allQuestions.isEmpty()) {
            loadGameData()
        }
        
        // Seleccionar 10 personajes aleatorios de los 22 disponibles
        val selectedCharacters = allCharacters.shuffled().take(10)
        val shuffledQuestions = allQuestions.shuffled()
        val randomCulprit = selectedCharacters.random().id
        
        gameState = GameState(
            characters = selectedCharacters,
            questions = shuffledQuestions,
            culpritId = randomCulprit,
            gamePhase = GamePhase.RULES_SCREEN,
            gameMode = mode,
            eliminatedIds = emptySet(),
            currentQuestionIndex = 0,
            questionsUsed = 1,
            currentRound = 1,
            hasEliminatedInRound = false,
            eliminationsInCurrentRound = 0,
            startTimeMillis = System.currentTimeMillis(),
            endTimeMillis = 0,
            totalPausedTimeMillis = 0,
            isPaused = false,
            activeEvent = RandomEvent.NONE,
            usedHack = null,
            isHackSpent = false
        )
        
        return gameState
    }

    fun togglePause(): GameState {
        val now = System.currentTimeMillis()
        if (gameState.isPaused) {
            // Reanudar: Calcular cuánto tiempo estuvo pausado
            val pausedDuration = now - gameState.pauseStartTimeMillis
            gameState = gameState.copy(
                isPaused = false,
                totalPausedTimeMillis = gameState.totalPausedTimeMillis + pausedDuration
            )
        } else {
            // Pausar: Guardar el momento de inicio de pausa
            gameState = gameState.copy(
                isPaused = true,
                pauseStartTimeMillis = now
            )
        }
        return gameState
    }

    fun goToMenu(): GameState {
        gameState = gameState.copy(gamePhase = GamePhase.START_MENU, isPaused = false)
        return gameState
    }

    fun proceedToWitnessReveal(): GameState {
        gameState = gameState.copy(gamePhase = GamePhase.TESTIGO_REVEAL)
        return gameState
    }

    fun startWitnessAnswering(): GameState {
        gameState = gameState.copy(gamePhase = GamePhase.TESTIGO_ANSWER)
        return gameState
    }
    
    fun answerQuestion(answer: String): GameState {
        gameState = gameState.copy(
            currentAnswer = answer,
            gamePhase = GamePhase.DETECTIVE_PHASE,
            hasEliminatedInRound = false,
            eliminationsInCurrentRound = 0
        )
        return gameState
    }
    
    fun setFakeQuestion(fakeQuestion: String): GameState {
        gameState = gameState.copy(
            fakeQuestion = fakeQuestion,
            isHackSpent = true
        )
        return gameState
    }
    
    fun useHack(hackType: HackType): GameState {
        if (gameState.gameMode == GameMode.NORMAL) return gameState
        if (gameState.usedHack != null) return gameState
        
        var newState = gameState.copy(usedHack = hackType)
        
        if (hackType == HackType.INNOCENTS) {
            val innocentIds = gameState.characters
                .map { it.id }
                .filter { it != gameState.culpritId && it !in gameState.eliminatedIds }
                .shuffled()
                .take(2)
            
            newState = newState.copy(
                eliminatedIds = gameState.eliminatedIds + innocentIds,
                hasEliminatedInRound = true,
                isHackSpent = true
            )
            
            if (newState.characters.size - newState.eliminatedIds.size <= 1) {
                newState = newState.copy(
                    gamePhase = GamePhase.VICTORY,
                    endTimeMillis = System.currentTimeMillis()
                )
            }
        }
        
        if (hackType == HackType.SECURITY_CAMERA) {
            newState = newState.copy(isHackSpent = true)
        }
        
        gameState = newState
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
        val newCount = gameState.eliminationsInCurrentRound + 1
        
        gameState = gameState.copy(
            eliminatedIds = newEliminatedIds,
            eliminationsInCurrentRound = newCount,
            hasEliminatedInRound = newCount >= gameState.requiredEliminations
        )
        
        if (gameState.characters.size - gameState.eliminatedIds.size <= 1) {
            gameState = gameState.copy(
                gamePhase = GamePhase.VICTORY,
                endTimeMillis = System.currentTimeMillis()
            )
        }
        
        return gameState
    }

    fun forceRandomElimination(): GameState {
        if (gameState.gameMode == GameMode.NORMAL) return gameState
        if (gameState.isPaused) return gameState
        
        // Si el tiempo se agota en Fuga, se descarta directamente al culpable (Derrota)
        return eliminateSuspect(gameState.culpritId)
    }
    
    fun nextRound(): GameState {
        if (!gameState.hasEliminatedInRound) return gameState
        
        val nextIndex = (gameState.currentQuestionIndex + 1) % gameState.questions.size
        
        val newEvent = if (gameState.gameMode == GameMode.INVESTIGATOR && Random.nextFloat() < 0.35f) {
            RandomEvent.entries.filter { it != RandomEvent.NONE }.random()
        } else {
            RandomEvent.NONE
        }
        
        gameState = gameState.copy(
            currentQuestionIndex = nextIndex,
            gamePhase = GamePhase.TESTIGO_ANSWER,
            currentAnswer = null,
            fakeQuestion = null,
            currentRound = gameState.currentRound + 1,
            questionsUsed = gameState.questionsUsed + 1,
            hasEliminatedInRound = false,
            eliminationsInCurrentRound = 0,
            activeEvent = newEvent
        )
        
        return gameState
    }
}
