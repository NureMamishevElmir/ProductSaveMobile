package com.productsave.mobile.ui.screen.measurements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.model.Measurement
import com.productsave.mobile.data.model.Sensor
import com.productsave.mobile.data.repository.MeasurementRepository
import com.productsave.mobile.data.repository.SensorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MeasurementsUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val measurements: List<Measurement> = emptyList(),
    val sensorsById: Map<String, Sensor> = emptyMap(),
    val filterSensorId: String? = null
)

class MeasurementsViewModel(
    private val measurements: MeasurementRepository,
    private val sensors: SensorRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MeasurementsUiState())
    val state: StateFlow<MeasurementsUiState> = _state.asStateFlow()

    init { refresh() }

    fun setFilter(sensorId: String?) {
        _state.value = _state.value.copy(filterSensorId = sensorId)
    }

    fun refresh() {
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            val ms = measurements.list()
            val ss = sensors.list()

            if (ms is ApiResult.Failure) {
                _state.value = _state.value.copy(loading = false, error = ms.message)
                return@launch
            }
            if (ss is ApiResult.Failure) {
                _state.value = _state.value.copy(loading = false, error = ss.message)
                return@launch
            }

            val list = (ms as ApiResult.Success).value
                .sortedByDescending { it.timestamp }
            val sensorMap = (ss as ApiResult.Success).value.associateBy { it.id }

            _state.value = _state.value.copy(
                loading = false,
                measurements = list,
                sensorsById = sensorMap
            )
        }
    }
}
