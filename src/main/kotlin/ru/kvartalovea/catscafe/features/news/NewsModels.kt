package ru.kvartalovea.catscafe.features.news

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewsItemResponse(
    val id: String,
    val title: String,
    val description: String,
    @SerialName("image_url") val imageUrl: String?,
    @SerialName("published_at") val publishedAt: String
)
