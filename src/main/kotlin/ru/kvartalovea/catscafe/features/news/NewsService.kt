package ru.kvartalovea.catscafe.features.news

import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import ru.kvartalovea.catscafe.db.tables.NewsTable

class NewsService {

    fun getAllNews(): List<NewsItemResponse> = transaction {
        NewsTable.selectAll()
            .orderBy(NewsTable.createdAt to SortOrder.DESC)
            .map { row ->
                NewsItemResponse(
                    id = row[NewsTable.id],
                    title = row[NewsTable.title],
                    description = row[NewsTable.description],
                    imageUrl = row[NewsTable.imageUrl],
                    publishedAt = row[NewsTable.publishedAt]
                )
            }
    }
}
