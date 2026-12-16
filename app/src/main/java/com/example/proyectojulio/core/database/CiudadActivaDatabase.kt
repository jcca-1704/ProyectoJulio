package com.example.proyectojulio.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.proyectojulio.incidents.entities.IncidentLocalEntity
import com.example.proyectojulio.incidents.services.IncidentDao
import com.example.proyectojulio.weather.entities.WeatherCacheEntity
import com.example.proyectojulio.weather.services.WeatherDao

@Database(
    entities = [
        IncidentLocalEntity::class,
        WeatherCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CiudadActivaDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao
    abstract fun weatherDao(): WeatherDao

    companion object {
        @Volatile
        private var INSTANCE: CiudadActivaDatabase? = null

        fun getInstance(context: Context): CiudadActivaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CiudadActivaDatabase::class.java,
                    "ciudad_activa_room.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
