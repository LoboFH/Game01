// 📍 Archivo: presentation/screen/GameScreen.kt
package com.utng.game01.presentation.screen //<- Paquete ajustado

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.utng.game01.data.model.GameStatus
import com.utng.game01.presentation.component.*
import com.utng.game01.presentation.viewmodel.GameViewModel

@Composable
fun GameScreen(
    viewModel: GameViewModel = viewModel()
) {
    // Observa el estado del juego desde el ViewModel
    val gameState by viewModel.gameState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF87CEEB)) // Color de fondo del cielo
    ) {
        // --- Capa del Juego (Jugador, Plataformas, etc.) ---
        Box(modifier = Modifier.fillMaxSize()) {

            // Dibuja todas las plataformas
            gameState.platforms.forEach { platform ->
                PlatformComponent(
                    platform = platform,
                    cameraOffset = gameState.cameraOffset
                )
            }

            // Dibuja todas las monedas
            gameState.coins.forEach { coin ->
                CoinComponent(
                    coin = coin,
                    cameraOffset = gameState.cameraOffset
                )
            }

            // Dibuja todos los enemigos
            gameState.enemies.forEach { enemy ->
                EnemyComponent(
                    enemy = enemy,
                    cameraOffset = gameState.cameraOffset
                )
            }

            // Dibuja al jugador
            PlayerComponent(
                player = gameState.player,
                cameraOffset = gameState.cameraOffset
            )
        }

        // --- Capa de UI (Controles, HUD, Menús) ---

        // HUD (Score, Vidas, Tiempo)
        GameHUD(
            player = gameState.player,
            timeRemaining = gameState.timeRemaining,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Controles Táctiles
        GameControls(
            onMoveLeft = { viewModel.moveLeft() },
            onMoveRight = { viewModel.moveRight() },
            onStopMoveLeft = { viewModel.stopMoveLeft() },
            onStopMoveRight = { viewModel.stopMoveRight() },
            onJump = { viewModel.jump() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )

        // Pantalla de Game Over
        if (gameState.gameStatus == GameStatus.GAME_OVER) {
            GameOverScreen(
                score = gameState.player.score,
                onRestart = { viewModel.restartGame() }
            )
        }

        // Pantalla de Nivel Completado
        if (gameState.gameStatus == GameStatus.LEVEL_COMPLETE) {
            LevelCompleteScreen(
                score = gameState.player.score,
                onNextLevel = { viewModel.restartGame() } // Reinicia por ahora
            )
        }
    }
}

// Componente para la pantalla de Nivel Completado
@Composable
fun LevelCompleteScreen(
    score: Int,
    onNextLevel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "LEVEL COMPLETE!",
                color = Color.Green,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Score: $score",
                color = Color.White,
                fontSize = 32.sp
            )

            Button(onClick = onNextLevel) {
                Text("Next Level")
            }
        }
    }
}