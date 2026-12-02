package com.example.railwaymobileapp // <-- ИСПРАВЛЕНО

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.railwaymobileapp.ui.navigation.AppNavHost // <-- ИСПРАВЛЕНО
import com.example.railwaymobileapp.ui.theme.RailwayMobileAppTheme // <-- ИСПРАВЛЕНО
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RailwayMobileAppTheme {
                AppNavHost()
            }
        }
    }
}