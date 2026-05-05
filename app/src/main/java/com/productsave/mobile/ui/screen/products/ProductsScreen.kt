package com.productsave.mobile.ui.screen.products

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
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WaterDrop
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.data.model.Product
import com.productsave.mobile.data.repository.ProductRepository
import com.productsave.mobile.ui.common.EmptyState
import com.productsave.mobile.ui.common.ErrorState
import com.productsave.mobile.ui.common.Formatters
import com.productsave.mobile.ui.common.LoadingState
import com.productsave.mobile.ui.common.ScreenScaffold
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private data class ProductsUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val products: List<Product> = emptyList()
)

private class ProductsViewModel(private val repo: ProductRepository) : ViewModel() {
    private val _state = MutableStateFlow(ProductsUiState())
    val state: StateFlow<ProductsUiState> = _state.asStateFlow()
    init { refresh() }
    fun refresh() {
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val r = repo.list()) {
                is ApiResult.Success -> _state.value = _state.value.copy(loading = false, products = r.value.sortedBy { it.name })
                is ApiResult.Failure -> _state.value = _state.value.copy(loading = false, error = r.message)
            }
        }
    }
}

@Composable
fun ProductsScreen(container: AppContainer) {
    val viewModel = remember { ProductsViewModel(container.productRepository) }
    val state by viewModel.state.collectAsState()

    ScreenScaffold(
        title = "Продукти",
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Оновити")
            }
        }
    ) { padding ->
        when {
            state.loading && state.products.isEmpty() -> LoadingState(Modifier.padding(padding))
            state.error != null && state.products.isEmpty() -> ErrorState(state.error ?: "", Modifier.padding(padding))
            state.products.isEmpty() -> EmptyState("Каталог продуктів порожній", modifier = Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.products) { p -> ProductCard(p) }
            }
        }
    }
}

@Composable
private fun ProductCard(p: Product) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(p.name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.size(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.DeviceThermostat, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(4.dp))
                Text("Норма: ${Formatters.temperature(p.temperature)}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.size(16.dp))
                Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Spacer(Modifier.size(4.dp))
                Text("Норма: ${Formatters.humidity(p.humidity)}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
