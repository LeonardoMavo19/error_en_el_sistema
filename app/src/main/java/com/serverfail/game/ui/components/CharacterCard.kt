package com.serverfail.game.ui.components

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.serverfail.game.data.Character

@Composable
fun CharacterCard(
    character: Character,
    isEliminated: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBlurred: Boolean = false,
    isGrayscale: Boolean = false,
    blurRadius: Int = 15
) {
    val context = LocalContext.current
    val alpha = if (isEliminated) 0.3f else 1f
    
    val imageResId = remember(character.id) {
        context.resources.getIdentifier("personaje_${character.id}", "drawable", context.packageName)
    }
    
    // Filtro de color agresivo: muy bajo contraste para fundir facciones por completo
    val colorFilter = remember(isGrayscale, isBlurred) {
        val matrix = ColorMatrix()
        if (isGrayscale) matrix.setToSaturation(0f)
        
        if (isBlurred) {
            val contrast = 0.44f // Reducido drásticamente para eliminar nitidez
            val m = floatArrayOf(
                contrast, 0f, 0f, 0f, 0f,
                0f, contrast, 0f, 0f, 0f,
                0f, 0f, contrast, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            matrix.timesAssign(ColorMatrix(m))
        }
        ColorFilter.colorMatrix(matrix)
    }

    Box(
        modifier = modifier
            .width(280.dp)
            .height(420.dp)
            .alpha(alpha)
            .clickable(enabled = !isEliminated) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (imageResId != 0) {
            val painter = painterResource(id = imageResId)
            
            if (isBlurred) {
                // TÉCNICA DE DESENFOQUE PROFUNDO POR SOFTWARE (25 CAPAS)
                // Usamos un desplazamiento mayor y una cuadrícula de 5x5 para una distorsión total
                val d = (blurRadius / 1.7).dp
                val layerAlpha = 0.16f
                
                Box(Modifier.fillMaxSize()) {
                    for (i in -2..2) {
                        for (j in -2..2) {
                            Image(
                                painter = painter,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset(x = (d * i), y = (d * j))
                                    .alpha(layerAlpha),
                                contentScale = ContentScale.Fit,
                                colorFilter = colorFilter
                            )
                        }
                    }
                }
            } else {
                Image(
                    painter = painter,
                    contentDescription = character.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    colorFilter = colorFilter
                )
            }
        }

        if (isSelected) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Cyan.copy(alpha = 0.1f)))
        }

        if (isEliminated) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)),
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
