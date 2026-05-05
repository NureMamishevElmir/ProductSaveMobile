package com.productsave.mobile.ui.screen.sensors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.data.model.Sensor
import com.productsave.mobile.data.model.Storage
import com.productsave.mobile.data.repository.SensorRepository
import com.productsave.mobile.data.repository.StorageRepository
import com.productsave.mobile.ui.common.EmptyState
import com.productsave.mobile.ui.common.ErrorState
import com.productsave.mobile.ui.common.Formatters
import com.productsave.mobile.ui.common.LoadingState
import com.productsave.mobile.ui.common.ScreenScaffold
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private data class SensorsUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val sensors: List<Sensor> = emptyList(),
    val storagesById: Map<String, Storage> = emptyMap()
)

private class SensorsViewModel(
    private val sensors: SensorRepository,
    private val storages: StorageRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SensorsUiState())
    val state: StateFlow<SensorsUiState> = _state.asStateFlow()
    init { refresh() }
    fun refresh() {
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            val sensorsResult = sensors.list()
            val storagesResult = storages.list()

            if (sensorsResult is ApiResult.Failure) {
                _state.value = _state.value.copy(loading = false, error = sensorsResult.message)
                return@launch
            }

            val storageMap = (storagesResult as? ApiResult.Success)?.value
                ?.associateBy { it.id }
                ?: emptyMap()

            _state.value = _state.value.copy(
                loading = false,
                sensors = (sensorsResult as ApiResult.Success).value,
                storagesById = storageMap
            )
        }
    }
}

@Composable
fun SensorsScreen(container: AppContainer) {
    val viewModel = remember {
        SensorsViewModel(container.sensorRepository, container.storageRepository)
    }
    val state by viewModel.state.collectAsState()

    ScreenScaffold(
        title = "Сенсори",
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Оновити")
            }
        }
    ) { padding ->
        when {
            state.loading && state.sensors.isEmpty() -> LoadingState(Modifier.padding(padding))
            state.error != null && state.sensors.isEmpty() -> ErrorState(state.error ?: "", Modifier.padding(padding))
            state.sensors.isEmpty() -> EmptyState("Сенсори відсутні", modifier = Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.sensors) { s ->
                    SensorCard(s, state.storagesById[s.storageId]?.name)
                }
            }
        }
    }
}

@Composable
private fun SensorCard(s: Sensor, storageName: String?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Тип: ${s.typeEnum.display}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.size(4.dp))
            Text(
                "Склад: ${storageName ?: "#${s.storageId.take(8)}"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                "Останнє оновлення: ${Formatters.timestamp(s.lastUpdate)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
