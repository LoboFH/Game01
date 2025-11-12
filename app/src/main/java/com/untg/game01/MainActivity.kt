// 📍 Archivo: MainActivity.kt
package com.utng.game01 //<- Paquete ajustado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.utng.game01.presentation.screen.GameScreen
import com.utng.game01.ui.theme.Game01Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Game01Theme { // <-- Aplicamos nuestro tema
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GameScreen() // <-- Aquí se inicia la pantalla del juego
                }
            }
        }
    }
}