package com.example.proyectojulio.incidents.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class IncidentLocalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val severity: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val reporterName: String,
    val upvotes: Int,
    val createdAt: String,
    val pendingSync: Boolean = false
)

fun IncidentLocalEntity.toDomain(): Incident = Incident(
    id = id,
    title = title,
    description = description,
    category = IncidentCategory.fromApi(category),
    status = IncidentStatus.fromApi(status),
    severity = IncidentSeverity.fromApi(severity),
    address = address,
    latitude = latitude,
    longitude = longitude,
    reporterName = reporterName,
    upvotes = upvotes,
    createdAt = createdAt,
    pendingSync = pendingSync
)

fun Incident.toLocalEntity(): IncidentLocalEntity = IncidentLocalEntity(
    id = id,
    title = title,
    description = description,
    category = category.apiValue,
    status = status.apiValue,
    severity = severity.apiValue,
    address = address,
    latitude = latitude,
    longitude = longitude,
    reporterName = reporterName,
    upvotes = upvotes,
    createdAt = createdAt,
    pendingSync = pendingSync
)

fun IncidentDto.toLocalEntity(): IncidentLocalEntity = IncidentLocalEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    status = status,
    severity = severity,
    address = address,
    latitude = latitude,
    longitude = longitude,
    reporterName = reporterName,
    upvotes = upvotes,
    createdAt = createdAt,
    pendingSync = false
)
