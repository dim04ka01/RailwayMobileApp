package com.example.railwaymobileapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.railwaymobileapp.ui.auth.LoginScreen
import com.example.railwaymobileapp.ui.home.HomeScreen
import com.example.railwaymobileapp.ui.wagons.WagonListScreen
import com.example.railwaymobileapp.ui.recognition.RecognitionScreen

@Composable
fun AppNavHost() {
    // Контроллер, который управляет переходами между экранами
    val navController = rememberNavController()

    // Начинаем всегда с экрана логина
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // 1. ЭКРАН ЛОГИНА
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    // При успешном входе переходим на главный экран
                    // popUpTo("login") { inclusive = true } очищает стек,
                    // чтобы пользователь не мог вернуться на логин кнопкой "Назад"
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // 2. ГЛАВНЫЙ ЭКРАН
        composable("home") {
            HomeScreen(
                onLogout = {
                    // При выходе возвращаемся на логин и очищаем стек
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onOpenWagons = {
                    // Переход на экран со списком вагонов
                    navController.navigate("wagons")
                },
                onOpenRecognition = {
                    navController.navigate("recognition")
                }
            )
        }

        // 3. ЭКРАН СО СПИСКОМ ВАГОНОВ
        composable("wagons") {
            WagonListScreen(
                onBack = {
                    // Кнопка "Назад" в верхней панели просто закрывает текущий экран
                    navController.popBackStack()
                }
            )
        }
        composable("recognition") {
            RecognitionScreen(onBack = { navController.popBackStack() })
        }
    }
}