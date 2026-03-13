package com.serverfail.game.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.serverfail.game.R
import com.serverfail.game.data.GameState
import com.serverfail.game.data.GamePhase
import com.serverfail.game.ui.components.*
import com.serverfail.game.ui.theme.*

@Composable
fun GameScreen(
    gameState: GameState,
    onAnswerYes: () -> Unit,
    onAnswerNo: () -> Unit,
    onEliminate: (Int) -> Unit,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onStartAnswering: () -> Unit,
    onStartGame: () -> Unit,
    onProceedToWitness: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSound: () -> Unit = {}
) {
    LaunchedEffect(Unit) {
        onOpenSound()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        AnimatedContent(
            targetState = gameState.gamePhase,
            transitionSpec = {
                fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
            },
            label = "phaseTransition"
        ) { phase ->
            when (phase) {
                GamePhase.START_MENU -> {
                    StartGameScreen(onStartGame = onStartGame)
                }
                
                GamePhase.RULES_SCREEN -> {
                    RulesScreen(onProceed = onProceedToWitness)
                }
                
                GamePhase.TESTIGO_REVEAL -> {
                    WitnessRevealScreen(
                        gameState = gameState,
                        onNext = onStartAnswering
                    )
                }
                
                GamePhase.TESTIGO_ANSWER -> {
                    WitnessAnswerScreen(
                        gameState = gameState,
                        onAnswerYes = onAnswerYes,
                        onAnswerNo = onAnswerNo
                    )
                }
                
                GamePhase.DETECTIVE_PHASE -> {
                    DetectiveEliminationScreen(
                        gameState = gameState,
                        onEliminate = onEliminate,
                        onNextRound = onNextRound
                    )
                }
                
                GamePhase.VICTORY -> {
                    VictoryScreen(
                        questionsUsed = gameState.questionsUsed,
                        durationSeconds = gameState.durationSeconds,
                        onPlayAgain = onPlayAgain
                    )
                }
                
                GamePhase.DEFEAT -> {
                    DefeatScreen(onPlayAgain = onPlayAgain)
                }
            }
        }
    }
}

@Composable
fun StartGameScreen(onStartGame: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PrimaryDark, AppBackground)
                )
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(220.dp)
                .scale(scale)
                .background(Accent.copy(alpha = 0.1f), CircleShape)
                .border(2.dp, Accent.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Logo",
                modifier = Modifier.size(170.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "ERROR EN EL\nSISTEMA",
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            lineHeight = 42.sp
        )

        Text(
            text = "INVESTIGACIÓN DE CIBERSEGURIDAD",
            style = MaterialTheme.typography.labelLarge,
            color = Accent,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(60.dp))

        Button(
            onClick = onStartGame,
            modifier = Modifier
                .height(70.dp)
                .width(320.dp)
                .clip(RoundedCornerShape(35.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent,
                contentColor = Color.White
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("COMENZAR LA INVESTIGACIÓN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun RulesScreen(onProceed: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(64.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "REGLAS DE INVESTIGACIÓN",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        RuleItem(number = "1", title = "El Testigo", description = "Uno de ustedes toma el móvil en secreto. Conocerá quién es el culpable y responderá SÍ o NO a las pistas del sistema.")
        
        Spacer(modifier = Modifier.height(16.dp))
        
        RuleItem(number = "2", title = "Los Detectives", description = "El resto del equipo analiza la respuesta. Deben descartar al menos a un sospechoso que no encaje con la pista.")
        
        Spacer(modifier = Modifier.height(16.dp))
        
        RuleItem(number = "3", title = "El Objetivo", description = "Si descartan al culpable real, el sistema colapsa y pierden. Ganarán si el culpable es la última carta en la pizarra.")

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onProceed,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
        ) {
            Text("¡ENTENDIDO!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun RuleItem(number: String, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = number, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = title, color = Accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(text = description, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
fun WitnessRevealScreen(gameState: GameState, onNext: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "witnessAnimations")
    
    val floatingOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )
    
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("¡ATENCIÓN TESTIGO!", color = Color.Red, fontWeight = FontWeight.Black, fontSize = 24.sp)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("EL CULPABLE ESTÁ RESALTADO:", fontWeight = FontWeight.Bold, color = Accent)

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(gameState.characters) { character ->
                val isCulprit = character.id == gameState.culpritId
                
                Box(
                    modifier = Modifier
                        .graphicsLayer { 
                            translationY = if (isCulprit) floatingOffset else 0f
                        }
                        .zIndex(if (isCulprit) 1f else 0f)
                ) {
                    CharacterCard(
                        character = character,
                        isEliminated = false,
                        isSelected = false,
                        onClick = {}
                    )
                    
                    if (isCulprit) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .border(
                                    width = 4.dp,
                                    color = Color.Green.copy(alpha = glowAlpha),
                                    shape = RoundedCornerShape(8.dp)
                                )
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .align(Alignment.BottomCenter)
                                .offset(y = 12.dp)
                                .background(Color.Green.copy(alpha = glowAlpha), RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }
        
        Button(
            onClick = onNext, 
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
        ) {
            Text("ENTENDIDO, SIGUIENTE", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WitnessAnswerScreen(
    gameState: GameState,
    onAnswerYes: () -> Unit,
    onAnswerNo: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("TURNO DEL TESTIGO", fontWeight = FontWeight.Black, fontSize = 24.sp, textAlign = TextAlign.Center, color = Color.White)
        Spacer(modifier = Modifier.height(48.dp))
        
        gameState.currentQuestion?.let { question ->
            Card(
                modifier = Modifier.fillMaxWidth(), 
                colors = CardDefaults.cardColors(containerColor = PrimaryDark),
                border = androidx.compose.foundation.BorderStroke(2.dp, Accent)
            ) {
                Text(
                    text = question.question,
                    modifier = Modifier.padding(32.dp),
                    color = Color.White,
                    fontSize = 26.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onAnswerYes, 
                modifier = Modifier.weight(1f).height(80.dp), 
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50), contentColor = Color.White)
            ) {
                Text("SÍ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onAnswerNo, 
                modifier = Modifier.weight(1f).height(80.dp), 
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336), contentColor = Color.White)
            ) {
                Text("NO", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DetectiveEliminationScreen(
    gameState: GameState,
    onEliminate: (Int) -> Unit,
    onNextRound: () -> Unit
) {
    var selectedId by remember { mutableStateOf<Int?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.pizarra_fondo),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val points = listOf(
                Offset(size.width * 0.1f, size.height * 0.3f),
                Offset(size.width * 0.9f, size.height * 0.45f),
                Offset(size.width * 0.2f, size.height * 0.8f),
                Offset(size.width * 0.85f, size.height * 0.75f),
                Offset(size.width * 0.5f, size.height * 0.2f)
            )
            
            points.forEach { point ->
                drawLine(
                    color = Color.Red.copy(alpha = 0.5f),
                    start = center,
                    end = point,
                    strokeWidth = 4f
                )
                drawCircle(color = Color.Gray, radius = 8f, center = point)
                drawCircle(color = Color.DarkGray, radius = 4f, center = point)
            }
            drawCircle(color = Color.Gray, radius = 10f, center = center)
            drawCircle(color = Color.DarkGray, radius = 5f, center = center)
        }

        StickyNote(
            text = "CASO: ERROR SISTEMA",
            color = Color(0xFFFFF176),
            modifier = Modifier
                .padding(top = 150.dp, start = 20.dp)
                .rotate(-10f)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.7f))
                .padding(top = 40.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                Column {
                    Text("TURNO DE LOS DETECTIVES", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Pregunta: ${gameState.currentQuestion?.question ?: ""}", color = Color.White, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Respuesta: ${if(gameState.currentAnswer == true) "SÍ" else "NO"}", color = Accent, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(gameState.characters) { character ->
                    val isEliminated = character.id in gameState.eliminatedIds
                    val isSelected = character.id == selectedId
                    val cardRotationBase = remember(character.id) { (character.id * 3 % 10) - 5f }
                    
                    val cardScale by animateFloatAsState(
                        targetValue = when {
                            isSelected -> 1.15f
                            isEliminated -> 0.95f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "cardScale"
                    )

                    val cardRotation by animateFloatAsState(
                        targetValue = if (isSelected || isEliminated) 0f else cardRotationBase,
                        animationSpec = tween(300),
                        label = "cardRotation"
                    )

                    val elevation by animateDpAsState(
                        targetValue = if (isSelected) 12.dp else 0.dp,
                        label = "cardElevation"
                    )

                    Box(
                        modifier = Modifier
                            .zIndex(if (isSelected) 1f else 0f) 
                            .scale(cardScale)
                            .rotate(cardRotation)
                            .shadow(elevation, RoundedCornerShape(8.dp))
                    ) {
                        CharacterCard(
                            character = character,
                            isEliminated = isEliminated,
                            isSelected = isSelected,
                            onClick = { if(!isEliminated) selectedId = character.id }
                        )
                        
                        if (!isEliminated) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.TopStart)
                                    .offset(x = 4.dp, y = 4.dp)
                                    .shadow(2.dp, CircleShape)
                                    .background(
                                        Brush.radialGradient(listOf(Color.LightGray, Color.DarkGray)),
                                        CircleShape
                                    )
                                    .border(1.dp, Color.Black.copy(alpha = 0.5f), CircleShape)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(8.dp)) {
                AnimatedVisibility(
                    visible = selectedId != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    label = "eliminateButton"
                ) {
                    Button(
                        onClick = { onEliminate(selectedId!!); selectedId = null }, 
                        modifier = Modifier.fillMaxWidth().height(56.dp), 
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White)
                    ) {
                        Text("DESCARTAR SOSPECHOSO", fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = onNextRound, 
                    enabled = gameState.hasEliminatedInRound, 
                    modifier = Modifier.fillMaxWidth().height(48.dp), 
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (gameState.hasEliminatedInRound) Accent else Color.Gray.copy(alpha = 0.3f), 
                        contentColor = Color.White
                    )
                ) {
                    Text(if(gameState.hasEliminatedInRound) "SIGUIENTE PREGUNTA" else "DESCARTA AL MENOS A 1", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StickyNote(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(100.dp, 100.dp)
            .shadow(4.dp)
            .background(color)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.DarkGray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun VictoryScreen(questionsUsed: Int, durationSeconds: Long, onPlayAgain: () -> Unit) {
    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    val timeFormatted = if (minutes > 0) "${minutes}m ${seconds}s" else "${seconds}s"

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF00FF41)), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("¡VICTORIA!", color = Color.Black, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.9f))) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ESTADÍSTICAS", fontWeight = FontWeight.Bold, color = Accent)
                Text("Preguntas: $questionsUsed", color = Color.White)
                Text("Tiempo: $timeFormatted", color = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onPlayAgain, colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)) {
            Text("JUGAR DE NUEVO")
        }
    }
}

@Composable
fun DefeatScreen(onPlayAgain: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFF1744)), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("¡DERROTA!", color = Color.White, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Eliminaron al culpable real.", color = Color.White, fontSize = 18.sp)

        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onPlayAgain, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) {
            Text("REINTENTAR")
        }
    }
}
