package com.productsave.mobile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Measurement(
    @SerialName("id") val id: String,
    @SerialName("timestamp") val timestamp: String,
    @SerialName("createdAt") val createdAt: String? = null,
    @SerialName("temperature") val temperature: Double? = null,
    @SerialName("humidity") val humidity: Double? = null,
    @SerialName("light") val light: Boolean? = null,
    @SerialName("sensorId") val sensorId: String
)

@Serializable
data class MeasurementRequest(
    @SerialName("sensorId") val sensorId: String,
    @SerialName("temperature") val temperature: Double? = null,
    @SerialName("humidity") val humidity: Double? = null,
    @SerialName("light") val light: Boolean? = null,
    @SerialName("timestamp") val timestamp: String? = null
)
