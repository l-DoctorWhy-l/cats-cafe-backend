package ru.kvartalovea.catscafe.db.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object NewsTable : Table("news") {
    val id = varchar("id", 36)
    val title = varchar("title", 512)
    val description = text("description")
    val imageUrl = varchar("image_url", 512).nullable()
    val publishedAt = varchar("published_at", 100)
    val createdAt = datetime("created_at")

    override val primaryKey = PrimaryKey(id)
}
