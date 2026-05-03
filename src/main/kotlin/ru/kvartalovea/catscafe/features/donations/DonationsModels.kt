package ru.kvartalovea.catscafe.features.donations

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DonationResponse(
    val id: String,
    @SerialName("cat_name") val catName: String,
    val amount: Int,
    val date: String
)

@Serializable
data class CreateDonationRequest(
    @SerialName("cat_id") val catId: String,
    val amount: Int
)
