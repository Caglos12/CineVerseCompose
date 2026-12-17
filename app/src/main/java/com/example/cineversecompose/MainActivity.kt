package com.example.cineversecompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cineversecompose.core.designsystem.theme.CineVerseTheme
import com.example.cineversecompose.ui.CineVerseApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isOffline by viewModel.isOffline.collectAsStateWithLifecycle()
            CineVerseTheme {
                CineVerseApp(isOffline = isOffline)
            }
        }
    }
}