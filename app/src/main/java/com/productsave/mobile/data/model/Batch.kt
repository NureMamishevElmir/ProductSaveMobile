package com.productsave.mobile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class BatchStatus(val code: Int, val display: String) {
    None(0, "Без статусу"),
    Arrived(1, "Прийнята"),
    Departed(2, "Відвантажена");

    companion object {
        fun fromCode(code: Int): BatchStatus = values().firstOrNull { it.code == code } ?: None
    }
}

enum class ProductStatus(val code: Int, val display: String) {
    None(0, "Без статусу"),
    Fresh(1, "Свіжий"),
    Spoiled(2, "Зіпсований"),
    Deleted(3, "Видалений");

    companion object {
        fun fromCode(code: Int): ProductStatus = values().firstOrNull { it.code == code } ?: None
    }
}

@Serializable
data class Batch(
    @SerialName("id") val id: String,
    @SerialName("number") val number: Int? = null,
    @SerialName("status") val status: Int = 0,
    @SerialName("arrival") val arrival: String? = null,
    @SerialName("departure") val departure: String? = null,
    @SerialName("expiration") val expiration: String? = null,
    @SerialName("updatedAt") val updatedAt: String? = null,
    @SerialName("productStatus") val productStatus: Int = 0,
    @SerialName("productId") val productId: String,
    @SerialName("storageId") val storageId: String,
    @SerialName("product") val product: Product? = null
) {
    val statusEnum: BatchStatus get() = BatchStatus.fromCode(status)
    val productStatusEnum: ProductStatus get() = ProductStatus.fromCode(productStatus)
}

@Serializable
data class BatchCreateRequest(
    @SerialName("productId") val productId: String,
    @SerialName("storageId") val storageId: String,
    @SerialName("arrival") val arrival: String,
    @SerialName("number") val number: Int? = null,
    @SerialName("status") val status: Int = 1,
    @SerialName("productStatus") val productStatus: Int = 1
)

@Serializable
data class BatchUpdateRequest(
    @SerialName("productId") val productId: String,
    @SerialName("storageId") val storageId: String,
    @SerialName("status") val status: Int,
    @SerialName("productStatus") val productStatus: Int,
    @SerialName("number") val number: Int? = null,
    @SerialName("arrival") val arrival: String? = null,
    @SerialName("departure") val departure: String? = null,
    @SerialName("expiration") val expiration: String? = null,
    @SerialName("updatedAt") val updatedAt: String
)
