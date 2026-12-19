package com.deenislam.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.deenislam.app.data.AppPreferences
import com.deenislam.app.ui.DeenIslamNavHost
import com.deenislam.app.ui.theme.DeenIslamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableStateOf(AppPreferences.themeMode(applicationContext)) }
            DeenIslamTheme(themeMode = themeMode) {
                DeenIslamNavHost(
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        AppPreferences.setThemeMode(applicationContext, mode)
                        themeMode = mode
                    },
                )
            }
        }
    }
}
