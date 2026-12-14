package com.example

import android.net.Uri
import android.util.Log

object ProxyParser {

    private val PROXY_REGEX = Regex("""(tg://proxy\?[^\s"'<>]+|(?:https?://)?(?:t\.me|telegram\.me)/proxy\?[^\s"'<>]+)""", RegexOption.IGNORE_CASE)

    fun analyzeSecret(rawSecret: String): Pair<SecretType, String> {
        val clean = rawSecret.trim().lowercase()
        val isHex = clean.length >= 32 && clean.all { it in '0'..'9' || it in 'a'..'f' }
        if (isHex) {
            if (clean.startsWith("ee") && clean.length > 34) {
                val domHex = clean.substring(34)
                val sb = StringBuilder()
                var i = 0
                while (i + 1 < domHex.length) {
                    val b = domHex.substring(i, i + 2).toIntOrNull(16) ?: break
                    if (b in 32..126) sb.append(b.toChar())
                    i += 2
                }
                return SecretType.FAKE_TLS to sb.toString().trim().take(40)
            }
            if (clean.startsWith("dd") && clean.length == 34) return SecretType.DD to ""
        } else if (clean.length > 24 && (clean.startsWith("7") || clean.contains("-") || clean.contains("_"))) {
            return SecretType.FAKE_TLS to "TLS"
        }
        return SecretType.STANDARD to ""
    }

    fun parse(rawText: String, isVerified: Boolean = false, sourceName: String = ""): List<ProxyItem> {
        val proxies = mutableListOf<ProxyItem>()
        var idCounter = 1
        fun addFromMatch(rawMatch: String, contextLine: String) {
            var rawLink = rawMatch.trim().trimEnd('.', ',', ')')
            if (rawLink.startsWith("t.me/", true) || rawLink.startsWith("telegram.me/", true)) rawLink = "https://$rawLink"
            val isForDownload = contextLine.contains("⭐") || contextLine.contains("★") || contextLine.contains("✨")
            val isRussian = contextLine.contains("#ru", true) || contextLine.contains("#rus", true) ||
                contextLine.contains("#russia", true) || contextLine.contains("🇷🇺") || contextLine.contains("روسی")
            try {
                val uri = Uri.parse(rawLink)
                val server = uri.getQueryParameter("server")?.trim() ?: ""
                val port = uri.getQueryParameter("port")?.trim()?.toIntOrNull() ?: return
                val secret = uri.getQueryParameter("secret")?.trim() ?: ""
                if (server.isNotEmpty() && port in 1..65535) {
                    val (secType, domain) = analyzeSecret(secret)
                    proxies.add(
                        ProxyItem(
                            id = idCounter++, server = server, port = port, secret = secret, link = rawLink,
                            isForDownload = isForDownload, isRussian = isRussian, secretType = secType,
                            coverDomain = domain, isVerified = isVerified, sourceName = sourceName
                        )
                    )
                }
            } catch (e: Exception) { Log.e("ProxyParser", "Parse error: $rawLink", e) }
        }
        for (line in rawText.lines()) {
            val t = line.trim(); if (t.isEmpty()) continue
            PROXY_REGEX.findAll(t).forEach { m -> addFromMatch(m.value, t) }
        }
        return proxies.distinctBy { "${it.server}:${it.port}" }
    }
}
