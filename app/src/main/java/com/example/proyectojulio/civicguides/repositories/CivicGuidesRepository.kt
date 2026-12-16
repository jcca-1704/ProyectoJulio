package com.example.proyectojulio.civicguides.repositories

import com.example.proyectojulio.civicguides.entities.CivicVideoGuide
import com.example.proyectojulio.civicguides.services.YouTubeOEmbedService

class CivicGuidesRepository(
    private val youTubeOEmbedService: YouTubeOEmbedService
) {
    private data class SeedGuide(
        val videoId: String,
        val fallbackTitle: String,
        val fallbackAuthor: String,
        val topicTag: String
    )

    private val curatedVideos = listOf(
        SeedGuide(
            videoId = "M7lc1UVf-VE",
            fallbackTitle = "Guía de Participación Ciudadana y Reporte Urbano",
            fallbackAuthor = "YouTube Civic Channel",
            topicTag = "Civismo"
        ),
        SeedGuide(
            videoId = "aqz-KE-bpKQ",
            fallbackTitle = "Cuidado Ambiental y Gestión de Residuos Urbanos",
            fallbackAuthor = "EcoCiudad",
            topicTag = "Ambiente"
        ),
        SeedGuide(
            videoId = "ScMzIvxBSi4",
            fallbackTitle = "Seguridad Vial y Prevención de Riesgos en la Ciudad",
            fallbackAuthor = "Movilidad Segura",
            topicTag = "Seguridad"
        ),
        SeedGuide(
            videoId = "jNQXAC9IVRw",
            fallbackTitle = "Ahorro de Agua y Detección Temprana de Fugas",
            fallbackAuthor = "Agua Viva",
            topicTag = "Agua"
        )
    )

    /**
     * Consulta la API oficial YouTube oEmbed (Google 3rd-Party API) para enriquecer
     * cada guía cívica con su título oficial, canal y miniatura real.
     */
    suspend fun loadCivicGuides(): List<CivicVideoGuide> {
        return curatedVideos.map { seed ->
            val watchUrl = "https://www.youtube.com/watch?v=${seed.videoId}"
            try {
                val dto = youTubeOEmbedService.getVideoMetadata(watchUrl)
                CivicVideoGuide(
                    videoId = seed.videoId,
                    videoUrl = watchUrl,
                    title = dto.title?.takeIf { it.isNotBlank() } ?: seed.fallbackTitle,
                    authorName = dto.authorName?.takeIf { it.isNotBlank() } ?: seed.fallbackAuthor,
                    thumbnailUrl = dto.thumbnailUrl
                        ?: "https://i.ytimg.com/vi/${seed.videoId}/hqdefault.jpg",
                    topicTag = seed.topicTag,
                    loadedFromYouTubeApi = true
                )
            } catch (_: Exception) {
                CivicVideoGuide(
                    videoId = seed.videoId,
                    videoUrl = watchUrl,
                    title = seed.fallbackTitle,
                    authorName = seed.fallbackAuthor,
                    thumbnailUrl = "https://i.ytimg.com/vi/${seed.videoId}/hqdefault.jpg",
                    topicTag = seed.topicTag,
                    loadedFromYouTubeApi = false
                )
            }
        }
    }
}
