package com.example.railwaymobileapp // <-- Обратите внимание на пакет!

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.railwaymobileapp.ui.navigation.AppNavHost
import com.example.railwaymobileapp.ui.theme.RailwayMobileAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RailwayMobileAppTheme  {
                AppNavHost()
            }
        }
    }
}