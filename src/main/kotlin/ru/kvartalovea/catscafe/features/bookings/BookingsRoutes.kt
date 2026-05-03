package ru.kvartalovea.catscafe.features.bookings

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.bookingRoutes() {
    val bookingsService = BookingsService()

    authenticate("jwt-auth") {

        get("/slots") {
            val date = call.request.queryParameters["date"]
                ?: return@get call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Параметр date обязателен (формат: YYYY-MM-DD)")
                )

            try {
                val slots = bookingsService.getSlots(date)
                call.respond(HttpStatusCode.OK, slots)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to (e.message ?: "Некорректные данные")))
            }
        }

        post("/bookings") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal!!.payload.subject

            val request = call.receive<CreateBookingRequest>()

            if (request.bookingTime.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Время бронирования не может быть пустым"))
                return@post
            }

            try {
                bookingsService.createBooking(userId, request.bookingTime, request.guestsCount)
                call.respond(HttpStatusCode.OK, emptyMap<String, String>())
            } catch (e: SlotUnavailableException) {
                call.respond(HttpStatusCode.Conflict, mapOf("error" to (e.message ?: "Слот недоступен")))
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to (e.message ?: "Некорректные данные")))
            }
        }

        get("/bookings/nearest") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal!!.payload.subject

            val booking = bookingsService.getNearestBooking(userId)
                ?: return@get call.respond(
                    HttpStatusCode.NotFound,
                    mapOf("error" to "Нет предстоящих бронирований")
                )

            call.respond(HttpStatusCode.OK, booking)
        }

        get("/bookings/my") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal!!.payload.subject

            val bookings = bookingsService.getUserBookings(userId)
            call.respond(HttpStatusCode.OK, bookings)
        }
    }
}
