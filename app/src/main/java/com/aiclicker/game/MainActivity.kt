package com.aiclicker.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aiclicker.game.ui.GameScreen
import com.aiclicker.game.ui.theme.AiClickerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AiClickerTheme {
                GameScreen()
            }
        }
    }
}
