package com.example

import androidx.compose.runtime.Immutable

enum class SecretType { FAKE_TLS, DD, STANDARD }

@Immutable
data class ProxyItem(
    val id: Int,
    val server: String,
    val port: Int,
    val secret: String,
    val link: String,
    val ping: Long = -1,
    val isAlive: Boolean = false,
    val isFavorite: Boolean = false,
    val isScanned: Boolean = false,
    val isForDownload: Boolean = false,
    val isRussian: Boolean = false,
    val secretType: SecretType = SecretType.STANDARD,
    val coverDomain: String = "",
    val countryCode: String = "",
    val countryFlag: String = "",
    val isVerified: Boolean = false,
    val sourceName: String = ""
) {
    val key: String get() = "$server:$port"
    val subnet24: String get() {
        val parts = server.split(".")
        return if (parts.size == 4 && parts.all { it.toIntOrNull() != null }) "${parts[0]}.${parts[1]}.${parts[2]}" else server.lowercase()
    }
}
