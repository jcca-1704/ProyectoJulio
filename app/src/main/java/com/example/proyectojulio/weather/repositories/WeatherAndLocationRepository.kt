package com.example.proyectojulio.weather.repositories

import com.example.proyectojulio.weather.entities.WeatherCacheEntity
import com.example.proyectojulio.weather.entities.WeatherCondition
import com.example.proyectojulio.weather.entities.toDomain
import com.example.proyectojulio.weather.services.NominatimGeocodingService
import com.example.proyectojulio.weather.services.OpenMeteoService
import com.example.proyectojulio.weather.services.WeatherDao

class WeatherAndLocationRepository(
    private val openMeteoService: OpenMeteoService,
    private val nominatimService: NominatimGeocodingService,
    private val weatherDao: WeatherDao
) {
    /**
     * Obtiene clima real desde Open-Meteo (3rd Party API) y lo guarda en Room para soporte offline.
     */
    suspend fun getCityWeather(
        latitude: Double = DEFAULT_LAT,
        longitude: Double = DEFAULT_LON,
        cityLabel: String = DEFAULT_CITY
    ): Result<WeatherCondition> {
        return try {
            val response = openMeteoService.getCurrentWeather(latitude, longitude)
            val current = response.current
                ?: return fallbackToCache("Empty Open-Meteo response")

            val entity = WeatherCacheEntity(
                id = 1,
                cityLabel = cityLabel,
                temperatureCelsius = current.temperature2m ?: 22.0,
                windSpeedKmh = current.windSpeed10m ?: 8.0,
                humidityPercent = current.relativeHumidity2m ?: 50,
                weatherCode = current.weatherCode ?: 0,
                updatedAtEpochMs = System.currentTimeMillis()
            )
            weatherDao.save(entity)
            Result.success(entity.toDomain(isFromCache = false))
        } catch (ex: Exception) {
            fallbackToCache(ex.localizedMessage ?: "Network error")
        }
    }

    /**
     * Convierte coordenadas GPS en una dirección legible usando OpenStreetMap Nominatim (3rd Party API).
     */
    suspend fun reverseGeocode(latitude: Double, longitude: Double): Result<String> {
        return try {
            val dto = nominatimService.reverseGeocode(latitude, longitude)
            val address = dto.displayName?.takeIf { it.isNotBlank() }
                ?: "$latitude, $longitude"
            Result.success(address)
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    private suspend fun fallbackToCache(reason: String): Result<WeatherCondition> {
        val cached = weatherDao.getLatest()
        return if (cached != null) {
            Result.success(cached.toDomain(isFromCache = true))
        } else {
            Result.failure(IllegalStateException(reason))
        }
    }

    companion object {
        const val DEFAULT_LAT = 20.6597
        const val DEFAULT_LON = -103.3496
        const val DEFAULT_CITY = "Guadalajara, MX"
    }
}
