package com.example.proyectojulio.incidents.services

import com.example.proyectojulio.incidents.entities.ApiHealthDto
import com.example.proyectojulio.incidents.entities.CreateIncidentRequest
import com.example.proyectojulio.incidents.entities.IncidentDto
import com.example.proyectojulio.incidents.entities.QueueEventDto
import com.example.proyectojulio.incidents.entities.UpdateStatusRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Servicio Retrofit que consume la API REST propia desplegada en la nube
 * (documentada en Swagger en /api-docs y respaldada por MongoDB NoSQL + RabbitMQ).
 */
interface IncidentApiService {

    @GET("api/incidents")
    suspend fun getIncidents(
        @Query("category") category: String? = null,
        @Query("status") status: String? = null
    ): List<IncidentDto>

    @GET("api/incidents/{id}")
    suspend fun getIncidentById(@Path("id") id: String): IncidentDto

    @POST("api/incidents")
    suspend fun createIncident(@Body request: CreateIncidentRequest): IncidentDto

    @PATCH("api/incidents/{id}/status")
    suspend fun updateIncidentStatus(
        @Path("id") id: String,
        @Body request: UpdateStatusRequest
    ): IncidentDto

    @POST("api/incidents/{id}/upvote")
    suspend fun upvoteIncident(@Path("id") id: String): IncidentDto

    @DELETE("api/incidents/{id}")
    suspend fun deleteIncident(@Path("id") id: String)

    @GET("api/queue/events")
    suspend fun getQueueEvents(@Query("limit") limit: Int = 25): List<QueueEventDto>

    @GET("health")
    suspend fun getHealth(): ApiHealthDto
}
