package ru.kvartalovea.catscafe.db.tables

import org.jetbrains.exposed.sql.Table

object CatsTable : Table("cats") {
    val id = varchar("id", 36)
    val name = varchar("name", 255)
    val description = text("description")
    val ageLabel = varchar("age_label", 100)
    val imageUrl = varchar("image_url", 512).nullable()
    val isNew = bool("is_new")
    val isLookingForHome = bool("is_looking_for_home")
    val age = varchar("age", 100)
    val breed = varchar("breed", 255)
    val temperament = text("temperament")
    val bio = text("bio")

    override val primaryKey = PrimaryKey(id)
}
