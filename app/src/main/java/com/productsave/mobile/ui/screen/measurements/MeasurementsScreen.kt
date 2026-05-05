package com.productsave.mobile.ui.screen.measurements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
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
import androidx.compose.ui.unit.dp
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.ui.common.EmptyState
import com.productsave.mobile.ui.common.ErrorState
import com.productsave.mobile.ui.common.Formatters
import com.productsave.mobile.ui.common.LoadingState
import com.productsave.mobile.ui.common.ScreenScaffold

@Composable
fun MeasurementsScreen(container: AppContainer) {
    val viewModel = remember {
        MeasurementsViewModel(container.measurementRepository, container.sensorRepository)
    }
    val state by viewModel.state.collectAsState()

    ScreenScaffold(
        title = "Виміри",
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Оновити")
            }
        }
    ) { padding ->
        when {
            state.loading && state.measurements.isEmpty() -> LoadingState(modifier = Modifier.padding(padding))
            state.error != null && state.measurements.isEmpty() -> ErrorState(state.error ?: "", modifier = Modifier.padding(padding))
            state.measurements.isEmpty() -> EmptyState(
                title = "Поки що немає вимірів",
                subtitle = "Запустіть Sensor-модуль, щоб почати приймати дані",
                modifier = Modifier.padding(padding)
            )
            else -> Content(state, padding, viewModel::setFilter)
        }
    }
}

@Composable
private fun Content(
    state: MeasurementsUiState,
    padding: PaddingValues,
    onFilter: (String?) -> Unit
) {
    val sensorIds = state.measurements.map { it.sensorId }.distinct()
    val filtered = state.measurements.filter {
        state.filterSensorId == null || it.sensorId == state.filterSensorId
    }

    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
        if (sensorIds.size > 1) {
            androidx.compose.foundation.lazy.LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AssistChip(
                        onClick = { onFilter(null) },
                        label = { Text("Усі") },
                        colors = if (state.filterSensorId == null)
                            AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        else AssistChipDefaults.assistChipColors()
                    )
                }
                items(sensorIds) { id ->
                    AssistChip(
                        onClick = { onFilter(id) },
                        label = { Text(id.take(8)) },
                        colors = if (state.filterSensorId == id)
                            AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        else AssistChipDefaults.assistChipColors()
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { m ->
                MeasurementCard(m)
            }
        }
    }
}

@Composable
private fun MeasurementCard(m: com.productsave.mobile.data.model.Measurement) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(Formatters.timestamp(m.timestamp), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.size(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.DeviceThermostat, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(6.dp))
                Text(Formatters.temperature(m.temperature), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.size(20.dp))
                Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Spacer(Modifier.size(6.dp))
                Text(Formatters.humidity(m.humidity), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.size(20.dp))
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.size(6.dp))
                Text(Formatters.light(m.light), style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.size(4.dp))
            Text("Сенсор: ${m.sensorId.take(8)}…", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline)
        }
    }
}
