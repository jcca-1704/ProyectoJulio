package com.example.proyectojulio.incidents.repositories

import com.example.proyectojulio.incidents.entities.ApiHealthDto
import com.example.proyectojulio.incidents.entities.Incident
import com.example.proyectojulio.incidents.entities.IncidentCategory
import com.example.proyectojulio.incidents.entities.IncidentSeverity
import com.example.proyectojulio.incidents.entities.IncidentStatus
import com.example.proyectojulio.incidents.entities.QueueEvent
import kotlinx.coroutines.flow.Flow

data class SyncResult(
    val isOnline: Boolean,
    val syncedPendingCount: Int,
    val message: String? = null
)

interface IncidentRepository {
    fun observeIncidents(): Flow<List<Incident>>
    fun observeIncident(id: String): Flow<Incident?>
    suspend fun ensureSeededAndRefresh(): SyncResult
    suspend fun syncWithCloud(): SyncResult
    suspend fun createIncident(
        title: String,
        description: String,
        category: IncidentCategory,
        severity: IncidentSeverity,
        address: String,
        latitude: Double,
        longitude: Double,
        reporterName: String
    ): Result<Incident>

    suspend fun advanceStatus(id: String, newStatus: IncidentStatus): Result<Incident>
    suspend fun upvoteIncident(id: String): Result<Incident>
    suspend fun deleteIncident(id: String): Result<Unit>
    suspend fun fetchQueueEvents(): Result<List<QueueEvent>>
    suspend fun checkCloudHealth(): Result<ApiHealthDto>
}
