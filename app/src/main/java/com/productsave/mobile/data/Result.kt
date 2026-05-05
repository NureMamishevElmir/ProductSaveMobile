package com.productsave.mobile.data

import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>
    data class Failure(val message: String, val httpCode: Int? = null) : ApiResult<Nothing>
}

suspend inline fun <T> apiCall(block: () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: HttpException) {
    val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
    ApiResult.Failure(
        message = body?.takeIf { it.isNotBlank() } ?: e.message(),
        httpCode = e.code()
    )
} catch (e: IOException) {
    ApiResult.Failure("Немає з'єднання з сервером")
} catch (e: Exception) {
    ApiResult.Failure(e.localizedMessage ?: "Невідома помилка")
}
