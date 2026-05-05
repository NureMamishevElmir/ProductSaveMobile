package com.productsave.mobile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("temperature") val temperature: Double,
    @SerialName("humidity") val humidity: Double,
    @SerialName("updatedAt") val updatedAt: String? = null
)

@Serializable
data class ProductRequest(
    @SerialName("name") val name: String,
    @SerialName("temperature") val temperature: Double,
    @SerialName("humidity") val humidity: Double
)
