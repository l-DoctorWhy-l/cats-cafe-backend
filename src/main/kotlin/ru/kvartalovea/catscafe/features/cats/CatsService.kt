package ru.kvartalovea.catscafe.features.cats

import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import ru.kvartalovea.catscafe.db.tables.CatsTable

class CatsService {

    fun getAllCats(): List<CatListItem> = transaction {
        CatsTable.selectAll().map { row ->
            CatListItem(
                id = row[CatsTable.id],
                name = row[CatsTable.name],
                description = row[CatsTable.description],
                ageLabel = row[CatsTable.ageLabel],
                imageUrl = row[CatsTable.imageUrl],
                isNew = row[CatsTable.isNew],
                isLookingForHome = row[CatsTable.isLookingForHome]
            )
        }
    }

    fun getCatById(catId: String): CatDetail? = transaction {
        CatsTable.selectAll()
            .where { CatsTable.id eq catId }
            .firstOrNull()
            ?.let { row ->
                CatDetail(
                    id = row[CatsTable.id],
                    name = row[CatsTable.name],
                    imageUrl = row[CatsTable.imageUrl],
                    isLookingForHome = row[CatsTable.isLookingForHome],
                    age = row[CatsTable.age],
                    breed = row[CatsTable.breed],
                    temperament = row[CatsTable.temperament],
                    bio = row[CatsTable.bio]
                )
            }
    }
}
