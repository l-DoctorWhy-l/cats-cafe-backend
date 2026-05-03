package ru.kvartalovea.catscafe.features.auth

import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes() {
    val authService = AuthService(application.environment.config)

    route("/auth") {

        post("/register") {
            val request = call.receive<RegisterRequest>()

            if (request.name.isBlank() || request.email.isBlank() || request.password.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Имя, email и пароль не могут быть пустыми"))
                return@post
            }
            if (!isValidEmail(request.email)) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Некорректный формат email"))
                return@post
            }

            try {
                val token = authService.register(request.name.trim(), request.email.trim(), request.password)
                call.respond(HttpStatusCode.OK, AuthResponse(accessToken = token))
            } catch (e: UserAlreadyExistsException) {
                call.respond(HttpStatusCode.Conflict, ErrorResponse(e.message ?: "Конфликт"))
            }
        }

        post("/login") {
            val request = call.receive<LoginRequest>()

            if (request.email.isBlank() || request.password.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Email и пароль не могут быть пустыми"))
                return@post
            }

            try {
                val token = authService.login(request.email.trim(), request.password)
                call.respond(HttpStatusCode.OK, AuthResponse(accessToken = token))
            } catch (e: InvalidCredentialsException) {
                call.respond(HttpStatusCode.Unauthorized, ErrorResponse(e.message ?: "Ошибка авторизации"))
            }
        }

        authenticate("jwt-auth") {
            post("/logout") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal!!.payload.subject
                authService.logout(userId)
                call.respond(HttpStatusCode.OK, emptyMap<String, String>())
            }
        }
    }
}

private fun isValidEmail(email: String): Boolean {
    val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    return emailRegex.matches(email)
}
