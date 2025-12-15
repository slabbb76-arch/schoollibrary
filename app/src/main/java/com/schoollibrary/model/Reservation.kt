package com.schoollibrary.model

import java.util.Date

data class Reservation(
    val id: Int,
    val userId: Int,
    val bookId: Int,
    val bookCopyId: Int? = null,  // NEW: ID конкретной копии
    val bookTitle: String,
    val reservationDate: Date,
    val pickupDate: Date?,
    val returnDate: Date?,
    val status: ReservationStatus,
    val copyNumber: String? = null  // NEW: номер копии для отображения
)

enum class ReservationStatus {
    RESERVED,           // Забронирована (ожидает выдачи)
    READY_FOR_PICKUP,   // Готова к выдаче
    BORROWED,           // Выдана на руки
    RETURNED,           // Возвращена
    EXPIRED,            // Просрочена
    CANCELLED           // Отменена
}