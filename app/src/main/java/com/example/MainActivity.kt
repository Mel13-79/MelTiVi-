package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MelTiViApp
import com.example.ui.detectUiMode
import com.example.ui.theme.MelTiViTheme
import com.example.ui.viewmodel.MelTiViViewModel

/**
 * Главная Activity приложения MelTiVi (запускается и на телефоне, и через LeanbackLauncher на Android TV).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val uiMode = remember { detectUiMode(this@MainActivity) }
            val viewModel: MelTiViViewModel = viewModel()
            val themeSettings by viewModel.themeSettings.collectAsStateWithLifecycle()
            MelTiViTheme(themeMode = themeSettings.themeMode) {
                MelTiViApp(uiMode = uiMode, viewModel = viewModel)
            }
        }
    }
}
