package com.productsave.mobile.data.repository

import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.api.ApiService
import com.productsave.mobile.data.apiCall
import com.productsave.mobile.data.model.Measurement

class MeasurementRepository(private val api: ApiService) {

    suspend fun list(): ApiResult<List<Measurement>> = apiCall { api.getMeasurements() }
}
