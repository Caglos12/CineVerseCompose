package com.example.cineversecompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.cineversecompose.core.designsystem.theme.CineVerseTheme
import com.example.cineversecompose.navigation.CineVerseNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CineVerseTheme {
                val navController = rememberNavController()
                CineVerseNavHost(navController = navController)
            }
        }
    }
}