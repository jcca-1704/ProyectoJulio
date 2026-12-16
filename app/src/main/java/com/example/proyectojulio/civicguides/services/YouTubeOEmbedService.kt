package com.example.proyectojulio.civicguides.services

import com.example.proyectojulio.civicguides.entities.YouTubeOEmbedDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 3rd Party API #3: YouTube (Google) oEmbed API oficial.
 * Obtiene título real, autor y miniatura HD de guías educativas cívicas y ambientales.
 */
interface YouTubeOEmbedService {
    @GET("oembed")
    suspend fun getVideoMetadata(
        @Query("url") videoUrl: String,
        @Query("format") format: String = "json"
    ): YouTubeOEmbedDto
}
