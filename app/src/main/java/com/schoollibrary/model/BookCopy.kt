package com.schoollibrary.model

import java.util.Date

data class BookCopy(
    val id: Int,                // Уникальный ID копии
    val bookId: Int,           // ID основной книги
    val copyNumber: String,    // Номер копии (например, "001", "002")
    val status: BookCopyStatus, // Статус конкретной копии
    val addedDate: Date,       // Дата добавления в библиотеку
    val location: String? = null,  // Местонахождение (полка, секция)
    val condition: String = "Хорошее" // Состояние копии
)

enum class BookCopyStatus {
    AVAILABLE,      // Доступна для бронирования
    RESERVED,       // Забронирована
    BORROWED,       // Выдана на руки
    IN_REPAIR,      // На ремонте
    LOST,           // Утеряна
    IN_READING_ROOM // В читальном зале
}