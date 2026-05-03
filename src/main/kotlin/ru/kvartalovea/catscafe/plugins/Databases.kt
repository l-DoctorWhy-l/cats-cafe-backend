package ru.kvartalovea.catscafe.plugins

import io.ktor.server.application.*
import ru.kvartalovea.catscafe.db.DatabaseFactory

fun Application.configureDatabases() {
    DatabaseFactory.init(environment.config)
}
