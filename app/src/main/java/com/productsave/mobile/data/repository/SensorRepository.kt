package com.productsave.mobile.data.repository

import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.api.ApiService
import com.productsave.mobile.data.apiCall
import com.productsave.mobile.data.model.Sensor

class SensorRepository(private val api: ApiService) {

    suspend fun list(): ApiResult<List<Sensor>> = apiCall { api.getSensors() }
    suspend fun get(id: String): ApiResult<Sensor> = apiCall { api.getSensor(id) }
}
