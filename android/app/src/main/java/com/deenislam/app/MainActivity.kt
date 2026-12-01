package com.deenislam.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.deenislam.app.ui.DeenIslamNavHost
import com.deenislam.app.ui.theme.DeenIslamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeenIslamTheme {
                DeenIslamNavHost()
            }
        }
    }
}
