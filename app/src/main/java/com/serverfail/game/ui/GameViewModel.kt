package com.serverfail.game.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.serverfail.game.data.GameState
import com.serverfail.game.data.GamePhase
import com.serverfail.game.logic.GameManager
import com.serverfail.game.logic.SoundManager

class GameViewModel(application: Application) : AndroidViewModel(application) {
    
    private val gameManager = GameManager(application)
    private val soundManager = SoundManager(application)
    
    var gameState by mutableStateOf(GameState())
        private set
    
    init {
        gameState = gameManager.loadGameData()
        // Reproducir sonido de apertura al iniciar la app
        soundManager.playOpen()
    }
    
    fun startGame() {
        soundManager.playClick()
        gameState = gameManager.startGame()
    }

    fun proceedToWitness() {
        soundManager.playClick()
        gameState = gameManager.proceedToWitnessReveal()
    }
    
    fun answerQuestion(isYes: Boolean) {
        soundManager.playClick()
        gameState = gameManager.answerQuestion(isYes)
    }
    
    fun eliminateSuspect(characterId: Int) {
        gameState = gameManager.eliminateSuspect(characterId)
        
        when (gameState.gamePhase) {
            GamePhase.VICTORY -> soundManager.playVictory()
            GamePhase.DEFEAT -> soundManager.playDefeat()
            else -> soundManager.playEliminate()
        }
    }
    
    fun nextRound() {
        soundManager.playClick()
        gameState = gameManager.nextRound()
    }
    
    fun playAgain() {
        soundManager.playClick()
        gameState = gameManager.startGame()
    }

    fun startWitnessAnswering() {
        soundManager.playClick()
        gameState = gameState.copy(gamePhase = GamePhase.TESTIGO_ANSWER)
    }

    fun playOpenSound() {
        soundManager.playOpen()
    }
}
