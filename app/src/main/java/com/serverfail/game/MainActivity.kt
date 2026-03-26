package com.serverfail.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.serverfail.game.ui.GameViewModel
import com.serverfail.game.ui.screens.GameScreen
import com.serverfail.game.ui.theme.ServerFailTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ServerFailTheme {
                val viewModel: GameViewModel = viewModel()
                val gameState = viewModel.gameState
                
                GameScreen(
                    gameState = gameState,
                    onAnswerYes = { viewModel.answerQuestion("SÍ") },
                    onAnswerNo = { viewModel.answerQuestion("NO") },
                    onSetFakeQuestion = { viewModel.setFakeQuestion(it) },
                    onEliminate = { viewModel.eliminateSuspect(it) },
                    onNextRound = { viewModel.nextRound() },
                    onPlayAgain = { viewModel.playAgain() },
                    onStartAnswering = { viewModel.startWitnessAnswering() },
                    onStartGame = { viewModel.startGame(it) },
                    onProceedToWitness = { viewModel.proceedToWitness() },
                    onOpenSound = { viewModel.playOpenSound() },
                    onUseHack = { viewModel.useHack(it) },
                    onRandomEliminate = { viewModel.forceRandomElimination() },
                    onClockSound = { viewModel.playClockSound() },
                    onStopClockSound = { viewModel.stopClockSound() },
                    onEventSound = { viewModel.playEventSound() },
                    onTogglePause = { viewModel.togglePause() },
                    onGoToMenu = { viewModel.goToMenu() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
