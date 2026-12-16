package com.example.proyectojulio

import com.example.proyectojulio.analytics.entities.CityAnalytics
import com.example.proyectojulio.incidents.entities.IncidentCategory
import com.example.proyectojulio.incidents.entities.IncidentDto
import com.example.proyectojulio.incidents.entities.IncidentSeverity
import com.example.proyectojulio.incidents.entities.IncidentStatus
import com.example.proyectojulio.incidents.entities.toDomain
import com.example.proyectojulio.incidents.entities.toLocalEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class IncidentsDomainTest {

    @Test
    fun statusProgressionCyclesCorrectly() {
        assertEquals(IncidentStatus.IN_PROGRESS, IncidentStatus.REPORTED.next())
        assertEquals(IncidentStatus.RESOLVED, IncidentStatus.IN_PROGRESS.next())
        assertEquals(IncidentStatus.REPORTED, IncidentStatus.RESOLVED.next())
    }

    @Test
    fun dtoMapsToDomainAndLocalEntityCleanly() {
        val dto = IncidentDto(
            id = "inc-101",
            title = "Fuga en calle Juárez",
            description = "Agua saliendo del registro principal",
            category = "WATER_LEAK",
            status = "IN_PROGRESS",
            severity = "HIGH",
            address = "Calle Juárez 123",
            latitude = 20.66,
            longitude = -103.35,
            reporterName = "Laura",
            upvotes = 9,
            createdAt = "2026-12-15T10:00:00Z"
        )

        val domain = dto.toDomain()
        val local = dto.toLocalEntity()

        assertEquals(IncidentCategory.WATER_LEAK, domain.category)
        assertEquals(IncidentStatus.IN_PROGRESS, domain.status)
        assertEquals(IncidentSeverity.HIGH, domain.severity)
        assertFalse(domain.pendingSync)
        assertEquals(domain.id, local.id)
        assertEquals(domain.upvotes, local.upvotes)
    }

    @Test
    fun analyticsResolutionRateHandlesZeroAndValidCounts() {
        assertEquals(0, CityAnalytics(totalIncidents = 0, resolvedCount = 0).resolutionRatePercent)
        assertEquals(50, CityAnalytics(totalIncidents = 4, resolvedCount = 2).resolutionRatePercent)
    }
}
