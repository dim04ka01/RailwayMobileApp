package com.example.railwaymobileapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.railwaymobileapp.ui.auth.LoginScreen
import com.example.railwaymobileapp.ui.home.HomeScreen
import com.example.railwaymobileapp.ui.wagons.WagonListScreen
import com.example.railwaymobileapp.ui.wagons.WagonDetailScreen
import com.example.railwaymobileapp.ui.locomotives.LocomotiveListScreen
import com.example.railwaymobileapp.ui.locomotives.LocomotiveDetailScreen
import com.example.railwaymobileapp.ui.recognition.RecognitionScreen
import com.example.railwaymobileapp.ui.profile.ProfileScreen
import com.example.railwaymobileapp.ui.maintenance.MaintenanceScreen
import com.example.railwaymobileapp.ui.maintenance.CreateMaintenanceRecordScreen
import com.example.railwaymobileapp.ui.maintenance.MaintenanceRequestDetailScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    // Начинаем всегда с экрана логина
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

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

        composable("home") {
            HomeScreen(
                onLogout = {
                    // При выходе возвращаемся на логин и очищаем стек
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onOpenWagons = { navController.navigate("wagons") },
                onOpenLocomotives = { navController.navigate("locomotives") },
                onOpenMaintenance = { navController.navigate("maintenance") },
                onOpenRecognition = { navController.navigate("recognition") },
                onOpenProfile = { navController.navigate("profile") }
            )
        }

        composable("profile") {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("wagons") {
            WagonListScreen(
                onBack = {
                    navController.popBackStack()
                },
                onWagonClick = { wagonId ->
                    navController.navigate("wagon/$wagonId")
                }
            )
        }

        composable(
            route = "wagon/{wagonId}",
            arguments = listOf(
                navArgument("wagonId") {
                    type = NavType.StringType
                }
            )
        ) {
            WagonDetailScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("locomotives") {
            LocomotiveListScreen(
                onBack = { navController.popBackStack() },
                onLocomotiveClick = { locomotiveId ->
                    navController.navigate("locomotive/$locomotiveId")
                }
            )
        }

        composable(
            route = "locomotive/{locomotiveId}",
            arguments = listOf(
                navArgument("locomotiveId") { type = NavType.StringType }
            )
        ) {
            LocomotiveDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable("recognition") {
            RecognitionScreen(onBack = { navController.popBackStack() })
        }

        composable("maintenance") {
            MaintenanceScreen(
                onBack = { navController.popBackStack() },
                onAddRecord = { navController.navigate("maintenance/create") },
                onRequestClick = { requestId ->
                    navController.navigate("maintenance/request/$requestId")
                }
            )
        }

        composable(
            route = "maintenance/request/{requestId}",
            arguments = listOf(navArgument("requestId") { type = NavType.IntType })
        ) { backStack ->
            val requestId = backStack.arguments?.getInt("requestId") ?: return@composable
            MaintenanceRequestDetailScreen(
                onBack = { navController.popBackStack() },
                onExecuteRequest = { transportId, reqId ->
                    navController.navigate("maintenance/create-from-request/$transportId/$reqId")
                }
            )
        }

        // Форма создания записи «с нуля» (из кнопки «+» в списке обслуживания)
        composable("maintenance/create") {
            CreateMaintenanceRecordScreen(
                transportId = null,
                requestId = null,
                onBack = { navController.popBackStack() },
                onCreated = { navController.popBackStack() }
            )
        }

        // Форма создания записи с предзаполнением из заявки («Выполнить заявку»)
        composable(
            route = "maintenance/create-from-request/{transportId}/{requestId}",
            arguments = listOf(
                navArgument("transportId") { type = NavType.StringType },
                navArgument("requestId") { type = NavType.IntType }
            )
        ) { backStack ->
            val transportId = backStack.arguments?.getString("transportId")
            val requestId = backStack.arguments?.getInt("requestId")
            CreateMaintenanceRecordScreen(
                transportId = transportId,
                requestId = requestId,
                onBack = { navController.popBackStack() },
                onCreated = { navController.popBackStack() }
            )
        }
    }
}