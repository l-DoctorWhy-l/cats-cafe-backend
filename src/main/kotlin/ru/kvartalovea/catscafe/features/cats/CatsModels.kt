package ru.kvartalovea.catscafe.features.cats

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CatListItem(
    val id: String,
    val name: String,
    val description: String,
    @SerialName("age_label") val ageLabel: String,
    @SerialName("image_url") val imageUrl: String?,
    @SerialName("is_new") val isNew: Boolean,
    @SerialName("is_looking_for_home") val isLookingForHome: Boolean
)

@Serializable
data class CatDetail(
    val id: String,
    val name: String,
    @SerialName("image_url") val imageUrl: String?,
    @SerialName("is_looking_for_home") val isLookingForHome: Boolean,
    val age: String,
    val breed: String,
    val temperament: String,
    val bio: String
)
