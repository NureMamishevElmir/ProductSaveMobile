package com.productsave.mobile.data

import android.content.Context
import com.productsave.mobile.data.api.ApiClient
import com.productsave.mobile.data.api.ApiService
import com.productsave.mobile.data.repository.AuthRepository
import com.productsave.mobile.data.repository.BatchRepository
import com.productsave.mobile.data.repository.MeasurementRepository
import com.productsave.mobile.data.repository.ProductRepository
import com.productsave.mobile.data.repository.SensorRepository
import com.productsave.mobile.data.repository.StorageRepository
import com.productsave.mobile.data.repository.UserRepository

class AppContainer(context: Context) {

    val tokenStore: TokenStore = TokenStore(context.applicationContext)
    val api: ApiService = ApiClient.create(tokenStore)

    val authRepository: AuthRepository = AuthRepository(api, tokenStore)
    val measurementRepository: MeasurementRepository = MeasurementRepository(api)
    val sensorRepository: SensorRepository = SensorRepository(api)
    val productRepository: ProductRepository = ProductRepository(api)
    val batchRepository: BatchRepository = BatchRepository(api)
    val storageRepository: StorageRepository = StorageRepository(api)
    val userRepository: UserRepository = UserRepository(api)
}
