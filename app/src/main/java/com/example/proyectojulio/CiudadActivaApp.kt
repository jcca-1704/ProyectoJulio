package com.example.proyectojulio

import android.app.Application
import com.example.proyectojulio.civicguides.repositories.CivicGuidesRepository
import com.example.proyectojulio.core.database.CiudadActivaDatabase
import com.example.proyectojulio.core.network.NetworkModule
import com.example.proyectojulio.incidents.repositories.IncidentRepository
import com.example.proyectojulio.incidents.repositories.OfflineFirstIncidentRepository
import com.example.proyectojulio.weather.repositories.WeatherAndLocationRepository

class AppContainer(application: Application) {
    val database: CiudadActivaDatabase = CiudadActivaDatabase.getInstance(application)
    val networkModule: NetworkModule = NetworkModule(application)

    val incidentRepository: IncidentRepository = OfflineFirstIncidentRepository(
        incidentDao = database.incidentDao(),
        networkModule = networkModule
    )

    val weatherAndLocationRepository: WeatherAndLocationRepository = WeatherAndLocationRepository(
        openMeteoService = networkModule.openMeteoService,
        nominatimService = networkModule.nominatimService,
        weatherDao = database.weatherDao()
    )

    val civicGuidesRepository: CivicGuidesRepository = CivicGuidesRepository(
        youTubeOEmbedService = networkModule.youTubeOEmbedService
    )
}

class CiudadActivaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
