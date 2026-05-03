package ru.kvartalovea.catscafe.features.donations

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.donationsRoutes() {
    val donationsService = DonationsService()

    authenticate("jwt-auth") {

        post("/donations") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal!!.payload.subject

            val request = call.receive<CreateDonationRequest>()

            if (request.catId.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "cat_id не может быть пустым"))
                return@post
            }

            try {
                donationsService.createDonation(userId, request.catId, request.amount)
                call.respond(HttpStatusCode.OK, emptyMap<String, String>())
            } catch (e: CatNotFoundException) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to (e.message ?: "Кот не найден")))
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to (e.message ?: "Некорректные данные")))
            }
        }

        get("/donations") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal!!.payload.subject

            val donations = donationsService.getUserDonations(userId)
            call.respond(HttpStatusCode.OK, donations)
        }
    }
}
