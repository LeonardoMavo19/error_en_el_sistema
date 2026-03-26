package com.serverfail.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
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
import com.serverfail.game.data.*
import com.serverfail.game.ui.components.*
import com.serverfail.game.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    gameState: GameState,
    onAnswerYes: () -> Unit,
    onAnswerNo: () -> Unit,
    onEliminate: (Int) -> Unit,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onStartAnswering: () -> Unit,
    onStartGame: (GameMode) -> Unit,
    onProceedToWitness: () -> Unit,
    onUseHack: (HackType) -> Unit,
    onSetFakeQuestion: (String) -> Unit,
    onRandomEliminate: () -> Unit,
    onClockSound: () -> Unit,
    onStopClockSound: () -> Unit,
    onEventSound: () -> Unit,
    onTogglePause: () -> Unit,
    onGoToMenu: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSound: () -> Unit = {}
) {
    LaunchedEffect(Unit) {
        onOpenSound()
    }

    BackHandler(enabled = gameState.gamePhase != GamePhase.START_MENU && !gameState.isPaused) {
        onTogglePause()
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
                GamePhase.START_MENU -> StartGameScreen(onStartGame = onStartGame)
                GamePhase.RULES_SCREEN -> RulesScreen(onProceed = onProceedToWitness)
                GamePhase.TESTIGO_REVEAL -> WitnessRevealScreen(gameState = gameState, onNext = onStartAnswering)
                GamePhase.TESTIGO_ANSWER -> WitnessAnswerScreen(
                    gameState = gameState,
                    onAnswerYes = onAnswerYes,
                    onAnswerNo = onAnswerNo,
                    onSetFakeQuestion = onSetFakeQuestion,
                    onUsePhishing = { onUseHack(HackType.PHISHING) },
                    onEventSound = onEventSound
                )
                GamePhase.DETECTIVE_PHASE -> DetectiveEliminationScreen(
                    gameState = gameState,
                    onEliminate = onEliminate,
                    onNextRound = onNextRound,
                    onUseHack = onUseHack,
                    onRandomEliminate = onRandomEliminate,
                    onClockSound = onClockSound,
                    onStopClockSound = onStopClockSound
                )
                GamePhase.VICTORY -> VictoryScreen(
                    questionsUsed = gameState.questionsUsed,
                    durationSeconds = gameState.durationSeconds,
                    onPlayAgain = onPlayAgain,
                    onStopClockSound = onStopClockSound
                )
                GamePhase.DEFEAT -> DefeatScreen(
                    onPlayAgain = onPlayAgain,
                    onStopClockSound = onStopClockSound
                )
            }
        }

        if (gameState.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .zIndex(100f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SISTEMA EN PAUSA", color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(48.dp))
                    Button(
                        onClick = onTogglePause,
                        modifier = Modifier.width(240.dp).height(60.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                    ) {
                        Text("CONTINUAR", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onGoToMenu,
                        modifier = Modifier.width(240.dp).height(60.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text("IR AL MENÚ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StartGameScreen(onStartGame: (GameMode) -> Unit) {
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

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(PrimaryDark, AppBackground)))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .scale(scale)
                    .background(Accent.copy(alpha = 0.1f), CircleShape)
                    .border(2.dp, Accent.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(150.dp)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "ERROR EN EL\nSISTEMA",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                lineHeight = 42.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = { onStartGame(GameMode.NORMAL) },
                modifier = Modifier.height(60.dp).width(280.dp).clip(RoundedCornerShape(30.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.5f), contentColor = Color.White)
            ) {
                Text("MODO NORMAL", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onStartGame(GameMode.INVESTIGATOR) },
                modifier = Modifier.height(70.dp).width(320.dp).clip(RoundedCornerShape(35.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("MODO INVESTIGADOR", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            
            Text(
                text = "CON HACKS Y EVENTOS",
                style = MaterialTheme.typography.labelSmall,
                color = Accent.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun RulesScreen(onProceed: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Accent, modifier = Modifier.size(64.dp) )
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "REGLAS DE INVESTIGACIÓN", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(32.dp))
        RuleItem(number = "1", title = "El Testigo", description = "Uno de ustedes toma el móvil en secreto. Conocerá quién es el culpable y responderá SÍ o NO a las pistas del sistema.")
        Spacer(modifier = Modifier.height(16.dp))
        RuleItem(number = "2", title = "Hacks y Crisis", description = "En Modo Investigador, usa hacks (Cámara, Inocentes, Phishing) para manipular la pizarra, ¡pero cuidado con los eventos del sistema!")
        Spacer(modifier = Modifier.height(16.dp))
        RuleItem(number = "3", title = "El Objetivo", description = "Si descartan al culpable real, el sistema colapsa. Ganarán si el culpable es el último.")
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = onProceed, modifier = Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)) {
            Text("¡ENTENDIDO!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun RuleItem(number: String, title: String, description: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(modifier = Modifier.size(32.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) {
            Text(text = number, color = Color.Black, fontWeight = FontWeight.Bold)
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
    val floatingOffset by infiniteTransition.animateFloat(initialValue = 0f, targetValue = -25f, animationSpec = infiniteRepeatable(animation = tween(1500, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse), label = "floating")
    val glowAlpha by infiniteTransition.animateFloat(initialValue = 0.3f, targetValue = 1f, animationSpec = infiniteRepeatable(animation = tween(1000, easing = LinearEasing), repeatMode = RepeatMode.Reverse), label = "glow")

    Box(modifier = Modifier.fillMaxSize()) {
        Image(painter = painterResource(id = R.drawable.mesa_testigo), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.7f)).padding(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("¡ATENCIÓN TESTIGO!", color = Color.Red, fontWeight = FontWeight.Black, fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("EL CULPABLE ESTÁ RESALTADO:", fontWeight = FontWeight.Bold, color = Accent)
                }
            }
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp) ) {
                items(gameState.characters) { character ->
                    val isCulprit = character.id == gameState.culpritId
                    val cardRotation = remember(character.id) { (character.id * 3 % 10) - 5f }
                    Box(modifier = Modifier.graphicsLayer { translationY = if (isCulprit) floatingOffset else 0f }.rotate(cardRotation).zIndex(if (isCulprit) 1f else 0f)) {
                        CharacterCard(character = character, isEliminated = false, isSelected = false, onClick = {})
                        if (isCulprit) {
                            Box(modifier = Modifier.matchParentSize().border(width = 4.dp, color = Color.Green.copy(alpha = glowAlpha), shape = RoundedCornerShape(8.dp)))
                            Box(modifier = Modifier.fillMaxWidth().height(6.dp).align(Alignment.BottomCenter).offset(y = 12.dp).background(Color.Green.copy(alpha = glowAlpha), RoundedCornerShape(3.dp)))
                        }
                    }
                }
            }
            Box(modifier = Modifier.padding(16.dp)) {
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)) {
                    Text("ENTENDIDO, SIGUIENTE", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WitnessAnswerScreen(
    gameState: GameState,
    onAnswerYes: () -> Unit,
    onAnswerNo: () -> Unit,
    onSetFakeQuestion: (String) -> Unit,
    onUsePhishing: () -> Unit,
    onEventSound: () -> Unit
) {
    var fakeText by remember { mutableStateOf("") }
    var selectedHackInfo by remember { mutableStateOf<HackType?>(null) }
    val isPhishingActive = gameState.usedHack == HackType.PHISHING && !gameState.isHackSpent

    LaunchedEffect(gameState.activeEvent) {
        if (gameState.activeEvent == RandomEvent.SERVER_DOWN || 
            gameState.activeEvent == RandomEvent.SECURITY_BREACH) {
            onEventSound()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(painter = painterResource(id = R.drawable.mesa_testigo), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TURNO DEL TESTIGO", fontWeight = FontWeight.Black, fontSize = 24.sp, textAlign = TextAlign.Center, color = Color.White)
            if (gameState.activeEvent != RandomEvent.NONE) {
                Box(modifier = Modifier.padding(top = 8.dp).background(Color.Red, RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(text = when(gameState.activeEvent) {
                        RandomEvent.SERVER_DOWN -> "¡ERROR: SERVIDOR CAÍDO!"
                        RandomEvent.LEAK -> "¡ADVERTENCIA: SE FUGA!"
                        RandomEvent.SECURITY_BREACH -> "¡ALERTA DE SEGURIDAD!"
                        else -> ""
                    }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = PrimaryDark), border = androidx.compose.foundation.BorderStroke(2.dp, Accent) ) {
                Text(text = gameState.fakeQuestion ?: gameState.currentQuestion?.question ?: "", modifier = Modifier.padding(32.dp), color = Color.White, fontSize = 26.sp, textAlign = TextAlign.Center)
            }
            Spacer(modifier = Modifier.height(32.dp))
            if (isPhishingActive && gameState.fakeQuestion == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("PHISHING ACTIVO: ESCRIBE LA PREGUNTA", color = Color.Yellow, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    TextField(value = fakeText, onValueChange = { if(it.length <= 40) fakeText = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("¿Qué verán los detectives?") }, singleLine = false, maxLines = 2, colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.White.copy(alpha = 0.1f), focusedContainerColor = Color.White.copy(alpha = 0.2f), unfocusedTextColor = Color.White, focusedTextColor = Color.White))
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { if(fakeText.isNotBlank()) onSetFakeQuestion(fakeText.uppercase()) }, modifier = Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Yellow, contentColor = Color.Black)) {
                        Text("CAMBIAR PREGUNTA", fontWeight = FontWeight.Black)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(onClick = onAnswerYes, modifier = Modifier.weight(1f).height(80.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50), contentColor = Color.White)) {
                            Text("SÍ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = onAnswerNo, modifier = Modifier.weight(1f).height(80.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336), contentColor = Color.White)) {
                            Text("NO", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (gameState.gameMode == GameMode.INVESTIGATOR && gameState.usedHack == null) {
                        HackButton(
                            type = HackType.PHISHING,
                            isUsed = false,
                            onClick = onUsePhishing,
                            onLongClick = { selectedHackInfo = it }
                        )
                    }
                }
            }
        }
        
        selectedHackInfo?.let { type ->
            HackInfoDialog(type = type, onDismiss = { selectedHackInfo = null })
        }
    }
}

@Composable
fun DetectiveEliminationScreen(
    gameState: GameState,
    onEliminate: (Int) -> Unit,
    onNextRound: () -> Unit,
    onUseHack: (HackType) -> Unit,
    onRandomEliminate: () -> Unit,
    onClockSound: () -> Unit,
    onStopClockSound: () -> Unit
) {
    var selectedId by remember { mutableStateOf<Int?>(null) }
    var leakTimer by remember { mutableIntStateOf(5) }
    var showSecurityOverlay by remember { mutableStateOf(false) }
    var selectedHackInfo by remember { mutableStateOf<HackType?>(null) }
    val culprit = remember(gameState.culpritId) { gameState.characters.find { it.id == gameState.culpritId } }

    LaunchedEffect(gameState.activeEvent, gameState.isPaused) {
        if (gameState.activeEvent == RandomEvent.LEAK) {
            if (!gameState.isPaused) {
                onClockSound()
                leakTimer = 5
                while(leakTimer > 0 && !gameState.isPaused) {
                    delay(1000)
                    if (!gameState.isPaused) leakTimer--
                }
                if (leakTimer == 0 && !gameState.isPaused) onRandomEliminate()
            } else {
                onStopClockSound()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopClockSound()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(painter = painterResource(id = R.drawable.pizarra_fondo), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            Box(modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.7f)).padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TURNO DE LOS DETECTIVES", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        if (gameState.activeEvent == RandomEvent.SECURITY_BREACH) {
                            Text("¡BRECHA DETECTADA! ELIMINACIONES RESTANTES: ${3 - gameState.eliminationsInCurrentRound}", color = Color.Red, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                        Text(text = "Pregunta: ${gameState.fakeQuestion ?: gameState.currentQuestion?.question ?: ""}", color = Color.White, fontSize = 16.sp)
                        Text(text = "Respuesta: ${gameState.currentAnswer ?: ""}", color = Accent, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                    if (gameState.activeEvent == RandomEvent.LEAK) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("FUGA EN", color = Color.Red, fontSize = 10.sp)
                            Text("$leakTimer", color = Color.Red, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
            if (gameState.gameMode == GameMode.INVESTIGATOR && gameState.usedHack == null) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HackButton(type = HackType.SECURITY_CAMERA, isUsed = false, onClick = { onUseHack(HackType.SECURITY_CAMERA); showSecurityOverlay = true }, onLongClick = { selectedHackInfo = it })
                    HackButton(type = HackType.INNOCENTS, isUsed = false, onClick = { onUseHack(HackType.INNOCENTS) }, onLongClick = { selectedHackInfo = it })
                }
            }
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(gameState.characters) { character ->
                    val isEliminated = character.id in gameState.eliminatedIds
                    val isSelected = character.id == selectedId
                    val cardRotationBase = remember(character.id) { (character.id * 3 % 10) - 5f }
                    val cardScale by animateFloatAsState(targetValue = when { isSelected -> 1.15f; isEliminated -> 0.95f; else -> 1f }, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow), label = "cardScale")
                    val cardRotation by animateFloatAsState(targetValue = if (isSelected || isEliminated) 0f else cardRotationBase, animationSpec = tween(300), label = "cardRotation")
                    val elevation by animateDpAsState(targetValue = if (isSelected) 12.dp else 0.dp, label = "cardElevation")
                    Box(modifier = Modifier.zIndex(if (isSelected) 1f else 0f).scale(cardScale).rotate(cardRotation).shadow(elevation, RoundedCornerShape(8.dp))) {
                        CharacterCard(
                            character = character, 
                            isEliminated = isEliminated, 
                            isSelected = isSelected, 
                            onClick = { if(!isEliminated) selectedId = character.id }, 
                            isBlurred = (gameState.activeEvent == RandomEvent.SERVER_DOWN && !isEliminated),
                            blurRadius = 30
                        )
                        if (!isEliminated) {
                            Box(modifier = Modifier.size(20.dp).align(Alignment.TopStart).offset(x = 4.dp, y = 4.dp).shadow(2.dp, CircleShape).background(Brush.radialGradient(listOf(Color.LightGray, Color.DarkGray)), CircleShape).border(1.dp, Color.Black.copy(alpha = 0.5f), CircleShape))
                        }
                    }
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                AnimatedVisibility(visible = selectedId != null, enter = slideInVertically(initialOffsetY = { it }) + fadeIn(), exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(), label = "eliminateButton") {
                    Button(onClick = { onEliminate(selectedId!!); selectedId = null }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White)) {
                        Text(if(gameState.activeEvent == RandomEvent.SECURITY_BREACH) "DESCARTAR (${gameState.eliminationsInCurrentRound}/3)" else "DESCARTAR SOSPECHOSO", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onNextRound, enabled = gameState.hasEliminatedInRound, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = if (gameState.hasEliminatedInRound) Accent else Color.Gray.copy(alpha = 0.3f), contentColor = Color.Black)) {
                    val remaining = if(gameState.activeEvent == RandomEvent.SECURITY_BREACH) 3 - gameState.eliminationsInCurrentRound else 1
                    Text(if(gameState.hasEliminatedInRound) "SIGUIENTE PREGUNTA" else "FALTAN POR DESCARTAR: $remaining", fontWeight = FontWeight.Bold)
                }
            }
        }
        if (showSecurityOverlay) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.95f)).zIndex(10f), contentAlignment = Alignment.Center) {
                LaunchedEffect(Unit) { delay(300); showSecurityOverlay = false }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("¡ACCESO NO AUTORIZADO!", color = Color.Red, fontWeight = FontWeight.Black, fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(32.dp))
                    culprit?.let { 
                        CharacterCard(
                            character = it, 
                            isEliminated = false, 
                            isSelected = false, 
                            onClick = {},
                            isBlurred = true,
                            blurRadius = 60 
                        ) 
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Text("SEÑAL PERDIDA...", color = Color.Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        selectedHackInfo?.let { type ->
            HackInfoDialog(type = type, onDismiss = { selectedHackInfo = null })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HackButton(
    type: HackType, 
    isUsed: Boolean, 
    onClick: () -> Unit,
    onLongClick: (HackType) -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                enabled = !isUsed,
                onClick = onClick,
                onLongClick = { onLongClick(type) }
            ),
        color = if (isUsed) Color.Gray else Color(0xFF1A237E),
        contentColor = Color.White
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = when(type) { HackType.SECURITY_CAMERA -> Icons.Default.Search; HackType.INNOCENTS -> Icons.Default.CheckCircle; HackType.PHISHING -> Icons.Default.Email }, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = when(type) { HackType.SECURITY_CAMERA -> "CÁMARA"; HackType.INNOCENTS -> "INOCENTES"; HackType.PHISHING -> "PHISHING" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun HackInfoDialog(type: HackType, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Qué hace este Hack?") },
        text = {
            Text(text = when(type) {
                HackType.SECURITY_CAMERA -> "HACK CÁMARA: Muestra un destello borroso del culpable durante algunos milisegundos."
                HackType.INNOCENTS -> "HACK INOCENTES: Elimina instantáneamente a 2 sospechosos que no son el culpable."
                HackType.PHISHING -> "HACK PHISHING: Permite al testigo escribir una pregunta personalizada para ayudar a los detectives."
            })
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ENTENDIDO", color = Accent, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = PrimaryDark,
        titleContentColor = Color.White,
        textContentColor = Color.White.copy(alpha = 0.8f)
    )
}

@Composable
fun VictoryScreen(questionsUsed: Int, durationSeconds: Long, onPlayAgain: () -> Unit, onStopClockSound: () -> Unit) {
    LaunchedEffect(Unit) { onStopClockSound() }
    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    val timeFormatted = if (minutes > 0) "${minutes}m ${seconds}s" else "${seconds}s"
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF00FF41)).systemBarsPadding(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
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
fun DefeatScreen(onPlayAgain: () -> Unit, onStopClockSound: () -> Unit) {
    LaunchedEffect(Unit) { onStopClockSound() }
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFF1744)).systemBarsPadding(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("¡DERROTA!", color = Color.White, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Eliminaron al culpable real.", color = Color.White, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onPlayAgain, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) {
            Text("REINTENTAR")
        }
    }
}
