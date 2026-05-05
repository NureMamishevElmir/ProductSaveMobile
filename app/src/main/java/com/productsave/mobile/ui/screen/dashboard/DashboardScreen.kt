package com.productsave.mobile.ui.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.ui.common.ErrorState
import com.productsave.mobile.ui.common.Formatters
import com.productsave.mobile.ui.common.LoadingState
import com.productsave.mobile.ui.common.ScreenScaffold
import com.productsave.mobile.ui.theme.Danger
import com.productsave.mobile.ui.theme.Ok
import com.productsave.mobile.ui.theme.Warning

@Composable
fun DashboardScreen(container: AppContainer) {
    val viewModel = remember {
        DashboardViewModel(
            container.measurementRepository,
            container.sensorRepository,
            container.productRepository,
            container.storageRepository
        )
    }
    val state by viewModel.state.collectAsState()

    ScreenScaffold(
        title = "Огляд",
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Оновити")
            }
        }
    ) { padding ->
        when {
            state.loading && state.measurementsCount == 0 -> LoadingState(modifier = Modifier.padding(padding))
            state.error != null -> ErrorState(state.error ?: "", modifier = Modifier.padding(padding))
            else -> DashboardContent(state, padding)
        }
    }
}

@Composable
private fun DashboardContent(state: DashboardUiState, padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionTitle("Поточні показники") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.DeviceThermostat,
                    label = "Темп. (середня)",
                    value = Formatters.temperature(state.averageTemperature),
                    accent = MaterialTheme.colorScheme.primary
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.WaterDrop,
                    label = "Вологість (сер.)",
                    value = Formatters.humidity(state.averageHumidity),
                    accent = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        item { SectionTitle("Система") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Sensors,
                    label = "Сенсори",
                    value = state.sensorsCount.toString(),
                    accent = MaterialTheme.colorScheme.secondary
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Inventory2,
                    label = "Партії",
                    value = state.measurementsCount.toString(),
                    accent = MaterialTheme.colorScheme.primary
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Storefront,
                    label = "Продукти",
                    value = state.productsCount.toString(),
                    accent = MaterialTheme.colorScheme.tertiary
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Inventory2,
                    label = "Склади",
                    value = state.storagesCount.toString(),
                    accent = MaterialTheme.colorScheme.secondary
                )
            }
        }

        item { SectionTitle("Сповіщення про відхилення") }
        if (state.activeAlerts.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = Ok)
                        Spacer(Modifier.size(8.dp))
                        Text("Усі показники в нормі", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(state.activeAlerts) { alert ->
                AlertCard(alert)
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.outline)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun AlertCard(alert: com.productsave.mobile.notifications.AlertSummary) {
    val color = when (alert.severity) {
        com.productsave.mobile.notifications.AlertSeverity.WARNING -> Warning
        com.productsave.mobile.notifications.AlertSeverity.CRITICAL -> Danger
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = color)
            Spacer(Modifier.size(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(alert.title, style = MaterialTheme.typography.titleMedium, color = color)
                Spacer(Modifier.height(2.dp))
                Text(alert.detail, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
