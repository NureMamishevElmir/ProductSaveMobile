package com.productsave.mobile.ui.screen.batches

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.data.model.BatchStatus
import com.productsave.mobile.data.model.ProductStatus
import com.productsave.mobile.ui.common.LoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchEditScreen(
    container: AppContainer,
    batchId: String?,
    onDone: () -> Unit
) {
    val viewModel = remember {
        BatchEditViewModel(
            container.batchRepository,
            container.productRepository,
            container.storageRepository,
            batchId
        )
    }
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.saved) { if (state.saved) onDone() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEdit) "Редагування партії" else "Нова партія") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (state.loading) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DropdownPicker(
                label = "Продукт",
                items = state.products.map { it.id to it.name },
                selectedId = state.productId,
                onSelect = viewModel::setProduct
            )

            DropdownPicker(
                label = "Склад",
                items = state.storages.map { it.id to it.name },
                selectedId = state.storageId,
                onSelect = viewModel::setStorage
            )

            OutlinedTextField(
                value = state.number,
                onValueChange = viewModel::setNumber,
                label = { Text("Номер партії") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            EnumPicker(
                label = "Статус партії",
                values = BatchStatus.values().toList(),
                selected = state.status,
                display = { it.display },
                onSelect = viewModel::setStatus
            )

            EnumPicker(
                label = "Стан продукції",
                values = ProductStatus.values().toList(),
                selected = state.productStatus,
                display = { it.display },
                onSelect = viewModel::setProductStatus
            )

            DateField(
                label = "Дата прибуття",
                iso = state.arrivalIso,
                onChange = viewModel::setArrival
            )

            DateField(
                label = "Термін придатності",
                iso = state.expirationIso,
                onChange = viewModel::setExpiration
            )

            if (state.isEdit) {
                DateField(
                    label = "Дата відвантаження",
                    iso = state.departureIso,
                    onChange = viewModel::setDeparture
                )
            }

            if (state.error != null) {
                Text(
                    state.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.size(8.dp))

            Button(
                onClick = viewModel::save,
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.saving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(if (state.isEdit) "Зберегти" else "Створити")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownPicker(
    label: String,
    items: List<Pair<String, String>>,
    selectedId: String?,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val text = items.firstOrNull { it.first == selectedId }?.second ?: ""

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = { onSelect(id); expanded = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> EnumPicker(
    label: String,
    values: List<T>,
    selected: T,
    display: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = display(selected),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            values.forEach { v ->
                DropdownMenuItem(
                    text = { Text(display(v)) },
                    onClick = { onSelect(v); expanded = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(
    label: String,
    iso: String?,
    onChange: (String?) -> Unit
) {
    var picking by remember { mutableStateOf(false) }
    val display = DateTimeHelpers.displayDate(iso)

    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        OutlinedTextField(
            value = display,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.size(8.dp))
        OutlinedButton(onClick = { picking = true }) { Text("Обрати") }
    }

    if (picking) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onChange(DateTimeHelpers.fromMillis(it)) }
                    picking = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { picking = false }) { Text("Скасувати") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
