package com.sunkar.relatfinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("О приложении", style = MaterialTheme.typography.headlineMedium)
        Text("Название: RelatFinder", style = MaterialTheme.typography.titleMedium)
        Text("Пакет: com.sunkar.relatfinder", style = MaterialTheme.typography.bodyMedium)
        Text(
            "Приложение для поиска напарников, единомышленников и участников проектов с фильтрацией и откликами.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text("Автор: Sadykov Sunkar", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onBack) {
            Text("Назад к поиску")
        }
    }
}