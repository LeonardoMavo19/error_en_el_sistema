package com.serverfail.game.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.serverfail.game.data.Character

/**
 * Tarjeta de personaje: Maximiza la ilustración del usuario.
 */
@Composable
fun CharacterCard(
    character: Character,
    isEliminated: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val alpha = if (isEliminated) 0.3f else 1f
    
    val imageResName = "personaje_${character.id}"
    val imageResId = context.resources.getIdentifier(imageResName, "drawable", context.packageName)
    
    Box(
        modifier = modifier
            .width(280.dp) // Aumentado de 260 a 280
            .height(420.dp) // Aumentado de 390 a 420
            .alpha(alpha)
            .clickable(enabled = !isEliminated) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (imageResId != 0) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = character.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit 
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.DarkGray.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "?",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.LightGray
                )
            }
        }
        
        // Efecto visual muy suave al seleccionar
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Cyan.copy(alpha = 0.1f))
            )
        }

        // Indicador de eliminado
        if (isEliminated) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ELIMINADO",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.Red,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.7f)).padding(horizontal = 8.dp)
                )
            }
        }
    }
}

/**
 * Tarjeta Compacta (usada en revelación)
 */
@Composable
fun CharacterCardCompact(
    character: Character,
    isEliminated: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val alpha = if (isEliminated) 0.3f else 1f
    val imageResName = "personaje_${character.id}"
    val imageResId = context.resources.getIdentifier(imageResName, "drawable", context.packageName)
    
    Box(
        modifier = modifier
            .size(160.dp, 240.dp) // Aumentado ligeramente para mantener consistencia
            .alpha(alpha)
            .clickable(enabled = !isEliminated) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (imageResId != 0) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                text = "${character.id}",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.Gray
            )
        }
        
        if (isEliminated) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "X",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.Red,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
