// 📍 Archivo: presentation/component/GameControls.kt
package com.utng.game01.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameControls(
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onStopMoveLeft: () -> Unit,
    onStopMoveRight: () -> Unit,
    onJump: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Botones de Movimiento
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            MovementButton(
                text = "←",
                onPress = onMoveLeft,
                onRelease = onStopMoveLeft
            )

            MovementButton(
                text = "→",
                onPress = onMoveRight,
                onRelease = onStopMoveRight
            )
        }

        // Botón de Salto
        JumpButton(onClick = onJump)
    }
}

@Composable
private fun MovementButton(
    text: String,
    onPress: () -> Unit,
    onRelease: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    // Este LaunchedEffect detecta si el botón está presionado
    // y llama a la función correspondiente del ViewModel
    LaunchedEffect(isPressed) {
        if (isPressed) {
            onPress()
        } else {
            onRelease()
        }
    }

    Box(
        modifier = Modifier
            .size(70.dp)
            .background(
                color = if (isPressed) Color(0xFF3498DB) else Color(0xFF2C3E50),
                shape = CircleShape
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease() // Espera a que el dedo se levante
                        isPressed = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 32.sp
        )
    }
}

@Composable
private fun JumpButton(onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(80.dp)
            .background(
                color = if (isPressed) Color(0xFFFF6B6B) else Color(0xFFE74C3C),
                shape = CircleShape
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        onClick() // Llama a jump() solo una vez al presionar
                        tryAwaitRelease()
                        isPressed = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "JUMP",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}