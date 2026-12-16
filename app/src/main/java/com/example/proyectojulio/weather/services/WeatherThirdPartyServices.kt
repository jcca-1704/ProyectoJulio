package com.example.proyectojulio.weather.services

import com.example.proyectojulio.weather.entities.NominatimReverseDto
import com.example.proyectojulio.weather.entities.OpenMeteoResponseDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

/**
 * 3rd Party API #1: Open-Meteo (clima en tiempo real sin llave de pago).
 */
interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code"
    ): OpenMeteoResponseDto
}

/**
 * 3rd Party API #2: OpenStreetMap Nominatim (geocodificación inversa de coordenadas a dirección).
 */
interface NominatimGeocodingService {
    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "json",
        @Header("User-Agent") userAgent: String = "CiudadActivaAndroid/1.0"
    ): NominatimReverseDto
}
