package ru.kvartalovea.catscafe.features.cats

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.catsRoutes() {
    val catsService = CatsService()

    authenticate("jwt-auth") {

        get("/cats") {
            val cats = catsService.getAllCats()
            call.respond(HttpStatusCode.OK, cats)
        }

        get("/cats/{id}") {
            val id = call.parameters["id"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Отсутствует параметр id"))

            val cat = catsService.getCatById(id)
                ?: return@get call.respond(HttpStatusCode.NotFound, mapOf("error" to "Кот с таким id не найден"))

            call.respond(HttpStatusCode.OK, cat)
        }
    }
}
