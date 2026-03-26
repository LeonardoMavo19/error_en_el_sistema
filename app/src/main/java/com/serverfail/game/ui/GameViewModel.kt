package com.serverfail.game.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.serverfail.game.data.GameState
import com.serverfail.game.data.GamePhase
import com.serverfail.game.data.GameMode
import com.serverfail.game.data.HackType
import com.serverfail.game.logic.GameManager
import com.serverfail.game.logic.SoundManager

class GameViewModel(application: Application) : AndroidViewModel(application) {
    
    private val gameManager = GameManager(application)
    private val soundManager = SoundManager(application)
    
    var gameState by mutableStateOf(GameState())
        private set
    
    init {
        gameState = gameManager.loadGameData()
        soundManager.playOpen()
    }
    
    fun startGame(mode: GameMode) {
        soundManager.playClick()
        gameState = gameManager.startGame(mode)
    }

    fun proceedToWitness() {
        soundManager.playClick()
        gameState = gameManager.proceedToWitnessReveal()
    }
    
    fun answerQuestion(answer: String) {
        soundManager.playClick()
        gameState = gameManager.answerQuestion(answer)
    }
    
    fun setFakeQuestion(fakeQuestion: String) {
        soundManager.playClick()
        gameState = gameManager.setFakeQuestion(fakeQuestion)
    }
    
    fun useHack(hackType: HackType) {
        soundManager.playClick()
        gameState = gameManager.useHack(hackType)
    }
    
    fun eliminateSuspect(characterId: Int) {
        gameState = gameManager.eliminateSuspect(characterId)
        
        when (gameState.gamePhase) {
            GamePhase.VICTORY -> {
                soundManager.stopClock()
                soundManager.playVictory()
            }
            GamePhase.DEFEAT -> {
                soundManager.stopClock()
                soundManager.playDefeat()
            }
            else -> soundManager.playEliminate()
        }
    }

    fun forceRandomElimination() {
        gameState = gameManager.forceRandomElimination()
        if (gameState.gamePhase == GamePhase.DEFEAT) {
            soundManager.stopClock()
            soundManager.playDefeat()
        }
        else if (gameState.gamePhase == GamePhase.VICTORY) {
            soundManager.stopClock()
                soundManager.playVictory()
        }
        else soundManager.playEliminate()
    }
    
    fun nextRound() {
        soundManager.playClick()
        soundManager.stopClock()
        gameState = gameManager.nextRound()
    }
    
    fun playAgain() {
        soundManager.playClick()
        soundManager.stopClock()
        gameState = gameManager.startGame(gameState.gameMode)
    }

    fun startWitnessAnswering() {
        soundManager.playClick()
        gameState = gameManager.startWitnessAnswering()
    }

    fun togglePause() {
        soundManager.playClick()
        gameState = gameManager.togglePause()
    }

    fun goToMenu() {
        soundManager.playClick()
        soundManager.stopClock()
        gameState = gameManager.goToMenu()
    }

    fun playOpenSound() = soundManager.playOpen()
    fun playClockSound() = soundManager.playClock()
    fun playEventSound() = soundManager.playEvent()
    fun stopClockSound() = soundManager.stopClock()
}
