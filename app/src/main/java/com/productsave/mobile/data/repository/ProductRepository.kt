package com.productsave.mobile.data.repository

import com.productsave.mobile.data.ApiResult
import com.productsave.mobile.data.api.ApiService
import com.productsave.mobile.data.apiCall
import com.productsave.mobile.data.model.Product

class ProductRepository(private val api: ApiService) {

    suspend fun list(): ApiResult<List<Product>> = apiCall { api.getProducts() }
    suspend fun get(id: String): ApiResult<Product> = apiCall { api.getProduct(id) }
}
