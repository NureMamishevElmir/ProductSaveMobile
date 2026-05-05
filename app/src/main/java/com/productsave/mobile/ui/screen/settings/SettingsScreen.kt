package com.productsave.mobile.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.data.TokenStore
import com.productsave.mobile.data.model.Storage
import com.productsave.mobile.data.model.User
import com.productsave.mobile.data.model.UserRole
import com.productsave.mobile.data.repository.StorageRepository
import com.productsave.mobile.data.repository.UserRepository
import com.productsave.mobile.ui.common.ScreenScaffold
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private data class ProfileUiState(
    val loading: Boolean = false,
    val user: User? = null,
    val storage: Storage? = null
)

private class SettingsViewModel(
    private val tokenStore: TokenStore,
    private val users: UserRepository,
    private val storages: StorageRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        val userId = tokenStore.decode()?.userId ?: return
        _state.value = _state.value.copy(loading = true)
        viewModelScope.launch {
            val u = users.get(userId)
            val s = storages.list()
            val user = (u as? ApiResult.Success)?.value
            val storage = (s as? ApiResult.Success)?.value
                ?.firstOrNull { it.id == user?.storageId }
            _state.value = ProfileUiState(loading = false, user = user, storage = storage)
        }
    }
}

@Composable
fun SettingsScreen(container: AppContainer) {
    val viewModel = remember {
        SettingsViewModel(container.tokenStore, container.userRepository, container.storageRepository)
    }
    val state by viewModel.state.collectAsState()

    val scope = rememberCoroutineScope()
    var oldPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackOk by remember { mutableStateOf(false) }

    ScreenScaffold(title = "Профіль") { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.AccountCircle, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.size(12.dp))
                        Column {
                            Text(
                                "Користувач", style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.outline
                            )
                            val fullName = state.user
                                ?.let { listOf(it.surname, it.name).filter(String::isNotBlank).joinToString(" ") }
                                ?.ifBlank { null }
                            Text(
                                fullName ?: if (state.loading) "Завантаження…" else "—",
                                style = MaterialTheme.typography.titleMedium
                            )
                            val roleText = state.user?.let {
                                UserRole.fromCode(it.role).display
                            } ?: "—"
                            Text("Роль: $roleText", style = MaterialTheme.typography.bodyMedium)
                            state.user?.phone?.takeIf { it.isNotBlank() }?.let {
                                Text("Телефон: $it", style = MaterialTheme.typography.bodyMedium)
                            }
                            val storageText = state.storage?.name
                                ?: state.user?.storageId?.let { "Склад #${it.take(8)}" }
                            if (storageText != null) {
                                Text("Склад: $storageText", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Зміна паролю", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.size(12.dp))
                    OutlinedTextField(
                        value = oldPwd,
                        onValueChange = { oldPwd = it },
                        label = { Text("Старий пароль") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.size(8.dp))
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it },
                        label = { Text("Новий пароль (мін. 8)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (feedback != null) {
                        Spacer(Modifier.size(8.dp))
                        Text(
                            feedback ?: "",
                            color = if (feedbackOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                when (val r = container.authRepository.changePassword(oldPwd, newPwd)) {
                                    is ApiResult.Success -> {
                                        feedback = "Пароль змінено"
                                        feedbackOk = true
                                        oldPwd = ""; newPwd = ""
                                    }
                                    is ApiResult.Failure -> {
                                        feedback = r.message
                                        feedbackOk = false
                                    }
                                }
                            }
                        },
                        enabled = oldPwd.isNotBlank() && newPwd.length >= 8,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Зберегти")
                    }
                }
            }

            OutlinedButton(
                onClick = { container.authRepository.logout() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Logout, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Вийти")
            }
        }
    }
}
