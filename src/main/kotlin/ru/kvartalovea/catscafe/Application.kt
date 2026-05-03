package ru.kvartalovea.catscafe

import io.ktor.server.application.*
import ru.kvartalovea.catscafe.plugins.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureSerialization()
    configureDatabases()
    configureAuthentication()
    configureStatusPages()
    configureCors()
    configureCallLogging()
    configureRouting()
}
