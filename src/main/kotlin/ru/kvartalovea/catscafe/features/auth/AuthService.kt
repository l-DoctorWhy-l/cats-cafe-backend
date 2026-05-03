package ru.kvartalovea.catscafe.features.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.config.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt
import ru.kvartalovea.catscafe.db.tables.UsersTable
import java.time.LocalDateTime
import java.util.Date
import java.util.UUID

class AuthService(private val config: ApplicationConfig) {

    fun register(name: String, email: String, password: String): String {
        val existingUser = transaction {
            UsersTable.selectAll()
                .where { UsersTable.email eq email }
                .firstOrNull()
        }
        if (existingUser != null) {
            throw UserAlreadyExistsException("Пользователь с таким email уже существует")
        }

        val userId = UUID.randomUUID().toString()
        val passwordHash = BCrypt.hashpw(password, BCrypt.gensalt())

        transaction {
            UsersTable.insert {
                it[id] = userId
                it[UsersTable.name] = name
                it[UsersTable.email] = email
                it[UsersTable.passwordHash] = passwordHash
                it[createdAt] = LocalDateTime.now()
                it[logoutAt] = null
            }
        }

        return generateToken(userId, email)
    }

    fun login(email: String, password: String): String {
        val user = transaction {
            UsersTable.selectAll()
                .where { UsersTable.email eq email }
                .firstOrNull()
        } ?: throw InvalidCredentialsException("Неверный email или пароль")

        if (!BCrypt.checkpw(password, user[UsersTable.passwordHash])) {
            throw InvalidCredentialsException("Неверный email или пароль")
        }

        return generateToken(user[UsersTable.id], user[UsersTable.email])
    }

    fun logout(userId: String) {
        transaction {
            UsersTable.update({ UsersTable.id eq userId }) {
                // сохраняем в системном времени JVM — именно его ожидает MySQL JDBC
                it[logoutAt] = LocalDateTime.now()
            }
        }
    }

    fun isTokenRevoked(userId: String, issuedAt: Date): Boolean {
        val logoutTime = transaction {
            UsersTable.selectAll()
                .where { UsersTable.id eq userId }
                .firstOrNull()
                ?.get(UsersTable.logoutAt)
        }

        if (logoutTime == null) return false

        // JDBC записывает LocalDateTime.now() в UTC (конвертируя из системного timezone),
        // но при чтении НЕ конвертирует обратно — возвращает значение как есть (UTC).
        // Поэтому трактуем logoutTime как UTC при переводе в epoch.
        val logoutEpochSecond = logoutTime.toEpochSecond(java.time.ZoneOffset.UTC)
        val issuedAtEpochSecond = issuedAt.time / 1000

        return issuedAtEpochSecond <= logoutEpochSecond
    }

    private fun generateToken(userId: String, email: String): String {
        val secret = config.property("jwt.secret").getString()
        val issuer = config.property("jwt.issuer").getString()
        val audience = config.property("jwt.audience").getString()
        val expiresInMs = config.property("jwt.expiresInMs").getString().toLong()

        val now = Date()
        return JWT.create()
            .withSubject(userId)
            .withClaim("email", email)
            .withIssuer(issuer)
            .withAudience(audience)
            .withIssuedAt(now)
            .withExpiresAt(Date(now.time + expiresInMs))
            .sign(Algorithm.HMAC256(secret))
    }
}

class UserAlreadyExistsException(message: String) : Exception(message)
class InvalidCredentialsException(message: String) : Exception(message)
