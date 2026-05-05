package com.productsave.mobile.data.repository

import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.api.ApiService
import com.productsave.mobile.data.apiCall
import com.productsave.mobile.data.model.User

class UserRepository(private val api: ApiService) {

    suspend fun get(id: String): ApiResult<User> = apiCall { api.getUser(id) }
}
