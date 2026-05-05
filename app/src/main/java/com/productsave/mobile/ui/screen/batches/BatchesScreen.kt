package com.productsave.mobile.ui.screen.batches

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.data.model.Batch
import com.productsave.mobile.data.model.Product
import com.productsave.mobile.ui.common.EmptyState
import com.productsave.mobile.ui.common.ErrorState
import com.productsave.mobile.ui.common.Formatters
import com.productsave.mobile.ui.common.LoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchesScreen(
    container: AppContainer,
    onCreate: () -> Unit,
    onEdit: (String) -> Unit
) {
    val viewModel = remember {
        BatchesViewModel(container.batchRepository, container.productRepository)
    }
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message, state.error) {
        val msg = state.message ?: state.error
        if (msg != null) {
            snackbar.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Партії") },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Оновити")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreate) {
                Icon(Icons.Outlined.Add, contentDescription = "Нова партія")
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        when {
            state.loading && state.batches.isEmpty() -> LoadingState(Modifier.padding(padding))
            state.error != null && state.batches.isEmpty() -> ErrorState(state.error ?: "", Modifier.padding(padding))
            state.batches.isEmpty() -> EmptyState(
                "Партій ще немає",
                "Додайте першу партію через кнопку «+»",
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.batches) { b ->
                    BatchCard(
                        batch = b,
                        product = state.productsById[b.productId],
                        onEdit = { onEdit(b.id) },
                        onDelete = { viewModel.delete(b.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BatchCard(
    batch: Batch,
    product: Product?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onEdit() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        product?.name ?: "Партія №${batch.number ?: "—"}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.size(2.dp))
                    Text(
                        "№ ${batch.number ?: "—"} • ${batch.statusEnum.display} • ${batch.productStatusEnum.display}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Редагувати")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Видалити", tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.size(8.dp))
            Text("Прийнято: ${Formatters.timestamp(batch.arrival)}", style = MaterialTheme.typography.bodyMedium)
            if (!batch.expiration.isNullOrBlank()) {
                Text("Термін: ${Formatters.date(batch.expiration)}", style = MaterialTheme.typography.bodyMedium)
            }
            if (!batch.departure.isNullOrBlank()) {
                Text("Відвантажено: ${Formatters.timestamp(batch.departure)}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
