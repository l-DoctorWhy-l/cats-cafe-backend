package ru.kvartalovea.catscafe.db.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object BookingsTable : Table("bookings") {
    val id = varchar("id", 36)
    val userId = varchar("user_id", 36)
    val bookingTime = datetime("booking_time")
    val guestsCount = integer("guests_count")
    val status = varchar("status", 20)
    val qrCodeUrl = varchar("qr_code_url", 512).nullable()
    val createdAt = datetime("created_at")

    override val primaryKey = PrimaryKey(id)
}
