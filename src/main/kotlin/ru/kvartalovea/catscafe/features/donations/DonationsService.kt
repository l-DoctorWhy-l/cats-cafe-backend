package ru.kvartalovea.catscafe.features.donations

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import ru.kvartalovea.catscafe.db.tables.CatsTable
import ru.kvartalovea.catscafe.db.tables.DonationsTable
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

class DonationsService {

    fun createDonation(userId: String, catId: String, amount: Int) {
        if (amount <= 0) {
            throw IllegalArgumentException("Сумма пожертвования должна быть больше 0")
        }

        transaction {
            val catExists = CatsTable.selectAll()
                .where { CatsTable.id eq catId }
                .count() > 0

            if (!catExists) {
                throw CatNotFoundException("Кот с таким cat_id не найден")
            }

            val now = LocalDateTime.now()
            val dateLabel = now.format(
                DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))
            )

            DonationsTable.insert {
                it[id] = UUID.randomUUID().toString()
                it[DonationsTable.userId] = userId
                it[DonationsTable.catId] = catId
                it[DonationsTable.amount] = amount
                it[date] = dateLabel
                it[createdAt] = now
            }
        }
    }

    fun getUserDonations(userId: String): List<DonationResponse> = transaction {
        DonationsTable
            .join(CatsTable, JoinType.INNER, DonationsTable.catId, CatsTable.id)
            .selectAll()
            .where { DonationsTable.userId eq userId }
            .orderBy(DonationsTable.createdAt to SortOrder.DESC)
            .map { row ->
                DonationResponse(
                    id = row[DonationsTable.id],
                    catName = row[CatsTable.name],
                    amount = row[DonationsTable.amount],
                    date = row[DonationsTable.date]
                )
            }
    }
}

class CatNotFoundException(message: String) : Exception(message)
