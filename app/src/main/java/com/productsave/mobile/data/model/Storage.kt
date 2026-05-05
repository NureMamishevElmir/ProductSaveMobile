package com.productsave.mobile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Storage(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("address") val address: String,
    @SerialName("workers") val workers: Int = 0,
    @SerialName("crearedAt") val createdAt: String? = null
)
