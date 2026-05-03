package ru.kvartalovea.catscafe.features.news

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.newsRoutes() {
    val newsService = NewsService()

    authenticate("jwt-auth") {
        get("/news") {
            val news = newsService.getAllNews()
            call.respond(HttpStatusCode.OK, news)
        }
    }
}
