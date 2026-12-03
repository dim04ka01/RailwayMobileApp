package com.example.railwaymobileapp.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onOpenWagons: () -> Unit,
    onOpenLocomotives: () -> Unit,
    onOpenMaintenance: () -> Unit,
    onOpenRecognition: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Главная") },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Профиль")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Добро пожаловать!", fontSize = 22.sp)
            Text(
                "Разделы системы будут появляться здесь по мере готовности.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onOpenMaintenance,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Обслуживание") }
            Button(
                onClick = onOpenWagons,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Вагоны") }
            Button(
                onClick = onOpenLocomotives,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Локомотивы") }
            Button(
                onClick = onOpenRecognition,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Распознать вагон по фото") }

        }
    }
}