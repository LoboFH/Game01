// 📍 Archivo: domain/physics/PhysicsEngine.kt
package com.utng.game01.domain.physics //<- Paquete ajustado

import androidx.compose.ui.geometry.Offset
import com.utng.game01.data.model.Player
import com.utng.game01.data.model.Platform
import com.utng.game01.data.model.Enemy
import com.utng.game01.data.model.Direction
import com.utng.game01.util.GameConstants
import kotlin.math.abs

class PhysicsEngine(
    private val collisionDetector: CollisionDetector = CollisionDetector()
) {

    /**
     * Actualiza la física del jugador (gravedad, colisiones)
     */
    fun updatePlayer(
        player: Player,
        platforms: List<Platform>,
        deltaTime: Float = 1f // Se usa para suavizar, pero aquí es 1 (por frame)
    ): Player {
        // 1. Aplicar gravedad
        val newVelocityY = player.velocity.y + GameConstants.GRAVITY

        // 2. Calcular nueva posición tentativa
        val newPositionX = player.position.x + player.velocity.x
        val newPositionY = player.position.y + newVelocityY

        // 3. Crear jugador actualizado con nueva posición/velocidad
        var updatedPlayer = player.copy(
            position = Offset(newPositionX, newPositionY),
            velocity = Offset(player.velocity.x, newVelocityY)
        )

        // 4. Detectar colisiones con plataformas
        var landedOnPlatform = false
        for (platform in platforms) {
            if (!platform.canSupport()) continue

            val collision = collisionDetector.checkPlayerPlatformCollision(
                updatedPlayer,
                platform
            )

            if (collision != null) {
                when (collision.side) {
                    CollisionSide.TOP -> {
                        // Si colisiona por ARRIBA (pies del jugador)
                        updatedPlayer = updatedPlayer.copy(
                            position = Offset(
                                updatedPlayer.position.x,
                                platform.position.y - updatedPlayer.size.height // Pone al jugador justo encima
                            ),
                            velocity = Offset(updatedPlayer.velocity.x, 0f) // Detiene caída
                        )
                        landedOnPlatform = true
                    }
                    CollisionSide.BOTTOM -> {
                        // Si colisiona por ABAJO (cabeza del jugador)
                        updatedPlayer = updatedPlayer.copy(
                            position = Offset(
                                updatedPlayer.position.x,
                                platform.position.y + platform.size.height // Pone al jugador justo debajo
                            ),
                            velocity = Offset(updatedPlayer.velocity.x, 0f) // Detiene salto
                        )
                    }
                    CollisionSide.LEFT, CollisionSide.RIGHT -> {
                        // Si choca de lado, detiene movimiento horizontal
                        updatedPlayer = updatedPlayer.copy(
                            velocity = Offset(0f, updatedPlayer.velocity.y)
                        )
                    }
                    CollisionSide.NONE -> {}
                }
            }
        }

        // 5. Verificar límite del suelo
        val groundY = GameConstants.GROUND_LEVEL - updatedPlayer.size.height
        val isOnGround = updatedPlayer.position.y >= groundY

        if (isOnGround) {
            updatedPlayer = updatedPlayer.copy(
                position = Offset(updatedPlayer.position.x, groundY),
                velocity = Offset(updatedPlayer.velocity.x, 0f)
            )
        }

        // 6. Actualizar estado de salto
        val grounded = isOnGround || landedOnPlatform
        updatedPlayer = updatedPlayer.copy(
            isJumping = !grounded
        )

        // 7. Limitar posición horizontal al mundo
        val clampedX = updatedPlayer.position.x.coerceIn(
            0f,
            GameConstants.WORLD_WIDTH - updatedPlayer.size.width
        )

        updatedPlayer = updatedPlayer.copy(
            position = Offset(clampedX, updatedPlayer.position.y)
        )

        // 8. Actualizar estado visual (IDLE, RUNNING, etc.)
        return updatedPlayer.updateState()
    }

    fun applyJump(player: Player): Player {
        return if (!player.isJumping) { // Solo salta si no está ya en el aire
            player.copy(
                velocity = player.velocity.copy(y = GameConstants.JUMP_FORCE),
                isJumping = true
            )
        } else {
            player // No cambia si ya está saltando
        }
    }

    fun applyHorizontalMovement(player: Player, direction: Float): Player {
        val newVelocityX = (GameConstants.MOVE_SPEED * direction).coerceIn(
            -GameConstants.MAX_HORIZONTAL_SPEED,
            GameConstants.MAX_HORIZONTAL_SPEED
        )

        val newFacingRight = when {
            direction > 0 -> true
            direction < 0 -> false
            else -> player.isFacingRight
        }

        return player.copy(
            velocity = player.velocity.copy(x = newVelocityX),
            isFacingRight = newFacingRight
        )
    }

    fun stopHorizontalMovement(player: Player): Player {
        return player.copy(
            velocity = player.velocity.copy(x = 0f)
        )
    }

    fun updateEnemy(enemy: Enemy, platforms: List<Platform>): Enemy {
        if (!enemy.isAlive) return enemy

        val newX = enemy.position.x + enemy.velocity.x

        // Revisa si el enemigo debe voltearse (llegó al borde de una plataforma)
        val shouldTurn = platforms.any { platform ->
            val enemyBottom = enemy.position.y + enemy.size.height
            val onPlatform = abs(enemyBottom - platform.position.y) < 5f

            if (onPlatform) {
                val enemyRight = newX + enemy.size.width
                val enemyLeft = newX

                when (enemy.direction) {
                    Direction.RIGHT -> enemyRight >= platform.position.x + platform.size.width
                    Direction.LEFT -> enemyLeft <= platform.position.x
                }
            } else {
                false // No está en una plataforma, no puede voltearse
            }
        }

        val newDirection = if (shouldTurn) {
            when (enemy.direction) {
                Direction.RIGHT -> Direction.LEFT
                Direction.LEFT -> Direction.RIGHT
            }
        } else {
            enemy.direction
        }

        val newVelocityX = when (newDirection) {
            Direction.RIGHT -> GameConstants.ENEMY_SPEED
            Direction.LEFT -> -GameConstants.ENEMY_SPEED
        }

        return enemy.copy(
            position = Offset(newX, enemy.position.y),
            velocity = enemy.velocity.copy(x = newVelocityX),
            direction = newDirection
        )
    }
}