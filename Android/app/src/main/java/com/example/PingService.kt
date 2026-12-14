package com.example

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.SecureRandom

object PingService {
    private val random = SecureRandom()

    suspend fun ping(
        server: String,
        port: Int,
        timeoutMs: Int = 2200,
        realMtprotoCheck: Boolean = false,
        secretType: SecretType = SecretType.STANDARD
    ): Long = withContext(Dispatchers.IO) {
        var socket: Socket? = null
        try {
            val address = InetAddress.getByName(server)
            socket = Socket().apply { tcpNoDelay = true; soTimeout = 650; keepAlive = false; reuseAddress = true }
            val startTime = System.currentTimeMillis()
            socket.connect(InetSocketAddress(address, port), timeoutMs)
            val latency = (System.currentTimeMillis() - startTime).coerceAtLeast(1L)

            if (realMtprotoCheck) {
                val probe = ByteArray(64).also {
                    random.nextBytes(it)
                    if (secretType == SecretType.FAKE_TLS) {
                        it[0] = 0x16; it[1] = 0x03; it[2] = 0x01; it[3] = 0x00; it[4] = 0x3B
                    } else if (it[0] == 0xEF.toByte()) {
                        it[0] = 0x42
                    }
                }
                socket.getOutputStream().write(probe)
                socket.getOutputStream().flush()
                try {
                    val r = socket.getInputStream().read()
                    if (r == -1 && secretType != SecretType.FAKE_TLS) return@withContext -1L
                } catch (_: java.net.SocketTimeoutException) {}
            }
            latency
        } catch (_: Exception) {
            -1L
        } finally {
            try { socket?.close() } catch (_: Exception) {}
        }
    }
}
