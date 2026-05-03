package ru.kvartalovea.catscafe.db.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object DonationsTable : Table("donations") {
    val id = varchar("id", 36)
    val userId = varchar("user_id", 36)
    val catId = varchar("cat_id", 36)
    val amount = integer("amount")
    val date = varchar("date", 100)
    val createdAt = datetime("created_at")

    override val primaryKey = PrimaryKey(id)
}
