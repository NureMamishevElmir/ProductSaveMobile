package com.productsave.mobile.data.api

import com.productsave.mobile.data.model.AuthResponse
import com.productsave.mobile.data.model.Batch
import com.productsave.mobile.data.model.BatchCreateRequest
import com.productsave.mobile.data.model.BatchUpdateRequest
import com.productsave.mobile.data.model.ChangePasswordRequest
import com.productsave.mobile.data.model.LoginRequest
import com.productsave.mobile.data.model.Measurement
import com.productsave.mobile.data.model.Product
import com.productsave.mobile.data.model.ProductRequest
import com.productsave.mobile.data.model.Sensor
import com.productsave.mobile.data.model.SensorRequest
import com.productsave.mobile.data.model.Storage
import com.productsave.mobile.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("api/auth/Login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/ChangePassword")
    suspend fun changePassword(@Body body: ChangePasswordRequest): Response<Unit>

    @GET("api/Measurements")
    suspend fun getMeasurements(): List<Measurement>

    @GET("api/Sensors")
    suspend fun getSensors(): List<Sensor>

    @GET("api/Sensors/{id}")
    suspend fun getSensor(@Path("id") id: String): Sensor

    @POST("api/Sensors")
    suspend fun createSensor(@Body body: SensorRequest): Sensor

    @GET("api/Products")
    suspend fun getProducts(): List<Product>

    @GET("api/Products/{id}")
    suspend fun getProduct(@Path("id") id: String): Product

    @POST("api/Products")
    suspend fun createProduct(@Body body: ProductRequest): Product

    @PUT("api/Products/{id}")
    suspend fun updateProduct(@Path("id") id: String, @Body body: ProductRequest): Response<Unit>

    @GET("api/Batches")
    suspend fun getBatches(): List<Batch>

    @GET("api/Batches/{id}")
    suspend fun getBatch(@Path("id") id: String): Batch

    @POST("api/Batches")
    suspend fun createBatch(@Body body: BatchCreateRequest): Batch

    @PUT("api/Batches/{id}")
    suspend fun updateBatch(@Path("id") id: String, @Body body: BatchUpdateRequest): Response<Unit>

    @DELETE("api/Batches/{id}")
    suspend fun deleteBatch(@Path("id") id: String): Response<Unit>

    @GET("api/Storages")
    suspend fun getStorages(): List<Storage>

    @GET("api/Users/{id}")
    suspend fun getUser(@Path("id") id: String): User
}
