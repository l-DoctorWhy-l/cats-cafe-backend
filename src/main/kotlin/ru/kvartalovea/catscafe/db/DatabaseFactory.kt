package ru.kvartalovea.catscafe.db

import io.ktor.server.config.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import ru.kvartalovea.catscafe.db.tables.*
import java.time.LocalDateTime
import java.util.UUID

object DatabaseFactory {

    fun init(config: ApplicationConfig) {
        val url = config.property("database.url").getString()
        val user = config.property("database.user").getString()
        val password = config.property("database.password").getString()
        val driver = config.property("database.driver").getString()

        Database.connect(url = url, driver = driver, user = user, password = password)

        transaction {
            SchemaUtils.create(
                UsersTable,
                CatsTable,
                NewsTable,
                BookingsTable,
                DonationsTable
            )
        }

        seedData()
    }

    private fun seedData() {
        transaction {
            val catsEmpty = CatsTable.selectAll().count() == 0L
            if (catsEmpty) {
                seedCats()
            }

            val newsEmpty = NewsTable.selectAll().count() == 0L
            if (newsEmpty) {
                seedNews()
            }
        }
    }

    private fun seedCats() {
        val now = LocalDateTime.now()

        data class CatSeed(
            val name: String,
            val description: String,
            val ageLabel: String,
            val breed: String,
            val temperament: String,
            val isNew: Boolean,
            val isLookingForHome: Boolean,
            val age: String,
            val bio: String,
            val imageUrl: String?
        )

        val cats = listOf(
            CatSeed(
                name = "Мурзик",
                description = "Спокойный, ласковый",
                ageLabel = "3 года",
                breed = "Британская короткошёрстная",
                temperament = "Спокойный, ласковый",
                isNew = false,
                isLookingForHome = true,
                age = "3 года",
                bio = "Мурзик — настоящий джентльмен нашего кафе. Он обожает дремать на мягких подушках и принимать ласку от гостей. Этот степенный британец найдёт подход к каждому: детям подарит бесконечное терпение, а взрослым — уютную компанию долгими вечерами.",
                imageUrl = null
            ),
            CatSeed(
                name = "Луна",
                description = "Игривая, энергичная",
                ageLabel = "1 год",
                breed = "Сибирская",
                temperament = "Игривая, энергичная",
                isNew = true,
                isLookingForHome = true,
                age = "1 год",
                bio = "Луна — самый весёлый резидент кафе! Эта молодая сибирская кошка обожает гонять мячики, прыгать за перьями и залезать на самые высокие точки. С ней никогда не бывает скучно. Луна ищет активную семью, готовую разделить её неиссякаемую энергию.",
                imageUrl = null
            ),
            CatSeed(
                name = "Барсик",
                description = "Дружелюбный, величественный",
                ageLabel = "2 года",
                breed = "Мейн-кун",
                temperament = "Дружелюбный, величественный",
                isNew = false,
                isLookingForHome = false,
                age = "2 года",
                bio = "Барсик — гордость нашего кафе. Этот великолепный мейн-кун покоряет всех своей роскошной шерстью и добродушным характером. Он с удовольствием общается с гостями, позволяет себя гладить и охотно идёт на руки. Барсик — постоянный житель кафе и его талисман.",
                imageUrl = null
            ),
            CatSeed(
                name = "Снежинка",
                description = "Нежная, независимая",
                ageLabel = "2 года",
                breed = "Персидская",
                temperament = "Нежная, независимая",
                isNew = true,
                isLookingForHome = true,
                age = "2 года",
                bio = "Снежинка — изысканная персидская кошечка с шелковистой белоснежной шёрсткой. Она немного застенчива с незнакомцами, но очень привязывается к тем, кому доверяет. Снежинка мечтает о тихом доме, где её будут любить и баловать.",
                imageUrl = null
            )
        )

        for (cat in cats) {
            CatsTable.insert {
                it[id] = UUID.randomUUID().toString()
                it[name] = cat.name
                it[description] = cat.description
                it[ageLabel] = cat.ageLabel
                it[imageUrl] = cat.imageUrl
                it[isNew] = cat.isNew
                it[isLookingForHome] = cat.isLookingForHome
                it[age] = cat.age
                it[breed] = cat.breed
                it[temperament] = cat.temperament
                it[bio] = cat.bio
            }
        }
    }

    private fun seedNews() {
        val now = LocalDateTime.now()

        data class NewsSeed(
            val title: String,
            val description: String,
            val imageUrl: String?,
            val publishedAt: String
        )

        val newsList = listOf(
            NewsSeed(
                title = "Скидка 20% на все напитки!",
                description = "С понедельника по пятницу с 14:00 до 17:00 — счастливые часы в Cats Cafe! Закажите любой напиток и получите скидку 20%. Проводите время с нашими пушистыми обитателями ещё выгоднее.",
                imageUrl = null,
                publishedAt = "1 декабря 2025 г."
            ),
            NewsSeed(
                title = "Луна и Снежинка ищут дом!",
                description = "Две наши очаровательные жительницы — Луна и Снежинка — готовы переехать в любящую семью. Если вы давно мечтали о пушистом друге, приходите познакомиться. Мы расскажем всё о их характере и поможем с оформлением.",
                imageUrl = null,
                publishedAt = "15 ноября 2025 г."
            ),
            NewsSeed(
                title = "Новое меню осени 2025",
                description = "Мы обновили меню! Теперь в нашем кафе доступны сезонные тыквенные латте, яблочный штрудель и уютные пледы в аренду. Приходите греться, пить вкусный кофе и обнимать котиков в самую уютную пору года.",
                imageUrl = null,
                publishedAt = "1 октября 2025 г."
            )
        )

        for (news in newsList) {
            NewsTable.insert {
                it[id] = UUID.randomUUID().toString()
                it[title] = news.title
                it[description] = news.description
                it[imageUrl] = news.imageUrl
                it[publishedAt] = news.publishedAt
                it[createdAt] = now
            }
        }
    }
}
