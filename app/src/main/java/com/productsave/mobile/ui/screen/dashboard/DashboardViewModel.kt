package com.productsave.mobile.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.repository.MeasurementRepository
import com.productsave.mobile.data.repository.ProductRepository
import com.productsave.mobile.data.repository.SensorRepository
import com.productsave.mobile.data.repository.StorageRepository
import com.productsave.mobile.notifications.AlertEvaluator
import com.productsave.mobile.notifications.AlertSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val sensorsCount: Int = 0,
    val storagesCount: Int = 0,
    val productsCount: Int = 0,
    val measurementsCount: Int = 0,
    val averageTemperature: Double? = null,
    val averageHumidity: Double? = null,
    val activeAlerts: List<AlertSummary> = emptyList()
)

class DashboardViewModel(
    private val measurements: MeasurementRepository,
    private val sensors: SensorRepository,
    private val products: ProductRepository,
    private val storages: StorageRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            val measurementsResult = measurements.list()
            val sensorsResult = sensors.list()
            val productsResult = products.list()
            val storagesResult = storages.list()

            val firstError = listOf(measurementsResult, sensorsResult, productsResult, storagesResult)
                .filterIsInstance<ApiResult.Failure>()
                .firstOrNull()

            if (firstError != null) {
                _state.value = _state.value.copy(loading = false, error = firstError.message)
                return@launch
            }

            val ms = (measurementsResult as ApiResult.Success).value
            val ss = (sensorsResult as ApiResult.Success).value
            val ps = (productsResult as ApiResult.Success).value
            val sg = (storagesResult as ApiResult.Success).value

            val avgT = ms.mapNotNull { it.temperature }.takeIf { it.isNotEmpty() }?.average()
            val avgH = ms.mapNotNull { it.humidity }.takeIf { it.isNotEmpty() }?.average()
            val alerts = AlertEvaluator.evaluate(ms, ss, ps)

            _state.value = DashboardUiState(
                loading = false,
                sensorsCount = ss.size,
                storagesCount = sg.size,
                productsCount = ps.size,
                measurementsCount = ms.size,
                averageTemperature = avgT,
                averageHumidity = avgH,
                activeAlerts = alerts
            )
        }
    }
}
