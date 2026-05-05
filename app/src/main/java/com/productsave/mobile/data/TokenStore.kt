package com.productsave.mobile.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import android.util.Base64

data class JwtPayload(
    val userId: String?,
    val role: String?,
    val storageId: String?,
    val expiresAt: Long?
)

class TokenStore(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        context,
        FILE_NAME,
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val _token = MutableStateFlow(prefs.getString(KEY_TOKEN, null))
    val token: StateFlow<String?> = _token.asStateFlow()

    fun save(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
        _token.value = token
    }

    fun clear() {
        prefs.edit().remove(KEY_TOKEN).apply()
        _token.value = null
    }

    fun current(): String? = _token.value

    fun decode(): JwtPayload? {
        val raw = current() ?: return null
        val parts = raw.split('.')
        if (parts.size < 2) return null
        return runCatching {
            val padded = padBase64(parts[1])
            val json = JSONObject(String(Base64.decode(padded, Base64.URL_SAFE or Base64.NO_WRAP)))
            JwtPayload(
                userId = json.optString("sub").ifBlank { json.optString("nameid").ifBlank { null } },
                role = json.optString("role").ifBlank { null },
                storageId = json.optString("storageId").ifBlank { null },
                expiresAt = json.optLong("exp", 0L).takeIf { it > 0 }
            )
        }.getOrNull()
    }

    private fun padBase64(input: String): String {
        val rem = input.length % 4
        return if (rem == 0) input else input + "=".repeat(4 - rem)
    }

    companion object {
        private const val FILE_NAME = "productsave_secure_prefs"
        private const val KEY_TOKEN = "access_token"
    }
}
