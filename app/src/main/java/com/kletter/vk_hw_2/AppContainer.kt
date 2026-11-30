package com.kletter.vk_hw_2

import kotlin.jvm.java
import android.content.Context
import com.kletter.vk_hw_2.data.GifRepository
import com.kletter.vk_hw_2.data.GiphyApi
import com.kletter.vk_hw_2.notification.NotificationHelper
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File

class AppContainer(context: Context) {

    private val resources = context.resources

    private val json = Json { ignoreUnknownKeys = true }

    private val cacheSizeBytes =
        resources.getInteger(R.integer.http_cache_size_mb) * BYTES_IN_MB
    private val cacheMaxAgeSeconds =
        resources.getInteger(R.integer.http_cache_max_age_seconds)

    private val okHttpClient = OkHttpClient.Builder()
        .cache(Cache(File(context.cacheDir, context.getString(R.string.http_cache_dir)), cacheSizeBytes))
        .addNetworkInterceptor { chain ->
            val response = chain.proceed(chain.request())
            if (response.isSuccessful) {
                response.newBuilder()
                    .removeHeader("Pragma")
                    .header("Cache-Control", "public, max-age=$cacheMaxAgeSeconds")
                    .build()
            } else {
                response
            }
        }
        .build()

    private val api: GiphyApi = Retrofit.Builder()
        .baseUrl(BuildConfig.GIPHY_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(GiphyApi::class.java)

    val pageSize: Int = resources.getInteger(R.integer.page_size)
    val repository = GifRepository(api, BuildConfig.GIPHY_API_KEY)
    val notificationHelper = NotificationHelper(context.applicationContext)

    private companion object {
        const val BYTES_IN_MB = 1024L * 1024L
    }
}