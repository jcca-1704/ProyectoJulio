package com.example.proyectojulio.incidents.entities

enum class IncidentCategory(val apiValue: String) {
    POTHOLE("POTHOLE"),
    WATER_LEAK("WATER_LEAK"),
    STREET_LIGHT("STREET_LIGHT"),
    WASTE("WASTE"),
    FALLEN_TREE("FALLEN_TREE"),
    TRAFFIC_SIGNAL("TRAFFIC_SIGNAL");

    companion object {
        fun fromApi(value: String?): IncidentCategory =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: POTHOLE
    }
}

enum class IncidentStatus(val apiValue: String) {
    REPORTED("REPORTED"),
    IN_PROGRESS("IN_PROGRESS"),
    RESOLVED("RESOLVED");

    fun next(): IncidentStatus = when (this) {
        REPORTED -> IN_PROGRESS
        IN_PROGRESS -> RESOLVED
        RESOLVED -> REPORTED
    }

    companion object {
        fun fromApi(value: String?): IncidentStatus =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: REPORTED
    }
}

enum class IncidentSeverity(val apiValue: String) {
    LOW("LOW"),
    MEDIUM("MEDIUM"),
    HIGH("HIGH"),
    CRITICAL("CRITICAL");

    companion object {
        fun fromApi(value: String?): IncidentSeverity =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

data class Incident(
    val id: String,
    val title: String,
    val description: String,
    val category: IncidentCategory,
    val status: IncidentStatus,
    val severity: IncidentSeverity,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val reporterName: String,
    val upvotes: Int,
    val createdAt: String,
    val pendingSync: Boolean = false
)
