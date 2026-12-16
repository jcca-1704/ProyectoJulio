package com.example.proyectojulio.analytics.entities

import com.example.proyectojulio.incidents.entities.IncidentCategory

data class CityAnalytics(
    val totalIncidents: Int = 0,
    val reportedCount: Int = 0,
    val inProgressCount: Int = 0,
    val resolvedCount: Int = 0,
    val pendingSyncCount: Int = 0,
    val totalUpvotes: Int = 0,
    val categoryBreakdown: Map<IncidentCategory, Int> = emptyMap()
) {
    val resolutionRatePercent: Int
        get() = if (totalIncidents == 0) 0 else (resolvedCount * 100) / totalIncidents
}
