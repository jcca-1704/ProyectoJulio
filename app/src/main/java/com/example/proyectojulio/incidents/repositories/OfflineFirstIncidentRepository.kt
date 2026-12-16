package com.example.proyectojulio.incidents.repositories

import com.example.proyectojulio.core.network.NetworkModule
import com.example.proyectojulio.incidents.entities.ApiHealthDto
import com.example.proyectojulio.incidents.entities.CreateIncidentRequest
import com.example.proyectojulio.incidents.entities.Incident
import com.example.proyectojulio.incidents.entities.IncidentCategory
import com.example.proyectojulio.incidents.entities.IncidentLocalEntity
import com.example.proyectojulio.incidents.entities.IncidentSeverity
import com.example.proyectojulio.incidents.entities.IncidentStatus
import com.example.proyectojulio.incidents.entities.QueueEvent
import com.example.proyectojulio.incidents.entities.UpdateStatusRequest
import com.example.proyectojulio.incidents.entities.toDomain
import com.example.proyectojulio.incidents.entities.toLocalEntity
import com.example.proyectojulio.incidents.services.IncidentDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.UUID

/**
 * Repositorio Offline-First:
 * - Room es la única fuente de verdad observable para la UI (soporte offline inmediato).
 * - Todas las operaciones intentan sincronizarse con la API REST en la nube (MongoDB + RabbitMQ).
 * - Si no hay conexión al servidor, los cambios se guardan localmente en Room con bandera pendingSync.
 */
class OfflineFirstIncidentRepository(
    private val incidentDao: IncidentDao,
    private val networkModule: NetworkModule
) : IncidentRepository {

    override fun observeIncidents(): Flow<List<Incident>> =
        incidentDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeIncident(id: String): Flow<Incident?> =
        incidentDao.observeById(id).map { it?.toDomain() }

    override suspend fun ensureSeededAndRefresh(): SyncResult {
        val syncResult = syncWithCloud()
        if (!syncResult.isOnline && incidentDao.countAll() == 0) {
            incidentDao.upsertAll(defaultOfflineSeedIncidents())
        }
        return syncResult
    }

    override suspend fun syncWithCloud(): SyncResult {
        val api = networkModule.createIncidentApiService()
        var syncedCount = 0
        return try {
            // 1. Subir reportes creados offline primero
            val pendingItems = incidentDao.getPendingSync()
            for (local in pendingItems) {
                val created = api.createIncident(
                    CreateIncidentRequest(
                        title = local.title,
                        description = local.description,
                        category = local.category,
                        severity = local.severity,
                        address = local.address,
                        latitude = local.latitude,
                        longitude = local.longitude,
                        reporterName = local.reporterName
                    )
                )
                incidentDao.deleteById(local.id)
                incidentDao.upsert(created.toLocalEntity())
                syncedCount++
            }

            // 2. Descargar estado fresco desde la nube (MongoDB)
            val remoteIncidents = api.getIncidents()
            incidentDao.clearSynced()
            incidentDao.upsertAll(remoteIncidents.map { it.toLocalEntity() })

            SyncResult(
                isOnline = true,
                syncedPendingCount = syncedCount
            )
        } catch (ex: Exception) {
            SyncResult(
                isOnline = false,
                syncedPendingCount = syncedCount,
                message = ex.localizedMessage ?: "Offline mode"
            )
        }
    }

    override suspend fun createIncident(
        title: String,
        description: String,
        category: IncidentCategory,
        severity: IncidentSeverity,
        address: String,
        latitude: Double,
        longitude: Double,
        reporterName: String
    ): Result<Incident> {
        val api = networkModule.createIncidentApiService()
        return try {
            val createdDto = api.createIncident(
                CreateIncidentRequest(
                    title = title,
                    description = description,
                    category = category.apiValue,
                    severity = severity.apiValue,
                    address = address,
                    latitude = latitude,
                    longitude = longitude,
                    reporterName = reporterName
                )
            )
            val entity = createdDto.toLocalEntity()
            incidentDao.upsert(entity)
            Result.success(entity.toDomain())
        } catch (_: Exception) {
            // Persistencia local offline en Room con bandera pendingSync = true
            val offlineEntity = IncidentLocalEntity(
                id = "offline-${UUID.randomUUID().toString().take(8)}",
                title = title,
                description = description,
                category = category.apiValue,
                status = IncidentStatus.REPORTED.apiValue,
                severity = severity.apiValue,
                address = address,
                latitude = latitude,
                longitude = longitude,
                reporterName = reporterName,
                upvotes = 1,
                createdAt = Instant.now().toString(),
                pendingSync = true
            )
            incidentDao.upsert(offlineEntity)
            Result.success(offlineEntity.toDomain())
        }
    }

    override suspend fun advanceStatus(id: String, newStatus: IncidentStatus): Result<Incident> {
        incidentDao.updateStatus(id, newStatus.apiValue)
        return try {
            val updated = networkModule.createIncidentApiService()
                .updateIncidentStatus(id, UpdateStatusRequest(newStatus.apiValue))
            incidentDao.upsert(updated.toLocalEntity())
            Result.success(updated.toDomain())
        } catch (_: Exception) {
            val local = incidentDao.getById(id)?.toDomain()
            if (local != null) Result.success(local)
            else Result.failure(IllegalStateException("Incident not found"))
        }
    }

    override suspend fun upvoteIncident(id: String): Result<Incident> {
        incidentDao.incrementUpvote(id)
        return try {
            val updated = networkModule.createIncidentApiService().upvoteIncident(id)
            incidentDao.upsert(updated.toLocalEntity())
            Result.success(updated.toDomain())
        } catch (_: Exception) {
            val local = incidentDao.getById(id)?.toDomain()
            if (local != null) Result.success(local)
            else Result.failure(IllegalStateException("Incident not found"))
        }
    }

    override suspend fun deleteIncident(id: String): Result<Unit> {
        incidentDao.deleteById(id)
        return try {
            networkModule.createIncidentApiService().deleteIncident(id)
            Result.success(Unit)
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    override suspend fun fetchQueueEvents(): Result<List<QueueEvent>> {
        return try {
            val events = networkModule.createIncidentApiService().getQueueEvents().map { it.toDomain() }
            Result.success(events)
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    override suspend fun checkCloudHealth(): Result<ApiHealthDto> {
        return try {
            Result.success(networkModule.createIncidentApiService().getHealth())
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    private fun defaultOfflineSeedIncidents(): List<IncidentLocalEntity> = listOf(
        IncidentLocalEntity(
            id = "seed-001",
            title = "Fuga de agua potable en Av. Universidad",
            description = "Tubería rota frente al parque central con desperdicio continuo de agua desde la madrugada.",
            category = IncidentCategory.WATER_LEAK.apiValue,
            status = IncidentStatus.IN_PROGRESS.apiValue,
            severity = IncidentSeverity.HIGH.apiValue,
            address = "Av. Universidad 420, Col. Centro",
            latitude = 20.6597,
            longitude = -103.3496,
            reporterName = "María López",
            upvotes = 24,
            createdAt = "2026-12-15T08:30:00Z",
            pendingSync = false
        ),
        IncidentLocalEntity(
            id = "seed-002",
            title = "Bache profundo en cruce escolar",
            description = "Hundimiento de asfalto que pone en riesgo a ciclistas y transporte escolar.",
            category = IncidentCategory.POTHOLE.apiValue,
            status = IncidentStatus.REPORTED.apiValue,
            severity = IncidentSeverity.CRITICAL.apiValue,
            address = "Calle Hidalgo esq. Juárez",
            latitude = 20.6736,
            longitude = -103.3440,
            reporterName = "Carlos Ramírez",
            upvotes = 37,
            createdAt = "2026-12-14T16:15:00Z",
            pendingSync = false
        ),
        IncidentLocalEntity(
            id = "seed-003",
            title = "Luminaria apagada en corredor peatonal",
            description = "Tres postes consecutivos sin iluminación nocturna cerca de la parada de autobús.",
            category = IncidentCategory.STREET_LIGHT.apiValue,
            status = IncidentStatus.RESOLVED.apiValue,
            severity = IncidentSeverity.MEDIUM.apiValue,
            address = "Blvd. Reforma 1180",
            latitude = 20.6782,
            longitude = -103.3621,
            reporterName = "Ana Torres",
            upvotes = 15,
            createdAt = "2026-12-13T21:05:00Z",
            pendingSync = false
        )
    )
}
