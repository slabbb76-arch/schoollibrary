package com.schoollibrary.model

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val year: Int,
    val publisher: String,
    val genre: String,
    val description: String,
    val coverUrl: String? = null,
    val status: BookStatus,
    val type: MaterialType,
    val totalCopies: Int = 1,          // NEW: общее количество копий
    val availableCopies: Int = 1       // NEW: доступные для бронирования копии
)

enum class BookStatus {
    AVAILABLE,      // Есть доступные копии
    LIMITED,        // Осталось мало копий
    UNAVAILABLE,    // Нет доступных копий
    IN_READING_ROOM // В читальном зале (нельзя брать домой)
}

enum class MaterialType {
    BOOK,
    TEXTBOOK,
    JOURNAL,
    ELECTRONIC
}