// 📍 Archivo: presentation/component/PlayerComponent.kt
package com.utng.game01.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.utng.game01.data.model.Player

@Composable
fun PlayerComponent(
    player: Player,
    cameraOffset: Float,
    modifier: Modifier = Modifier
) {
    // Calcula la posición en pantalla restando el offset de la cámara
    val screenX = player.position.x - cameraOffset
    val screenY = player.position.y

    val playerColor = Color(0xFFE74C3C) // Color rojo para el jugador

    // Controla el parpadeo cuando el jugador es invulnerable
    val alpha = if (player.isInvulnerable) {
        // Alterna entre 0.3f y 1f basado en el temporizador
        if ((player.invulnerabilityTimer / 100) % 2 == 0L) 0.3f else 1f
    } else {
        1f // Opacidad normal
    }

    Box(
        modifier = modifier
            .offset(x = screenX.dp, y = screenY.dp) // Posición en pantalla
            .size(width = player.size.width.dp, height = player.size.height.dp)
            .alpha(alpha) // Aplica el efecto de parpadeo
            .background(
                color = playerColor,
                shape = RoundedCornerShape(8.dp)
            )
    )
}