package com.productsave.mobile.ui.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val phone: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class LoginViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onPhoneChange(value: String) {
        _state.value = _state.value.copy(phone = value, error = null)
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(password = value, error = null)
    }

    fun submit() {
        val current = _state.value
        if (current.phone.isBlank() || current.password.isBlank()) {
            _state.value = current.copy(error = "Введіть телефон та пароль")
            return
        }
        if (current.loading) return

        _state.value = current.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val result = auth.login(current.phone, current.password)) {
                is ApiResult.Success -> _state.value = _state.value.copy(loading = false, success = true)
                is ApiResult.Failure -> _state.value = _state.value.copy(
                    loading = false,
                    error = result.message.ifBlank { "Не вдалося увійти" }
                )
            }
        }
    }
}
