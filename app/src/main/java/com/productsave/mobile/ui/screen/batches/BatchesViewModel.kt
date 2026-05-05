package com.productsave.mobile.ui.screen.batches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.model.Batch
import com.productsave.mobile.data.model.Product
import com.productsave.mobile.data.repository.BatchRepository
import com.productsave.mobile.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BatchesUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val batches: List<Batch> = emptyList(),
    val productsById: Map<String, Product> = emptyMap(),
    val message: String? = null
)

class BatchesViewModel(
    private val batches: BatchRepository,
    private val products: ProductRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BatchesUiState())
    val state: StateFlow<BatchesUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            val b = batches.list()
            val p = products.list()
            if (b is ApiResult.Failure) {
                _state.value = _state.value.copy(loading = false, error = b.message); return@launch
            }
            if (p is ApiResult.Failure) {
                _state.value = _state.value.copy(loading = false, error = p.message); return@launch
            }
            _state.value = _state.value.copy(
                loading = false,
                batches = (b as ApiResult.Success).value.sortedByDescending { it.arrival ?: it.updatedAt ?: "" },
                productsById = (p as ApiResult.Success).value.associateBy { it.id }
            )
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            when (val r = batches.delete(id)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(message = "Партію видалено")
                    refresh()
                }
                is ApiResult.Failure -> _state.value = _state.value.copy(error = r.message)
            }
        }
    }

    fun consumeMessage() { _state.value = _state.value.copy(message = null, error = null) }
}
