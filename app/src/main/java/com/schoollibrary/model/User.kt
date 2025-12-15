package com.schoollibrary.model

enum class UserStatus {
    ACTIVE, ARCHIVED, DELETED
}

enum class UserRole {
    STUDENT {
        override val maxBorrowedCopies: Int = 1
        override val maxReservations: Int = 3
        override val borrowDays: Int = 14
    },
    TEACHER {
        override val maxBorrowedCopies: Int = 5
        override val maxReservations: Int = 5
        override val borrowDays: Int = 30
    },
    LIBRARIAN {
        override val maxBorrowedCopies: Int = 10
        override val maxReservations: Int = 10
        override val borrowDays: Int = 60
    },
    ADMIN {
        override val maxBorrowedCopies: Int = 10
        override val maxReservations: Int = 10
        override val borrowDays: Int = 60
    };

    abstract val maxBorrowedCopies: Int
    abstract val maxReservations: Int
    abstract val borrowDays: Int
}

data class User(
    val id: Int,
    val studentId: String,
    val password: String,
    val fullName: String,
    val group: String,
    val course: Int,
    val role: UserRole,
    val currentBorrowedCount: Int = 0,
    val currentReservationsCount: Int = 0,
    val status: UserStatus = UserStatus.ACTIVE,
    val archivedDate: String? = null
)