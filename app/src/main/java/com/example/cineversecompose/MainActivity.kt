package com.example.cineversecompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cineversecompose.core.designsystem.theme.CineVerseTheme
import com.example.cineversecompose.sandbox.TmdbSandboxScreen
import dagger.hilt.android.AndroidEntryPoint

/** @AndroidEntryPoint permite que Hilt entregue ViewModels a las pantallas de esta Activity. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CineVerseTheme {
                TmdbSandboxScreen()
            }
        }
    }
}