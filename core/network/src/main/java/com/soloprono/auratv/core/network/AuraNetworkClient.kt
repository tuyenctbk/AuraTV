package com.soloprono.auratv.core.network

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Shared OkHttp & Moshi provider for Aura TV Hub widgets (Open-Meteo, OpenSky,
 * CoinGecko, Binance, MuffinLabs) and on-demand media asset downloads.
 *
 * Uses a compact 16 MB HTTP metadata cache so repeated widget refreshes stay fast
 * while respecting low-RAM TV sticks.
 */
object AuraNetworkClient {

    val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    @Volatile
    private var sharedClient: OkHttpClient? = null

    fun getOkHttpClient(context: Context? = null): OkHttpClient {
        sharedClient?.let { return it }
        return synchronized(this) {
            sharedClient ?: buildClient(context).also { sharedClient = it }
        }
    }

    private fun buildClient(context: Context?): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)

        if (context != null) {
            val httpCacheDir = File(context.applicationContext.cacheDir, "aura_http_cache")
            builder.cache(Cache(httpCacheDir, 16L * 1024L * 1024L))
        }
        return builder.build()
    }

    fun <T> createRetrofitService(
        baseUrl: String,
        serviceClass: Class<T>,
        context: Context? = null
    ): T {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(getOkHttpClient(context))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(serviceClass)
    }
}
