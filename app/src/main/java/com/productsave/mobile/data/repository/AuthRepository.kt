package com.productsave.mobile.data.repository

import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.TokenStore
import com.productsave.mobile.data.api.ApiService
import com.productsave.mobile.data.apiCall
import com.productsave.mobile.data.model.ChangePasswordRequest
import com.productsave.mobile.data.model.LoginRequest

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    suspend fun login(phone: String, password: String): ApiResult<Unit> {
        val result = apiCall { api.login(LoginRequest(phone.trim(), password)) }
        return when (result) {
            is ApiResult.Success -> {
                tokenStore.save(result.value.accessToken)
                ApiResult.Success(Unit)
            }
            is ApiResult.Failure -> result
        }
    }

    suspend fun changePassword(old: String, new: String): ApiResult<Unit> = apiCall {
        val resp = api.changePassword(ChangePasswordRequest(old, new))
        if (!resp.isSuccessful) {
            throw retrofit2.HttpException(resp)
        }
    }

    fun logout() = tokenStore.clear()
}
