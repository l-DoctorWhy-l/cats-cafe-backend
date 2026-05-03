package ru.kvartalovea.catscafe.features.bookings

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import ru.kvartalovea.catscafe.db.tables.BookingsTable
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class BookingsService {

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    private val workingHours = listOf(10, 11, 12, 13, 14, 15, 16, 17, 18, 19)

    fun getSlots(dateStr: String): List<SlotResponse> {
        val date = try {
            LocalDate.parse(dateStr)
        } catch (e: Exception) {
            throw IllegalArgumentException("Некорректный формат даты. Используйте YYYY-MM-DD")
        }

        return transaction {
            val bookedSlots = BookingsTable.selectAll()
                .where {
                    BookingsTable.bookingTime.greaterEq(LocalDateTime.of(date, LocalTime.MIN)) and
                    BookingsTable.bookingTime.less(LocalDateTime.of(date.plusDays(1), LocalTime.MIN)) and
                    (BookingsTable.status eq "upcoming")
                }
                .map { it[BookingsTable.bookingTime].hour }
                .toSet()

            workingHours.map { hour ->
                SlotResponse(
                    time = "%02d:00".format(hour),
                    isAvailable = hour !in bookedSlots
                )
            }
        }
    }

    fun createBooking(userId: String, bookingTimeStr: String, guestsCount: Int) {
        if (guestsCount <= 0) {
            throw IllegalArgumentException("Количество гостей должно быть больше 0")
        }

        val bookingTime = try {
            LocalDateTime.parse(bookingTimeStr, formatter)
        } catch (e: Exception) {
            throw IllegalArgumentException("Некорректный формат времени бронирования")
        }

        transaction {
            val existing = BookingsTable.selectAll()
                .where {
                    BookingsTable.bookingTime eq bookingTime and
                    (BookingsTable.status eq "upcoming")
                }
                .count()

            if (existing > 0) {
                throw SlotUnavailableException("Выбранный слот уже недоступен")
            }

            val bookingId = UUID.randomUUID().toString()
            BookingsTable.insert {
                it[id] = bookingId
                it[BookingsTable.userId] = userId
                it[BookingsTable.bookingTime] = bookingTime
                it[BookingsTable.guestsCount] = guestsCount
                it[status] = "upcoming"
                it[qrCodeUrl] = "https://api.qrserver.com/v1/create-qr-code/?data=$bookingId&size=200x200"
                it[createdAt] = LocalDateTime.now()
            }
        }
    }

    fun getNearestBooking(userId: String): NearestBookingResponse? = transaction {
        BookingsTable.selectAll()
            .where {
                BookingsTable.userId eq userId and
                (BookingsTable.status eq "upcoming") and
                BookingsTable.bookingTime.greaterEq(LocalDateTime.now())
            }
            .orderBy(BookingsTable.bookingTime to SortOrder.ASC)
            .firstOrNull()
            ?.let { row ->
                NearestBookingResponse(
                    bookingTime = row[BookingsTable.bookingTime].format(formatter),
                    guestsCount = row[BookingsTable.guestsCount],
                    qrCodeUrl = row[BookingsTable.qrCodeUrl]
                )
            }
    }

    fun getUserBookings(userId: String): List<BookingResponse> = transaction {
        val now = LocalDateTime.now()
        BookingsTable.selectAll()
            .where { BookingsTable.userId eq userId }
            .map { row ->
                val storedStatus = row[BookingsTable.status]
                val bookingTime = row[BookingsTable.bookingTime]
                val effectiveStatus = if (storedStatus == "upcoming" && bookingTime.isBefore(now)) {
                    "past"
                } else {
                    storedStatus
                }
                BookingResponse(
                    id = row[BookingsTable.id],
                    bookingTime = bookingTime.format(formatter),
                    guestsCount = row[BookingsTable.guestsCount],
                    status = effectiveStatus
                )
            }
            .sortedWith(compareBy({ statusOrder(it.status) }, { it.bookingTime }))
    }

    private fun statusOrder(status: String) = when (status) {
        "upcoming" -> 0
        "past" -> 1
        "cancelled" -> 2
        else -> 3
    }
}

class SlotUnavailableException(message: String) : Exception(message)
