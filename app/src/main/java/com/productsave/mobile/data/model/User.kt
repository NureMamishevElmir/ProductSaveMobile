package com.productsave.mobile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class UserRole(val code: Int, val display: String) {
    Worker(0, "Працівник"),
    Manager(1, "Менеджер"),
    Admin(2, "Адміністратор");

    companion object {
        fun fromCode(code: Int): UserRole = values().firstOrNull { it.code == code } ?: Worker
    }
}

@Serializable
data class User(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("surname") val surname: String,
    @SerialName("phone") val phone: String,
    @SerialName("role") val role: Int,
    @SerialName("storageId") val storageId: String? = null,
    @SerialName("createdAt") val createdAt: String? = null
) {
    val roleEnum: UserRole get() = UserRole.fromCode(role)
}
