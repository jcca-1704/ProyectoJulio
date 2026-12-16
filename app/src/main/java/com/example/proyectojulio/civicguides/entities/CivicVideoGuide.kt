package com.example.proyectojulio.civicguides.entities

import com.google.gson.annotations.SerializedName

data class CivicVideoGuide(
    val videoId: String,
    val videoUrl: String,
    val title: String,
    val authorName: String,
    val thumbnailUrl: String,
    val topicTag: String,
    val loadedFromYouTubeApi: Boolean
)

data class YouTubeOEmbedDto(
    @SerializedName("title") val title: String?,
    @SerializedName("author_name") val authorName: String?,
    @SerializedName("thumbnail_url") val thumbnailUrl: String?,
    @SerializedName("provider_name") val providerName: String?
)
