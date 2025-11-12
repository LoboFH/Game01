// 📍 Archivo: presentation/viewmodel/GameViewModel.kt
package com.utng.game01.presentation.viewmodel //<- Paquete ajustado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utng.game01.data.model.*
import com.utng.game01.domain.physics.PhysicsEngine
import com.utng.game01.domain.physics.CollisionDetector
import com.utng.game01.util.GameConstants
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

class GameViewModel : ViewModel() {

    private val physicsEngine = PhysicsEngine()
    private val collisionDetector = CollisionDetector()

    private val _gameState = MutableStateFlow(createInitialState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var gameLoopJob: Job? = null

    // Banderas para movimiento continuo
    private var isMovingLeft = false
    private var isMovingRight = false

    init {
        startGame()
    }

    // Define el estado inicial del nivel 1
    private fun createInitialState(): GameState {
        return GameState(
            player = Player(
                position = Offset(100f, 630f), // 700 (suelo) - 70 (alto) = 630
                size = IntSize(50, 70)
            ),
            platforms = createLevel1Platforms(),
            enemies = createLevel1Enemies(),
            coins = createLevel1Coins(),
            gameStatus = GameStatus.PLAYING,
            currentLevel = 1
        )
    }

    // --- Definiciones del Nivel 1 ---
    private fun createLevel1Platforms(): List<Platform> {
        return listOf(
            // El suelo principal
            Platform(
                position = Offset(0f, 700f),
                size = IntSize(800, 50),
                type = PlatformType.NORMAL
            ),
            Platform(
                position = Offset(300f, 600f),
                size = IntSize(150, 30),
                type = PlatformType.NORMAL
            ),
            Platform(
                position = Offset(600f, 500f),
                size = IntSize(150, 30),
                type = PlatformType.NORMAL
            ),
            Platform(
                position = Offset(900f, 400f),
                size = IntSize(150, 30),
                type = PlatformType.NORMAL
            ),
            Platform(
                position = Offset(1200f, 500f),
                size = IntSize(150, 30),
                type = PlatformType.NORMAL
            ),
            Platform(
                position = Offset(1500f, 600f),
                size = IntSize(150, 30),
                type = PlatformType.BOUNCY // Plataforma saltarina
            ),
            Platform(
                position = Offset(1800f, 700f),
                size = IntSize(200, 50),
                type = PlatformType.NORMAL
            )
            // Agrega más plataformas para llenar el mundo de 3000f
        )
    }

    private fun createLevel1Enemies(): List<Enemy> {
        return listOf(
            Enemy(position = Offset(400f, 560f), type = EnemyType.GOOMBA), // 600 - 40
            Enemy(position = Offset(700f, 460f), type = EnemyType.GOOMBA), // 500 - 40
            Enemy(position = Offset(1000f, 360f), type = EnemyType.GOOMBA) // 400 - 40
        )
    }

    private fun createLevel1Coins(): List<Coin> {
        return listOf(
            Coin(position = Offset(350f, 550f)),
            Coin(position = Offset(650f, 450f)),
            Coin(position = Offset(950f, 350f)),
            Coin(position = Offset(1250f, 450f)),
            Coin(position = Offset(1550f, 550f))
        )
    }
    // --- Fin de definiciones del Nivel 1 ---

    fun startGame() {
        gameLoopJob?.cancel() // Cancela cualquier bucle anterior

        gameLoopJob = viewModelScope.launch {
            while (true) {
                val startTime = System.currentTimeMillis()

                if (_gameState.value.isActive()) {
                    updateGame() // Corre un frame del juego
                }

                // Controla los FPS
                val elapsedTime = System.currentTimeMillis() - startTime
                val delayTime = GameConstants.FRAME_TIME_MS - elapsedTime
                if (delayTime > 0) {
                    delay(delayTime)
                }
            }
        }
    }

    /**
     * Esta es la función principal del "Game Loop"
     */
    private fun updateGame() {
        _gameState.update { currentState ->
            var updatedPlayer = currentState.player

            // 1. Aplicar movimiento horizontal basado en los botones presionados
            updatedPlayer = when {
                isMovingLeft -> physicsEngine.applyHorizontalMovement(updatedPlayer, -1f)
                isMovingRight -> physicsEngine.applyHorizontalMovement(updatedPlayer, 1f)
                else -> physicsEngine.stopHorizontalMovement(updatedPlayer)
            }

            // 2. Actualizar física (gravedad, salto, colisión con plataformas)
            updatedPlayer = physicsEngine.updatePlayer(
                updatedPlayer,
                currentState.getActivePlatforms()
            )

            // 3. Actualizar enemigos (moverlos)
            val updatedEnemies = currentState.enemies.map { enemy ->
                physicsEngine.updateEnemy(enemy, currentState.getActivePlatforms())
            }

            // 4. Detectar colisiones con enemigos
            var playerAfterEnemyCollisions = updatedPlayer
            var finalEnemies = updatedEnemies

            for ((index, enemy) in updatedEnemies.withIndex()) {
                val collision = collisionDetector.checkPlayerEnemyCollision(
                    playerAfterEnemyCollisions,
                    enemy
                )

                if (collision != null && collision.collided) {
                    if (collision.jumpedOnTop) {
                        // Enemigo derrotado
                        finalEnemies = finalEnemies.toMutableList().apply {
                            this[index] = enemy.copy(isAlive = false)
                        }
                        // Rebote pequeño
                        playerAfterEnemyCollisions = playerAfterEnemyCollisions.copy(
                            velocity = playerAfterEnemyCollisions.velocity.copy(y = -10f),
                            score = playerAfterEnemyCollisions.score + GameConstants.ENEMY_DEFEAT_POINTS
                        )
                    } else if (!playerAfterEnemyCollisions.isInvulnerable) {
                        // Jugador recibe daño
                        playerAfterEnemyCollisions = takeDamage(playerAfterEnemyCollisions)
                    }
                }
            }

            // 5. Detectar colisiones con monedas
            var updatedCoins = currentState.coins
            var finalScore = playerAfterEnemyCollisions.score

            currentState.coins.forEachIndexed { index, coin ->
                if (!coin.isCollected &&
                    collisionDetector.checkPlayerCoinCollision(playerAfterEnemyCollisions, coin)) {
                    updatedCoins = updatedCoins.toMutableList().apply {
                        this[index] = coin.copy(isCollected = true)
                    }
                    finalScore += coin.value
                }
            }

            playerAfterEnemyCollisions = playerAfterEnemyCollisions.copy(score = finalScore)

            // 6. Actualizar temporizador de invulnerabilidad
            if (playerAfterEnemyCollisions.isInvulnerable) {
                val newTimer = playerAfterEnemyCollisions.invulnerabilityTimer - GameConstants.FRAME_TIME_MS
                if (newTimer <= 0) {
                    playerAfterEnemyCollisions = playerAfterEnemyCollisions.copy(
                        isInvulnerable = false,
                        invulnerabilityTimer = 0
                    )
                } else {
                    playerAfterEnemyCollisions = playerAfterEnemyCollisions.copy(
                        invulnerabilityTimer = newTimer
                    )
                }
            }

            // 7. Actualizar cámara
            val newCameraOffset = calculateCameraOffset(playerAfterEnemyCollisions.position.x)

            // 8. Verificar condiciones de victoria/derrota
            val newGameStatus = when {
                playerAfterEnemyCollisions.lives <= 0 -> GameStatus.GAME_OVER
                // Condición de victoria (ej. llegar al final del mundo)
                playerAfterEnemyCollisions.position.x >= GameConstants.WORLD_WIDTH - 200 ->
                    GameStatus.LEVEL_COMPLETE
                else -> currentState.gameStatus
            }

            // Devolver el nuevo estado actualizado
            currentState.copy(
                player = playerAfterEnemyCollisions,
                enemies = finalEnemies,
                coins = updatedCoins,
                cameraOffset = newCameraOffset,
                gameStatus = newGameStatus
            )
        }
    }

    private fun takeDamage(player: Player): Player {
        val newLives = player.lives - 1
        return player.copy(
            lives = newLives,
            isInvulnerable = true, // Activa invulnerabilidad
            invulnerabilityTimer = GameConstants.INVULNERABILITY_TIME_MS, // Por 2 segundos
            velocity = player.velocity.copy(x = -5f, y = -8f) // Empujón hacia atrás
        )
    }

    // Calcula el scroll de la cámara
    private fun calculateCameraOffset(playerX: Float): Float {
        val screenCenter = GameConstants.SCREEN_WIDTH / 2
        // La cámara sigue al jugador, pero se detiene en los bordes del mundo
        return (playerX - screenCenter).coerceAtLeast(0f)
            .coerceAtMost(GameConstants.WORLD_WIDTH - GameConstants.SCREEN_WIDTH)
    }

    // --- Funciones de Eventos de la UI ---

    fun jump() {
        _gameState.update { currentState ->
            currentState.copy(
                player = physicsEngine.applyJump(currentState.player)
            )
        }
    }

    fun moveLeft() {
        isMovingLeft = true
    }

    fun moveRight() {
        isMovingRight = true
    }

    fun stopMoveLeft() {
        isMovingLeft = false
    }

    fun stopMoveRight() {
        isMovingRight = false
    }

    fun togglePause() {
        _gameState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun restartGame() {
        _gameState.value = createInitialState()
        isMovingLeft = false
        isMovingRight = false
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel() // Detiene el bucle del juego al cerrar la app
    }
}