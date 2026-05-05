package com.productsave.mobile.ui.screen.batches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.model.Batch
import com.productsave.mobile.data.model.BatchCreateRequest
import com.productsave.mobile.data.model.BatchStatus
import com.productsave.mobile.data.model.BatchUpdateRequest
import com.productsave.mobile.data.model.Product
import com.productsave.mobile.data.model.ProductStatus
import com.productsave.mobile.data.model.Storage
import com.productsave.mobile.data.repository.BatchRepository
import com.productsave.mobile.data.repository.ProductRepository
import com.productsave.mobile.data.repository.StorageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class BatchEditUiState(
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
    val isEdit: Boolean = false,

    val products: List<Product> = emptyList(),
    val storages: List<Storage> = emptyList(),

    val productId: String? = null,
    val storageId: String? = null,
    val number: String = "",
    val arrivalIso: String? = null,
    val expirationIso: String? = null,
    val departureIso: String? = null,
    val status: BatchStatus = BatchStatus.Arrived,
    val productStatus: ProductStatus = ProductStatus.Fresh
)

class BatchEditViewModel(
    private val batches: BatchRepository,
    private val products: ProductRepository,
    private val storages: StorageRepository,
    private val batchId: String?
) : ViewModel() {

    private val _state = MutableStateFlow(BatchEditUiState(isEdit = batchId != null, loading = true))
    val state: StateFlow<BatchEditUiState> = _state.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val productsResult = products.list()
            val storagesResult = storages.list()

            val ps = (productsResult as? ApiResult.Success)?.value ?: emptyList()
            val sg = (storagesResult as? ApiResult.Success)?.value ?: emptyList()

            val current = _state.value.copy(
                products = ps,
                storages = sg,
                productId = ps.firstOrNull()?.id,
                storageId = sg.firstOrNull()?.id,
                arrivalIso = Clock.System.now().toString()
            )
            _state.value = current

            if (batchId != null) {
                when (val r = batches.get(batchId)) {
                    is ApiResult.Success -> applyBatch(r.value)
                    is ApiResult.Failure -> _state.value = _state.value.copy(loading = false, error = r.message)
                }
            } else {
                _state.value = _state.value.copy(loading = false)
            }
        }
    }

    private fun applyBatch(b: Batch) {
        _state.value = _state.value.copy(
            loading = false,
            productId = b.productId,
            storageId = b.storageId,
            number = b.number?.toString() ?: "",
            arrivalIso = b.arrival,
            expirationIso = b.expiration,
            departureIso = b.departure,
            status = b.statusEnum,
            productStatus = b.productStatusEnum
        )
    }

    fun setProduct(id: String) { _state.value = _state.value.copy(productId = id) }
    fun setStorage(id: String) { _state.value = _state.value.copy(storageId = id) }
    fun setNumber(value: String) { _state.value = _state.value.copy(number = value.filter { it.isDigit() }) }
    fun setStatus(status: BatchStatus) { _state.value = _state.value.copy(status = status) }
    fun setProductStatus(status: ProductStatus) { _state.value = _state.value.copy(productStatus = status) }
    fun setArrival(iso: String?) { _state.value = _state.value.copy(arrivalIso = iso) }
    fun setExpiration(iso: String?) { _state.value = _state.value.copy(expirationIso = iso) }
    fun setDeparture(iso: String?) { _state.value = _state.value.copy(departureIso = iso) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        if (s.productId == null || s.storageId == null) {
            _state.value = s.copy(error = "Оберіть продукт та склад"); return
        }
        _state.value = s.copy(saving = true, error = null)
        viewModelScope.launch {
            val arrival = s.arrivalIso ?: Clock.System.now().toString()
            val number = s.number.toIntOrNull()

            val result = if (batchId == null) {
                batches.create(
                    BatchCreateRequest(
                        productId = s.productId!!,
                        storageId = s.storageId!!,
                        arrival = arrival,
                        number = number,
                        status = s.status.code,
                        productStatus = s.productStatus.code
                    )
                ).let { if (it is ApiResult.Success) ApiResult.Success(Unit) else it as ApiResult.Failure }
            } else {
                batches.update(
                    batchId,
                    BatchUpdateRequest(
                        productId = s.productId!!,
                        storageId = s.storageId!!,
                        status = s.status.code,
                        productStatus = s.productStatus.code,
                        number = number,
                        arrival = arrival,
                        expiration = s.expirationIso,
                        departure = s.departureIso,
                        updatedAt = Clock.System.now().toString()
                    )
                )
            }

            when (result) {
                is ApiResult.Success -> _state.value = _state.value.copy(saving = false, saved = true)
                is ApiResult.Failure -> _state.value = _state.value.copy(saving = false, error = result.message)
            }
        }
    }
}

object DateTimeHelpers {
    fun displayDate(iso: String?): String {
        if (iso.isNullOrBlank()) return "Не вказано"
        return runCatching {
            val dt = Instant.parse(iso).toLocalDateTime(TimeZone.currentSystemDefault())
            "%02d.%02d.%04d".format(dt.dayOfMonth, dt.monthNumber, dt.year)
        }.getOrDefault(iso)
    }

    fun fromMillis(millis: Long): String =
        Instant.fromEpochMilliseconds(millis).toString()
}
