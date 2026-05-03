package ru.kvartalovea.catscafe.plugins

import io.ktor.server.application.*
import io.ktor.server.routing.*
import ru.kvartalovea.catscafe.features.auth.authRoutes
import ru.kvartalovea.catscafe.features.bookings.bookingRoutes
import ru.kvartalovea.catscafe.features.cats.catsRoutes
import ru.kvartalovea.catscafe.features.donations.donationsRoutes
import ru.kvartalovea.catscafe.features.news.newsRoutes

fun Application.configureRouting() {
    routing {
        authRoutes()
        catsRoutes()
        newsRoutes()
        bookingRoutes()
        donationsRoutes()
    }
}
