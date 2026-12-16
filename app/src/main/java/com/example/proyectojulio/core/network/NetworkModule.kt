package com.example.proyectojulio.core.network

import android.content.Context
import android.content.SharedPreferences
import com.example.proyectojulio.BuildConfig
import com.example.proyectojulio.civicguides.services.YouTubeOEmbedService
import com.example.proyectojulio.incidents.services.IncidentApiService
import com.example.proyectojulio.weather.services.NominatimGeocodingService
import com.example.proyectojulio.weather.services.OpenMeteoService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class NetworkModule(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }
        )
        .build()

    fun getCurrentApiBaseUrl(): String {
        val saved = prefs.getString(KEY_API_BASE_URL, null)?.trim()
        val raw = if (!saved.isNullOrBlank()) saved else BuildConfig.API_BASE_URL
        return if (raw.endsWith("/")) raw else "$raw/"
    }

    fun updateApiBaseUrl(newUrl: String): String {
        val cleaned = newUrl.trim().let {
            when {
                it.isBlank() -> BuildConfig.API_BASE_URL
                it.startsWith("http://") || it.startsWith("https://") -> it
                else -> "https://$it"
            }
        }.let { if (it.endsWith("/")) it else "$it/" }
        prefs.edit().putString(KEY_API_BASE_URL, cleaned).apply()
        return cleaned
    }

    fun createIncidentApiService(): IncidentApiService {
        return Retrofit.Builder()
            .baseUrl(getCurrentApiBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IncidentApiService::class.java)
    }

    val openMeteoService: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoService::class.java)
    }

    val nominatimService: NominatimGeocodingService by lazy {
        Retrofit.Builder()
            .baseUrl("https://nominatim.openstreetmap.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NominatimGeocodingService::class.java)
    }

    val youTubeOEmbedService: YouTubeOEmbedService by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.youtube.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(YouTubeOEmbedService::class.java)
    }

    companion object {
        private const val PREFS_NAME = "ciudad_activa_settings"
        private const val KEY_API_BASE_URL = "api_base_url"
    }
}
