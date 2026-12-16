package com.example.proyectojulio.incidents.entities

data class QueueEvent(
    val id: String,
    val eventType: String,
    val incidentId: String,
    val summary: String,
    val broker: String,
    val processedAt: String
)
