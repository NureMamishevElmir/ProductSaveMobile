package com.productsave.mobile.data.repository

import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.api.ApiService
import com.productsave.mobile.data.apiCall
import com.productsave.mobile.data.model.Batch
import com.productsave.mobile.data.model.BatchCreateRequest
import com.productsave.mobile.data.model.BatchUpdateRequest
import retrofit2.HttpException

class BatchRepository(private val api: ApiService) {

    suspend fun list(): ApiResult<List<Batch>> = apiCall { api.getBatches() }

    suspend fun get(id: String): ApiResult<Batch> = apiCall { api.getBatch(id) }

    suspend fun create(request: BatchCreateRequest): ApiResult<Batch> =
        apiCall { api.createBatch(request) }

    suspend fun update(id: String, request: BatchUpdateRequest): ApiResult<Unit> = apiCall {
        val resp = api.updateBatch(id, request)
        if (!resp.isSuccessful) throw HttpException(resp)
    }

    suspend fun delete(id: String): ApiResult<Unit> = apiCall {
        val resp = api.deleteBatch(id)
        if (!resp.isSuccessful) throw HttpException(resp)
    }
}
