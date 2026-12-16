package com.example.proyectojulio.weather.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

data class WeatherCondition(
    val cityLabel: String,
    val temperatureCelsius: Double,
    val windSpeedKmh: Double,
    val humidityPercent: Int,
    val weatherCode: Int,
    val updatedAtEpochMs: Long,
    val isFromCache: Boolean = false
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val id: Int = 1,
    val cityLabel: String,
    val temperatureCelsius: Double,
    val windSpeedKmh: Double,
    val humidityPercent: Int,
    val weatherCode: Int,
    val updatedAtEpochMs: Long
)

fun WeatherCacheEntity.toDomain(isFromCache: Boolean): WeatherCondition = WeatherCondition(
    cityLabel = cityLabel,
    temperatureCelsius = temperatureCelsius,
    windSpeedKmh = windSpeedKmh,
    humidityPercent = humidityPercent,
    weatherCode = weatherCode,
    updatedAtEpochMs = updatedAtEpochMs,
    isFromCache = isFromCache
)

data class OpenMeteoResponseDto(
    @SerializedName("current") val current: OpenMeteoCurrentDto?
)

data class OpenMeteoCurrentDto(
    @SerializedName("temperature_2m") val temperature2m: Double?,
    @SerializedName("relative_humidity_2m") val relativeHumidity2m: Int?,
    @SerializedName("wind_speed_10m") val windSpeed10m: Double?,
    @SerializedName("weather_code") val weatherCode: Int?
)

data class NominatimReverseDto(
    @SerializedName("display_name") val displayName: String?
)
