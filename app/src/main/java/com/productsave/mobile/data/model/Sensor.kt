package com.productsave.mobile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class SensorType(val display: String) {
    Temperature("Температура"),
    Humidity("Вологість"),
    Light("Світло")
}

object SensorTypeSerializer {
    fun fromInt(value: Int): SensorType = SensorType.values().getOrElse(value) { SensorType.Temperature }
    fun toInt(value: SensorType): Int = value.ordinal
}

@Serializable
data class Sensor(
    @SerialName("id") val id: String,
    @SerialName("type") val type: Int,
    @SerialName("storageId") val storageId: String,
    @SerialName("lastUpdate") val lastUpdate: String? = null
) {
    val typeEnum: SensorType get() = SensorTypeSerializer.fromInt(type)
}

@Serializable
data class SensorRequest(
    @SerialName("type") val type: Int,
    @SerialName("storageId") val storageId: String
)
