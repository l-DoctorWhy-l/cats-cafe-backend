package ru.kvartalovea.catscafe.features.bookings

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SlotResponse(
    val time: String,
    @SerialName("is_available") val isAvailable: Boolean
)

@Serializable
data class CreateBookingRequest(
    @SerialName("booking_time") val bookingTime: String,
    @SerialName("guests_count") val guestsCount: Int
)

@Serializable
data class NearestBookingResponse(
    @SerialName("booking_time") val bookingTime: String,
    @SerialName("guests_count") val guestsCount: Int,
    @SerialName("qr_code_url") val qrCodeUrl: String?
)

@Serializable
data class BookingResponse(
    val id: String,
    @SerialName("booking_time") val bookingTime: String,
    @SerialName("guests_count") val guestsCount: Int,
    val status: String
)
