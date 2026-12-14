package com.example

import android.content.Context
import androidx.startup.Initializer
import okhttp3.Cache
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

object AppRuntimeCache {
    @Volatile
    private var sharedClient: OkHttpClient? = null

    fun getHttpClient(context: Context): OkHttpClient {
        return sharedClient ?: synchronized(this) {
            sharedClient ?: OkHttpClient.Builder()
                .cache(Cache(File(context.applicationContext.cacheDir, "http_cache"), 16L * 1024 * 1024))
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(6, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.SECONDS)
                .build().also { sharedClient = it }
        }
    }
}

class AppInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        AppRuntimeCache.getHttpClient(context)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
