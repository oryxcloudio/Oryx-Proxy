package com.example

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class ProxyRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()
) {
    private val sourceUrls = listOf(
        "https://raw.githubusercontent.com/Iwanian/Sub/main/Proxy-Channel-%2540I_w_a_n_a.txt",
        "https://raw.githubusercontent.com/SoliSpirit/mtproto/master/all_proxies.txt",
        "https://raw.githubusercontent.com/ALIILAPRO/MTProtoProxy/main/mtproto.txt",
        "https://raw.githubusercontent.com/yebekhe/MTProtoCollector/main/proxy/mtproto.txt",
        "https://c-mamad.ir/proxies/proxy.txt"
    )

    suspend fun fetchProxiesRaw(): String = withContext(Dispatchers.IO) {
        val combined = StringBuilder()
        var sourcesUsed = 0
        var lastEx: Exception? = null
        for (url in sourceUrls) {
            try {
                val req = Request.Builder().url(url).header("User-Agent", "OryxProxyAndroid/3.3.3").build()
                val body = client.newCall(req).execute().use { r ->
                    if (!r.isSuccessful) throw IOException("HTTP ${r.code}")
                    r.body?.string() ?: ""
                }
                if (body.isNotBlank() && ProxyParser.parse(body).isNotEmpty()) {
                    if (combined.isNotEmpty()) combined.append("\n")
                    combined.append(body)
                    if (++sourcesUsed >= 2) break // 2 fast live feeds = plenty of proxies, half the bandwidth!
                }
            } catch (e: Exception) { lastEx = e }
        }
        if (sourcesUsed > 0) return@withContext combined.toString()
        throw lastEx ?: IOException("Failed to fetch proxies")
    }
}
