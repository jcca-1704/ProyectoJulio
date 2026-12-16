package com.example.proyectojulio.incidents.entities

import com.google.gson.annotations.SerializedName

data class IncidentDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("category") val category: String,
    @SerializedName("status") val status: String,
    @SerializedName("severity") val severity: String,
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("reporterName") val reporterName: String,
    @SerializedName("upvotes") val upvotes: Int,
    @SerializedName("createdAt") val createdAt: String
)

data class CreateIncidentRequest(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("category") val category: String,
    @SerializedName("severity") val severity: String,
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("reporterName") val reporterName: String
)

data class UpdateStatusRequest(
    @SerializedName("status") val status: String
)

data class QueueEventDto(
    @SerializedName("id") val id: String,
    @SerializedName("eventType") val eventType: String,
    @SerializedName("incidentId") val incidentId: String,
    @SerializedName("summary") val summary: String,
    @SerializedName("broker") val broker: String,
    @SerializedName("processedAt") val processedAt: String
)

data class ApiHealthDto(
    @SerializedName("status") val status: String,
    @SerializedName("database") val database: String,
    @SerializedName("broker") val broker: String,
    @SerializedName("timestamp") val timestamp: String
)

fun IncidentDto.toDomain(): Incident = Incident(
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
    pendingSync = false
)

fun QueueEventDto.toDomain(): QueueEvent = QueueEvent(
    id = id,
    eventType = eventType,
    incidentId = incidentId,
    summary = summary,
    broker = broker,
    processedAt = processedAt
)
