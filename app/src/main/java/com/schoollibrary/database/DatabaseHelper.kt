package com.schoollibrary.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.schoollibrary.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "SchoolLibrary.db"
        private const val DATABASE_VERSION = 7  // Увеличиваем версию для миграции

        // Таблица пользователей
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_ID = "user_id"
        private const val COLUMN_STUDENT_ID = "student_id"
        private const val COLUMN_PASSWORD = "password"
        private const val COLUMN_FULL_NAME = "full_name"
        private const val COLUMN_USER_GROUP = "user_group"
        private const val COLUMN_COURSE = "course"
        private const val COLUMN_ROLE = "role"
        private const val COLUMN_CURRENT_BORROWED = "current_borrowed"
        private const val COLUMN_CURRENT_RESERVATIONS = "current_reservations"
        private const val COLUMN_STATUS = "status"  // НОВОЕ ПОЛЕ
        private const val COLUMN_ARCHIVED_DATE = "archived_date"  // НОВОЕ ПОЛЕ

        // Таблица книг
        private const val TABLE_BOOKS = "books"
        private const val COLUMN_BOOK_ID = "book_id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_AUTHOR = "author"
        private const val COLUMN_YEAR = "year"
        private const val COLUMN_PUBLISHER = "publisher"
        private const val COLUMN_GENRE = "genre"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_COVER_URL = "cover_url"
        private const val COLUMN_BOOK_STATUS = "status"
        private const val COLUMN_TYPE = "type"
        private const val COLUMN_TOTAL_COPIES = "total_copies"
        private const val COLUMN_AVAILABLE_COPIES = "available_copies"

        // Таблица копий книг
        private const val TABLE_BOOK_COPIES = "book_copies"
        private const val COLUMN_COPY_ID = "copy_id"
        private const val COLUMN_COPY_BOOK_ID = "book_id"
        private const val COLUMN_COPY_NUMBER = "copy_number"
        private const val COLUMN_COPY_STATUS = "copy_status"
        private const val COLUMN_ADDED_DATE = "added_date"
        private const val COLUMN_LOCATION = "location"
        private const val COLUMN_CONDITION = "condition"

        // Таблица бронирований
        private const val TABLE_RESERVATIONS = "reservations"
        private const val COLUMN_RESERVATION_ID = "reservation_id"
        private const val COLUMN_RES_USER_ID = "user_id"
        private const val COLUMN_RES_BOOK_ID = "book_id"
        private const val COLUMN_RES_BOOK_COPY_ID = "book_copy_id"
        private const val COLUMN_RESERVATION_DATE = "reservation_date"
        private const val COLUMN_PICKUP_DATE = "pickup_date"
        private const val COLUMN_RETURN_DATE = "return_date"
        private const val COLUMN_RES_STATUS = "status"
        private const val COLUMN_RES_COPY_NUMBER = "copy_number"

        // Карта для транслитерации
        private val TRANSLIT_MAP = mapOf(
            'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d",
            'е' to "e", 'ё' to "e", 'ж' to "zh", 'з' to "z", 'и' to "i",
            'й' to "y", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n",
            'о' to "o", 'п' to "p", 'р' to "r", 'с' to "s", 'т' to "t",
            'у' to "u", 'ф' to "f", 'х' to "kh", 'ц' to "ts", 'ч' to "ch",
            'ш' to "sh", 'щ' to "shch", 'ъ' to "", 'ы' to "y", 'ь' to "",
            'э' to "e", 'ю' to "yu", 'я' to "ya"
        )
    }

    override fun onCreate(db: SQLiteDatabase) {
        createUsersTable(db)
        createBooksTable(db)
        createBookCopiesTable(db)
        createReservationsTable(db)
        insertSampleData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 7) {
            // Создаем временную таблицу с новыми полями
            db.execSQL("""
                CREATE TABLE users_new (
                    $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_STUDENT_ID TEXT UNIQUE NOT NULL,
                    $COLUMN_PASSWORD TEXT NOT NULL,
                    $COLUMN_FULL_NAME TEXT NOT NULL,
                    $COLUMN_USER_GROUP TEXT NOT NULL,
                    $COLUMN_COURSE INTEGER NOT NULL,
                    $COLUMN_ROLE TEXT NOT NULL DEFAULT 'STUDENT',
                    $COLUMN_CURRENT_BORROWED INTEGER DEFAULT 0,
                    $COLUMN_CURRENT_RESERVATIONS INTEGER DEFAULT 0,
                    $COLUMN_STATUS TEXT NOT NULL DEFAULT 'ACTIVE',
                    $COLUMN_ARCHIVED_DATE TEXT
                )
            """.trimIndent())

            // Копируем данные из старой таблицы
            db.execSQL("""
                INSERT INTO users_new (
                    $COLUMN_USER_ID, $COLUMN_STUDENT_ID, $COLUMN_PASSWORD, 
                    $COLUMN_FULL_NAME, $COLUMN_USER_GROUP, $COLUMN_COURSE, 
                    $COLUMN_ROLE, $COLUMN_CURRENT_BORROWED, $COLUMN_CURRENT_RESERVATIONS
                )
                SELECT 
                    $COLUMN_USER_ID, $COLUMN_STUDENT_ID, $COLUMN_PASSWORD, 
                    $COLUMN_FULL_NAME, $COLUMN_USER_GROUP, $COLUMN_COURSE, 
                    $COLUMN_ROLE, $COLUMN_CURRENT_BORROWED, $COLUMN_CURRENT_RESERVATIONS
                FROM $TABLE_USERS
            """.trimIndent())

            // Удаляем старую таблицу и переименовываем новую
            db.execSQL("DROP TABLE $TABLE_USERS")
            db.execSQL("ALTER TABLE users_new RENAME TO $TABLE_USERS")
        }
    }

    private fun createUsersTable(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_STUDENT_ID TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_FULL_NAME TEXT NOT NULL,
                $COLUMN_USER_GROUP TEXT NOT NULL,
                $COLUMN_COURSE INTEGER NOT NULL,
                $COLUMN_ROLE TEXT NOT NULL DEFAULT 'STUDENT',
                $COLUMN_CURRENT_BORROWED INTEGER DEFAULT 0,
                $COLUMN_CURRENT_RESERVATIONS INTEGER DEFAULT 0,
                $COLUMN_STATUS TEXT NOT NULL DEFAULT 'ACTIVE',
                $COLUMN_ARCHIVED_DATE TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    private fun createBooksTable(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_BOOKS (
                $COLUMN_BOOK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_AUTHOR TEXT NOT NULL,
                $COLUMN_YEAR INTEGER NOT NULL,
                $COLUMN_PUBLISHER TEXT NOT NULL,
                $COLUMN_GENRE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_COVER_URL TEXT,
                $COLUMN_BOOK_STATUS TEXT NOT NULL,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_TOTAL_COPIES INTEGER DEFAULT 1,
                $COLUMN_AVAILABLE_COPIES INTEGER DEFAULT 1
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    private fun createBookCopiesTable(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_BOOK_COPIES (
                $COLUMN_COPY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_COPY_BOOK_ID INTEGER NOT NULL,
                $COLUMN_COPY_NUMBER TEXT NOT NULL,
                $COLUMN_COPY_STATUS TEXT NOT NULL,
                $COLUMN_ADDED_DATE INTEGER NOT NULL,
                $COLUMN_LOCATION TEXT,
                $COLUMN_CONDITION TEXT DEFAULT 'Хорошее',
                FOREIGN KEY ($COLUMN_COPY_BOOK_ID) REFERENCES $TABLE_BOOKS($COLUMN_BOOK_ID) ON DELETE CASCADE,
                UNIQUE($COLUMN_COPY_BOOK_ID, $COLUMN_COPY_NUMBER)
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    private fun createReservationsTable(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_RESERVATIONS (
                $COLUMN_RESERVATION_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_RES_USER_ID INTEGER NOT NULL,
                $COLUMN_RES_BOOK_ID INTEGER NOT NULL,
                $COLUMN_RES_BOOK_COPY_ID INTEGER,
                $COLUMN_RESERVATION_DATE INTEGER NOT NULL,
                $COLUMN_PICKUP_DATE INTEGER,
                $COLUMN_RETURN_DATE INTEGER,
                $COLUMN_RES_STATUS TEXT NOT NULL,
                $COLUMN_RES_COPY_NUMBER TEXT,
                FOREIGN KEY ($COLUMN_RES_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID),
                FOREIGN KEY ($COLUMN_RES_BOOK_ID) REFERENCES $TABLE_BOOKS($COLUMN_BOOK_ID),
                FOREIGN KEY ($COLUMN_RES_BOOK_COPY_ID) REFERENCES $TABLE_BOOK_COPIES($COLUMN_COPY_ID)
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    private fun insertSampleData(db: SQLiteDatabase) {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        // Пользователи
        val users = listOf(
            User(1, "12345", "password123", "Иванов Иван Иванович", "ИТ-21", 2, UserRole.STUDENT, 0, 0),
            User(2, "67890", "student123", "Петрова Анна Сергеевна", "ИТ-22", 1, UserRole.STUDENT, 0, 0),
            User(3, "admin", "admin123", "Администратор Библиотеки", "Администрация", 0, UserRole.ADMIN, 0, 0),
            User(4, "teacher001", "teacher123", "Петрова Мария Сергеевна", "Преподаватели математики", 0, UserRole.TEACHER, 0, 0),
            User(5, "smithj", "math2024", "Смирнов Иван Петрович", "Кафедра информатики", 0, UserRole.TEACHER, 0, 0),
            User(6, "teacher", "teacher", "Тестовый Преподаватель", "Тестовая кафедра", 0, UserRole.TEACHER, 0, 0)
        )

        users.forEach { user ->
            val values = ContentValues().apply {
                put(COLUMN_STUDENT_ID, user.studentId)
                put(COLUMN_PASSWORD, user.password)
                put(COLUMN_FULL_NAME, user.fullName)
                put(COLUMN_USER_GROUP, user.group)
                put(COLUMN_COURSE, user.course)
                put(COLUMN_ROLE, user.role.name)
                put(COLUMN_CURRENT_BORROWED, user.currentBorrowedCount)
                put(COLUMN_CURRENT_RESERVATIONS, user.currentReservationsCount)
                put(COLUMN_STATUS, user.status.name)
                put(COLUMN_ARCHIVED_DATE, user.archivedDate)
            }
            db.insert(TABLE_USERS, null, values)
        }

        // Книги с копиями
        val books = listOf(
            Book(1, "Мастер и Маргарита", "Михаил Булгаков", 1967, "Художественная литература",
                "Роман", "Классика русской литературы.", null, BookStatus.AVAILABLE,
                MaterialType.BOOK, 3, 3),
            Book(2, "Преступление и наказание", "Фёдор Достоевский", 1866, "Художественная литература",
                "Роман", "Философский роман.", null, BookStatus.AVAILABLE,
                MaterialType.BOOK, 2, 2),
            Book(3, "Алгоритмы и структуры данных", "Томас Кормен", 2009, "Питер",
                "Учебник", "Основы алгоритмов.", null, BookStatus.AVAILABLE,
                MaterialType.TEXTBOOK, 5, 5),
            Book(4, "Физика для вузов", "Иванов Пётр Сергеевич", 2020, "Наука",
                "Учебник", "Учебник по физике.", null, BookStatus.UNAVAILABLE,
                MaterialType.TEXTBOOK, 0, 0),
            Book(5, "Научный журнал №1", "Разные авторы", 2023, "Научное издательство",
                "Наука", "Сборник статей.", null, BookStatus.IN_READING_ROOM,
                MaterialType.JOURNAL, 1, 0),
            Book(6, "Война и мир", "Лев Толстой", 1869, "Художественная литература",
                "Роман-эпопея", "Монументальное произведение.", null, BookStatus.AVAILABLE,
                MaterialType.BOOK, 4, 4)
        )

        books.forEach { book ->
            val values = ContentValues().apply {
                put(COLUMN_TITLE, book.title)
                put(COLUMN_AUTHOR, book.author)
                put(COLUMN_YEAR, book.year)
                put(COLUMN_PUBLISHER, book.publisher)
                put(COLUMN_GENRE, book.genre)
                put(COLUMN_DESCRIPTION, book.description)
                put(COLUMN_COVER_URL, book.coverUrl)
                put(COLUMN_BOOK_STATUS, book.status.name)
                put(COLUMN_TYPE, book.type.name)
                put(COLUMN_TOTAL_COPIES, book.totalCopies)
                put(COLUMN_AVAILABLE_COPIES, book.availableCopies)
            }
            val bookId = db.insert(TABLE_BOOKS, null, values)

            if (bookId != -1L && book.totalCopies > 0) {
                for (i in 1..book.totalCopies) {
                    val copyValues = ContentValues().apply {
                        put(COLUMN_COPY_BOOK_ID, bookId)
                        put(COLUMN_COPY_NUMBER, String.format("%03d", i))
                        put(COLUMN_COPY_STATUS,
                            if (book.status == BookStatus.IN_READING_ROOM) BookCopyStatus.IN_READING_ROOM.name
                            else BookCopyStatus.AVAILABLE.name)
                        put(COLUMN_ADDED_DATE, Date().time)
                        put(COLUMN_LOCATION, "Секция ${book.genre}, Полка ${i % 10}")
                    }
                    db.insert(TABLE_BOOK_COPIES, null, copyValues)
                }
            }
        }
    }

    // Вспомогательные методы Cursor
    private fun Cursor.getInt(columnName: String): Int {
        val columnIndex = this.getColumnIndex(columnName)
        return if (columnIndex != -1) this.getInt(columnIndex) else -1
    }

    private fun Cursor.getString(columnName: String): String {
        val columnIndex = this.getColumnIndex(columnName)
        return if (columnIndex != -1) this.getString(columnIndex) ?: "" else ""
    }

    private fun Cursor.getLong(columnName: String): Long {
        val columnIndex = this.getColumnIndex(columnName)
        return if (columnIndex != -1) this.getLong(columnIndex) else -1L
    }

    // === МЕТОДЫ ДЛЯ ПОЛЬЗОВАТЕЛЕЙ ===

    fun getAllUsers(): List<User> {
        return getUsers(null, null)
    }

    fun getActiveUsers(): List<User> {
        return getUsers("$COLUMN_STATUS = ?", arrayOf(UserStatus.ACTIVE.name))
    }

    fun getArchivedUsers(): List<User> {
        return getUsers("$COLUMN_STATUS = ?", arrayOf(UserStatus.ARCHIVED.name))
    }

    private fun getUsers(selection: String?, selectionArgs: Array<String>?): List<User> {
        val users = mutableListOf<User>()
        val db = readableDatabase
        val cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null)

        while (cursor.moveToNext()) {
            val roleStr = cursor.getString(COLUMN_ROLE)
            val statusStr = cursor.getString(COLUMN_STATUS)
            try {
                users.add(
                    User(
                        id = cursor.getInt(COLUMN_USER_ID),
                        studentId = cursor.getString(COLUMN_STUDENT_ID),
                        password = cursor.getString(COLUMN_PASSWORD),
                        fullName = cursor.getString(COLUMN_FULL_NAME),
                        group = cursor.getString(COLUMN_USER_GROUP),
                        course = cursor.getInt(COLUMN_COURSE),
                        role = UserRole.valueOf(roleStr),
                        currentBorrowedCount = cursor.getInt(COLUMN_CURRENT_BORROWED),
                        currentReservationsCount = cursor.getInt(COLUMN_CURRENT_RESERVATIONS),
                        status = UserStatus.valueOf(statusStr),
                        archivedDate = cursor.getString(COLUMN_ARCHIVED_DATE)
                    )
                )
            } catch (e: IllegalArgumentException) {
                continue
            }
        }
        cursor.close()
        return users
    }

    fun authenticateUser(studentId: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_STUDENT_ID = ? AND $COLUMN_PASSWORD = ? AND $COLUMN_STATUS = ?",
            arrayOf(studentId, password, UserStatus.ACTIVE.name),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val roleStr = cursor.getString(COLUMN_ROLE)
            val statusStr = cursor.getString(COLUMN_STATUS)
            try {
                User(
                    id = cursor.getInt(COLUMN_USER_ID),
                    studentId = cursor.getString(COLUMN_STUDENT_ID),
                    password = cursor.getString(COLUMN_PASSWORD),
                    fullName = cursor.getString(COLUMN_FULL_NAME),
                    group = cursor.getString(COLUMN_USER_GROUP),
                    course = cursor.getInt(COLUMN_COURSE),
                    role = UserRole.valueOf(roleStr),
                    currentBorrowedCount = cursor.getInt(COLUMN_CURRENT_BORROWED),
                    currentReservationsCount = cursor.getInt(COLUMN_CURRENT_RESERVATIONS),
                    status = UserStatus.valueOf(statusStr),
                    archivedDate = cursor.getString(COLUMN_ARCHIVED_DATE)
                )
            } catch (e: IllegalArgumentException) {
                null
            }
        } else {
            null
        }.also { cursor.close() }
    }

    fun getUserById(userId: Int): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId.toString()),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val roleStr = cursor.getString(COLUMN_ROLE)
            val statusStr = cursor.getString(COLUMN_STATUS)
            try {
                User(
                    id = cursor.getInt(COLUMN_USER_ID),
                    studentId = cursor.getString(COLUMN_STUDENT_ID),
                    password = cursor.getString(COLUMN_PASSWORD),
                    fullName = cursor.getString(COLUMN_FULL_NAME),
                    group = cursor.getString(COLUMN_USER_GROUP),
                    course = cursor.getInt(COLUMN_COURSE),
                    role = UserRole.valueOf(roleStr),
                    currentBorrowedCount = cursor.getInt(COLUMN_CURRENT_BORROWED),
                    currentReservationsCount = cursor.getInt(COLUMN_CURRENT_RESERVATIONS),
                    status = UserStatus.valueOf(statusStr),
                    archivedDate = cursor.getString(COLUMN_ARCHIVED_DATE)
                )
            } catch (e: IllegalArgumentException) {
                null
            }
        } else {
            null
        }.also { cursor.close() }
    }

    // МЕТОДЫ ДЛЯ АРХИВАЦИИ
    fun archiveStudent(userId: Int): Boolean {
        val db = writableDatabase
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val values = ContentValues().apply {
            put(COLUMN_STATUS, UserStatus.ARCHIVED.name)
            put(COLUMN_ARCHIVED_DATE, currentDate)
        }

        return db.update(
            TABLE_USERS,
            values,
            "$COLUMN_USER_ID = ? AND $COLUMN_STATUS = ?",
            arrayOf(userId.toString(), UserStatus.ACTIVE.name)
        ) > 0
    }

    fun restoreStudent(userId: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STATUS, UserStatus.ACTIVE.name)
            put(COLUMN_ARCHIVED_DATE, null as String?)
        }

        return db.update(
            TABLE_USERS,
            values,
            "$COLUMN_USER_ID = ? AND $COLUMN_STATUS = ?",
            arrayOf(userId.toString(), UserStatus.ARCHIVED.name)
        ) > 0
    }

    fun deleteStudent(userId: Int): Boolean {
        val db = writableDatabase
        return db.delete(
            TABLE_USERS,
            "$COLUMN_USER_ID = ? AND $COLUMN_STATUS = ?",
            arrayOf(userId.toString(), UserStatus.ARCHIVED.name)
        ) > 0
    }

    // НОВЫЙ МЕТОД: Обновление курсов студентов на новый учебный год
    fun updateStudentsForNewAcademicYear(): Pair<Int, Int> {
        val db = writableDatabase
        var updatedCount = 0
        var graduatedCount = 0

        db.beginTransaction()
        try {
            // Получаем всех активных студентов
            val cursor = db.query(
                TABLE_USERS,
                arrayOf(COLUMN_USER_ID, COLUMN_COURSE),
                "$COLUMN_ROLE = ? AND $COLUMN_STATUS = ?",
                arrayOf(UserRole.STUDENT.name, UserStatus.ACTIVE.name),
                null, null, null
            )

            while (cursor.moveToNext()) {
                val userId = cursor.getInt(COLUMN_USER_ID)
                val currentCourse = cursor.getInt(COLUMN_COURSE)

                if (currentCourse < 4) {
                    val newCourse = currentCourse + 1
                    val values = ContentValues().apply {
                        put(COLUMN_COURSE, newCourse)
                    }

                    val rowsAffected = db.update(
                        TABLE_USERS,
                        values,
                        "$COLUMN_USER_ID = ?",
                        arrayOf(userId.toString())
                    )

                    if (rowsAffected > 0) {
                        updatedCount++
                    }
                } else if (currentCourse == 4) {
                    // Архивируем выпускников
                    if (archiveStudent(userId)) {
                        graduatedCount++
                    }
                }
            }
            cursor.close()

            db.setTransactionSuccessful()
        } catch (e: Exception) {
            updatedCount = 0
            graduatedCount = 0
        } finally {
            db.endTransaction()
        }

        return Pair(updatedCount, graduatedCount)
    }

    // === ОСТАЛЬНЫЕ МЕТОДЫ (остаются без изменений, кроме getAllUsers) ===

    fun getAllBooks(): List<Book> {
        val books = mutableListOf<Book>()
        val db = readableDatabase
        val cursor = db.query(TABLE_BOOKS, null, null, null, null, null, null)

        while (cursor.moveToNext()) {
            books.add(
                Book(
                    id = cursor.getInt(COLUMN_BOOK_ID),
                    title = cursor.getString(COLUMN_TITLE),
                    author = cursor.getString(COLUMN_AUTHOR),
                    year = cursor.getInt(COLUMN_YEAR),
                    publisher = cursor.getString(COLUMN_PUBLISHER),
                    genre = cursor.getString(COLUMN_GENRE),
                    description = cursor.getString(COLUMN_DESCRIPTION),
                    coverUrl = cursor.getString(COLUMN_COVER_URL),
                    status = BookStatus.valueOf(cursor.getString(COLUMN_BOOK_STATUS)),
                    type = MaterialType.valueOf(cursor.getString(COLUMN_TYPE)),
                    totalCopies = cursor.getInt(COLUMN_TOTAL_COPIES),
                    availableCopies = cursor.getInt(COLUMN_AVAILABLE_COPIES)
                )
            )
        }
        cursor.close()
        return books
    }

    fun getBookById(bookId: Int): Book? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BOOKS,
            null,
            "$COLUMN_BOOK_ID = ?",
            arrayOf(bookId.toString()),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            Book(
                id = cursor.getInt(COLUMN_BOOK_ID),
                title = cursor.getString(COLUMN_TITLE),
                author = cursor.getString(COLUMN_AUTHOR),
                year = cursor.getInt(COLUMN_YEAR),
                publisher = cursor.getString(COLUMN_PUBLISHER),
                genre = cursor.getString(COLUMN_GENRE),
                description = cursor.getString(COLUMN_DESCRIPTION),
                coverUrl = cursor.getString(COLUMN_COVER_URL),
                status = BookStatus.valueOf(cursor.getString(COLUMN_BOOK_STATUS)),
                type = MaterialType.valueOf(cursor.getString(COLUMN_TYPE)),
                totalCopies = cursor.getInt(COLUMN_TOTAL_COPIES),
                availableCopies = cursor.getInt(COLUMN_AVAILABLE_COPIES)
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun searchBooksAdvanced(query: String): List<Book> {
        if (query.isEmpty()) return getAllBooks()

        val words = query.split("\\s+".toRegex()).filter { it.isNotBlank() }
        if (words.isEmpty()) return getAllBooks()

        val db = readableDatabase
        val books = mutableListOf<Book>()

        val selectionBuilder = StringBuilder()
        val selectionArgs = mutableListOf<String>()

        for ((index, word) in words.withIndex()) {
            if (index > 0) {
                selectionBuilder.append(" AND ")
            }

            val likePattern = "%${word.lowercase()}%"
            val transliteratedPattern = "%${transliterateForSearch(word).lowercase()}%"

            selectionBuilder.append("""
                (LOWER($COLUMN_TITLE) LIKE ? OR 
                LOWER($COLUMN_AUTHOR) LIKE ? OR 
                LOWER($COLUMN_GENRE) LIKE ? OR 
                LOWER($COLUMN_DESCRIPTION) LIKE ? OR 
                LOWER($COLUMN_PUBLISHER) LIKE ? OR
                LOWER($COLUMN_TITLE) LIKE ? OR 
                LOWER($COLUMN_AUTHOR) LIKE ? OR 
                LOWER($COLUMN_GENRE) LIKE ? OR 
                LOWER($COLUMN_DESCRIPTION) LIKE ? OR 
                LOWER($COLUMN_PUBLISHER) LIKE ?)
            """.trimIndent())

            repeat(5) { selectionArgs.add(likePattern) }
            repeat(5) { selectionArgs.add(transliteratedPattern) }
        }

        val cursor = db.query(
            TABLE_BOOKS,
            null,
            selectionBuilder.toString(),
            selectionArgs.toTypedArray(),
            null, null, null
        )

        while (cursor.moveToNext()) {
            books.add(
                Book(
                    id = cursor.getInt(COLUMN_BOOK_ID),
                    title = cursor.getString(COLUMN_TITLE),
                    author = cursor.getString(COLUMN_AUTHOR),
                    year = cursor.getInt(COLUMN_YEAR),
                    publisher = cursor.getString(COLUMN_PUBLISHER),
                    genre = cursor.getString(COLUMN_GENRE),
                    description = cursor.getString(COLUMN_DESCRIPTION),
                    coverUrl = cursor.getString(COLUMN_COVER_URL),
                    status = BookStatus.valueOf(cursor.getString(COLUMN_BOOK_STATUS)),
                    type = MaterialType.valueOf(cursor.getString(COLUMN_TYPE)),
                    totalCopies = cursor.getInt(COLUMN_TOTAL_COPIES),
                    availableCopies = cursor.getInt(COLUMN_AVAILABLE_COPIES)
                )
            )
        }
        cursor.close()

        return books.distinctBy { it.id }
    }

    private fun transliterateForSearch(text: String): String {
        val input = text.lowercase()
        val result = StringBuilder()

        for (i in input.indices) {
            val char = input[i]
            val translit = TRANSLIT_MAP[char]

            if (translit != null) {
                result.append(translit)
            } else {
                result.append(char)
            }
        }

        return result.toString()
    }

    // === МЕТОДЫ ДЛЯ КОПИЙ КНИГ ===

    fun getAvailableBookCopy(bookId: Int): BookCopy? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BOOK_COPIES,
            null,
            "$COLUMN_COPY_BOOK_ID = ? AND $COLUMN_COPY_STATUS = ?",
            arrayOf(bookId.toString(), BookCopyStatus.AVAILABLE.name),
            null, null, "1"
        )

        return if (cursor.moveToFirst()) {
            BookCopy(
                id = cursor.getInt(COLUMN_COPY_ID),
                bookId = cursor.getInt(COLUMN_COPY_BOOK_ID),
                copyNumber = cursor.getString(COLUMN_COPY_NUMBER),
                status = BookCopyStatus.valueOf(cursor.getString(COLUMN_COPY_STATUS)),
                addedDate = Date(cursor.getLong(COLUMN_ADDED_DATE)),
                location = cursor.getString(COLUMN_LOCATION),
                condition = cursor.getString(COLUMN_CONDITION)
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun updateBookCopyStatus(copyId: Int, newStatus: BookCopyStatus): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_COPY_STATUS, newStatus.name)
        }

        return db.update(
            TABLE_BOOK_COPIES,
            values,
            "$COLUMN_COPY_ID = ?",
            arrayOf(copyId.toString())
        ) > 0
    }

    fun getBookCopiesCount(bookId: Int, status: BookCopyStatus? = null): Int {
        val db = readableDatabase
        val whereClause = if (status != null) {
            "$COLUMN_COPY_BOOK_ID = ? AND $COLUMN_COPY_STATUS = ?"
        } else {
            "$COLUMN_COPY_BOOK_ID = ?"
        }
        val whereArgs = if (status != null) {
            arrayOf(bookId.toString(), status.name)
        } else {
            arrayOf(bookId.toString())
        }

        val cursor = db.query(
            TABLE_BOOK_COPIES,
            arrayOf("COUNT(*)"),
            whereClause,
            whereArgs,
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            cursor.getInt(0)
        } else {
            0
        }.also { cursor.close() }
    }

    fun getBookCopies(bookId: Int): List<BookCopy> {
        val copies = mutableListOf<BookCopy>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_BOOK_COPIES,
            null,
            "$COLUMN_COPY_BOOK_ID = ?",
            arrayOf(bookId.toString()),
            null, null, COLUMN_COPY_NUMBER
        )

        while (cursor.moveToNext()) {
            copies.add(
                BookCopy(
                    id = cursor.getInt(COLUMN_COPY_ID),
                    bookId = cursor.getInt(COLUMN_COPY_BOOK_ID),
                    copyNumber = cursor.getString(COLUMN_COPY_NUMBER),
                    status = BookCopyStatus.valueOf(cursor.getString(COLUMN_COPY_STATUS)),
                    addedDate = Date(cursor.getLong(COLUMN_ADDED_DATE)),
                    location = cursor.getString(COLUMN_LOCATION),
                    condition = cursor.getString(COLUMN_CONDITION)
                )
            )
        }
        cursor.close()
        return copies
    }

    // === МЕТОДЫ ДЛЯ БРОНИРОВАНИЙ ===

    fun createReservation(userId: Int, bookId: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val book = getBookById(bookId)
            if (book == null || book.availableCopies <= 0) {
                return false
            }

            val user = getUserById(userId)
            if (user == null || user.status != UserStatus.ACTIVE) return false

            val userReservations = getUserReservations(userId)
            val activeReservations = userReservations.count {
                it.status == ReservationStatus.RESERVED ||
                        it.status == ReservationStatus.READY_FOR_PICKUP ||
                        it.status == ReservationStatus.BORROWED
            }

            if (activeReservations >= user.role.maxReservations) {
                return false
            }

            if (user.role == UserRole.STUDENT) {
                val borrowedCount = userReservations.count {
                    it.status == ReservationStatus.BORROWED
                }
                if (borrowedCount >= user.role.maxBorrowedCopies) {
                    return false
                }
            }

            val availableCopy = getAvailableBookCopy(bookId)
            if (availableCopy == null) {
                return false
            }

            val reservationValues = ContentValues().apply {
                put(COLUMN_RES_USER_ID, userId)
                put(COLUMN_RES_BOOK_ID, bookId)
                put(COLUMN_RES_BOOK_COPY_ID, availableCopy.id)
                put(COLUMN_RESERVATION_DATE, Date().time)
                put(COLUMN_RES_STATUS, ReservationStatus.RESERVED.name)
                put(COLUMN_RES_COPY_NUMBER, availableCopy.copyNumber)
            }

            val reservationId = db.insert(TABLE_RESERVATIONS, null, reservationValues)
            if (reservationId == -1L) return false

            val copyUpdated = updateBookCopyStatus(availableCopy.id, BookCopyStatus.RESERVED)
            if (!copyUpdated) {
                db.delete(TABLE_RESERVATIONS, "$COLUMN_RESERVATION_ID = ?",
                    arrayOf(reservationId.toString()))
                return false
            }

            val bookValues = ContentValues().apply {
                put(COLUMN_AVAILABLE_COPIES, book.availableCopies - 1)
                put(COLUMN_BOOK_STATUS,
                    when {
                        book.availableCopies - 1 == 0 -> BookStatus.UNAVAILABLE.name
                        book.availableCopies - 1 <= 2 -> BookStatus.LIMITED.name
                        else -> BookStatus.AVAILABLE.name
                    })
            }

            db.update(
                TABLE_BOOKS,
                bookValues,
                "$COLUMN_BOOK_ID = ?",
                arrayOf(bookId.toString())
            )

            val userValues = ContentValues().apply {
                put(COLUMN_CURRENT_RESERVATIONS, user.currentReservationsCount + 1)
            }
            db.update(
                TABLE_USERS,
                userValues,
                "$COLUMN_USER_ID = ?",
                arrayOf(userId.toString())
            )

            db.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    fun getUserReservations(userId: Int): List<Reservation> {
        val reservations = mutableListOf<Reservation>()
        val db = readableDatabase

        val query = """
            SELECT r.*, b.$COLUMN_TITLE 
            FROM $TABLE_RESERVATIONS r 
            JOIN $TABLE_BOOKS b ON r.$COLUMN_RES_BOOK_ID = b.$COLUMN_BOOK_ID 
            WHERE r.$COLUMN_RES_USER_ID = ?
            ORDER BY r.$COLUMN_RESERVATION_DATE DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(userId.toString()))

        while (cursor.moveToNext()) {
            val pickupDate = cursor.getLong(COLUMN_PICKUP_DATE)
            val returnDate = cursor.getLong(COLUMN_RETURN_DATE)

            reservations.add(
                Reservation(
                    id = cursor.getInt(COLUMN_RESERVATION_ID),
                    userId = cursor.getInt(COLUMN_RES_USER_ID),
                    bookId = cursor.getInt(COLUMN_RES_BOOK_ID),
                    bookCopyId = cursor.getInt(COLUMN_RES_BOOK_COPY_ID).takeIf { it > 0 },
                    bookTitle = cursor.getString(COLUMN_TITLE),
                    reservationDate = Date(cursor.getLong(COLUMN_RESERVATION_DATE)),
                    pickupDate = if (pickupDate > 0) Date(pickupDate) else null,
                    returnDate = if (returnDate > 0) Date(returnDate) else null,
                    status = ReservationStatus.valueOf(cursor.getString(COLUMN_RES_STATUS)),
                    copyNumber = cursor.getString(COLUMN_RES_COPY_NUMBER)
                )
            )
        }
        cursor.close()
        return reservations
    }

    fun getAllReservations(): List<Reservation> {
        val reservations = mutableListOf<Reservation>()
        val db = readableDatabase

        val query = """
            SELECT r.*, b.$COLUMN_TITLE, u.$COLUMN_FULL_NAME
            FROM $TABLE_RESERVATIONS r 
            JOIN $TABLE_BOOKS b ON r.$COLUMN_RES_BOOK_ID = b.$COLUMN_BOOK_ID 
            JOIN $TABLE_USERS u ON r.$COLUMN_RES_USER_ID = u.$COLUMN_USER_ID
            ORDER BY r.$COLUMN_RESERVATION_DATE DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, null)

        while (cursor.moveToNext()) {
            val pickupDate = cursor.getLong(COLUMN_PICKUP_DATE)
            val returnDate = cursor.getLong(COLUMN_RETURN_DATE)

            reservations.add(
                Reservation(
                    id = cursor.getInt(COLUMN_RESERVATION_ID),
                    userId = cursor.getInt(COLUMN_RES_USER_ID),
                    bookId = cursor.getInt(COLUMN_RES_BOOK_ID),
                    bookCopyId = cursor.getInt(COLUMN_RES_BOOK_COPY_ID).takeIf { it > 0 },
                    bookTitle = cursor.getString(COLUMN_TITLE),
                    reservationDate = Date(cursor.getLong(COLUMN_RESERVATION_DATE)),
                    pickupDate = if (pickupDate > 0) Date(pickupDate) else null,
                    returnDate = if (returnDate > 0) Date(returnDate) else null,
                    status = ReservationStatus.valueOf(cursor.getString(COLUMN_RES_STATUS)),
                    copyNumber = cursor.getString(COLUMN_RES_COPY_NUMBER)
                )
            )
        }
        cursor.close()
        return reservations
    }

    fun updateReservationStatus(reservationId: Int, newStatus: ReservationStatus): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_RES_STATUS, newStatus.name)
        }

        val rowsAffected = db.update(
            TABLE_RESERVATIONS,
            values,
            "$COLUMN_RESERVATION_ID = ?",
            arrayOf(reservationId.toString())
        )

        return rowsAffected > 0
    }

    fun deleteReservation(reservationId: Int): Boolean {
        val db = writableDatabase

        val cursor = db.query(
            TABLE_RESERVATIONS,
            arrayOf(COLUMN_RES_BOOK_COPY_ID, COLUMN_RES_BOOK_ID),
            "$COLUMN_RESERVATION_ID = ?",
            arrayOf(reservationId.toString()),
            null, null, null
        )

        val bookCopyId = if (cursor.moveToFirst()) {
            cursor.getInt(COLUMN_RES_BOOK_COPY_ID)
        } else {
            -1
        }
        val bookId = if (cursor.moveToFirst()) {
            cursor.getInt(COLUMN_RES_BOOK_ID)
        } else {
            -1
        }.also { cursor.close() }

        if (bookId == -1) return false

        val deletedRows = db.delete(
            TABLE_RESERVATIONS,
            "$COLUMN_RESERVATION_ID = ?",
            arrayOf(reservationId.toString())
        )

        if (deletedRows > 0 && bookCopyId != -1) {
            updateBookCopyStatus(bookCopyId, BookCopyStatus.AVAILABLE)
            updateBookAvailability(bookId)
        }

        return deletedRows > 0
    }

    // === МЕТОДЫ ДЛЯ АДМИНИСТРАТОРА ===

    fun addNewBook(book: Book): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put(COLUMN_TITLE, book.title)
                put(COLUMN_AUTHOR, book.author)
                put(COLUMN_YEAR, book.year)
                put(COLUMN_PUBLISHER, book.publisher)
                put(COLUMN_GENRE, book.genre)
                put(COLUMN_DESCRIPTION, book.description)
                put(COLUMN_COVER_URL, book.coverUrl)
                put(COLUMN_BOOK_STATUS, book.status.name)
                put(COLUMN_TYPE, book.type.name)
                put(COLUMN_TOTAL_COPIES, book.totalCopies)
                put(COLUMN_AVAILABLE_COPIES, book.availableCopies)
            }

            val bookId = db.insert(TABLE_BOOKS, null, values)
            if (bookId == -1L) return false

            if (book.totalCopies > 0) {
                for (i in 1..book.totalCopies) {
                    val copyValues = ContentValues().apply {
                        put(COLUMN_COPY_BOOK_ID, bookId)
                        put(COLUMN_COPY_NUMBER, String.format("%03d", i))
                        put(COLUMN_COPY_STATUS, BookCopyStatus.AVAILABLE.name)
                        put(COLUMN_ADDED_DATE, Date().time)
                        put(COLUMN_LOCATION, "Новая поступление")
                    }
                    db.insert(TABLE_BOOK_COPIES, null, copyValues)
                }
            }

            db.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    fun updateBook(book: Book): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val currentBook = getBookById(book.id)
            if (currentBook == null) return false

            if (book.totalCopies < currentBook.totalCopies) {
                val copiesToDelete = currentBook.totalCopies - book.totalCopies
                val cursor = db.query(
                    TABLE_BOOK_COPIES,
                    arrayOf(COLUMN_COPY_ID),
                    "$COLUMN_COPY_BOOK_ID = ? AND $COLUMN_COPY_STATUS = ?",
                    arrayOf(book.id.toString(), BookCopyStatus.AVAILABLE.name),
                    null, null, "$COLUMN_COPY_ID DESC",
                    copiesToDelete.toString()
                )

                val copyIdsToDelete = mutableListOf<Int>()
                while (cursor.moveToNext()) {
                    copyIdsToDelete.add(cursor.getInt(COLUMN_COPY_ID))
                }
                cursor.close()

                copyIdsToDelete.forEach { copyId ->
                    db.delete(
                        TABLE_BOOK_COPIES,
                        "$COLUMN_COPY_ID = ?",
                        arrayOf(copyId.toString())
                    )
                }
            }

            val values = ContentValues().apply {
                put(COLUMN_TITLE, book.title)
                put(COLUMN_AUTHOR, book.author)
                put(COLUMN_YEAR, book.year)
                put(COLUMN_PUBLISHER, book.publisher)
                put(COLUMN_GENRE, book.genre)
                put(COLUMN_DESCRIPTION, book.description)
                put(COLUMN_COVER_URL, book.coverUrl)
                put(COLUMN_BOOK_STATUS, book.status.name)
                put(COLUMN_TYPE, book.type.name)
                put(COLUMN_TOTAL_COPIES, book.totalCopies)
                put(COLUMN_AVAILABLE_COPIES, book.availableCopies)
            }

            val rowsAffected = db.update(
                TABLE_BOOKS,
                values,
                "$COLUMN_BOOK_ID = ?",
                arrayOf(book.id.toString())
            )

            if (book.totalCopies > currentBook.totalCopies) {
                val copiesToAdd = book.totalCopies - currentBook.totalCopies
                for (i in 1..copiesToAdd) {
                    val copyNumber = currentBook.totalCopies + i
                    val copyValues = ContentValues().apply {
                        put(COLUMN_COPY_BOOK_ID, book.id)
                        put(COLUMN_COPY_NUMBER, String.format("%03d", copyNumber))
                        put(COLUMN_COPY_STATUS, BookCopyStatus.AVAILABLE.name)
                        put(COLUMN_ADDED_DATE, Date().time)
                        put(COLUMN_LOCATION, "Новая поступление")
                    }
                    db.insert(TABLE_BOOK_COPIES, null, copyValues)
                }
            }

            db.setTransactionSuccessful()
            return rowsAffected > 0
        } catch (e: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    fun deleteBook(bookId: Int): Boolean {
        val db = writableDatabase

        val cursor = db.query(
            TABLE_RESERVATIONS,
            arrayOf(COLUMN_RESERVATION_ID),
            "$COLUMN_RES_BOOK_ID = ? AND $COLUMN_RES_STATUS IN (?, ?, ?)",
            arrayOf(
                bookId.toString(),
                ReservationStatus.RESERVED.name,
                ReservationStatus.READY_FOR_PICKUP.name,
                ReservationStatus.BORROWED.name
            ),
            null, null, null
        )

        val hasActiveReservations = cursor.count > 0
        cursor.close()

        if (hasActiveReservations) {
            return false
        }

        db.delete(
            TABLE_RESERVATIONS,
            "$COLUMN_RES_BOOK_ID = ?",
            arrayOf(bookId.toString())
        )

        db.delete(
            TABLE_BOOK_COPIES,
            "$COLUMN_COPY_BOOK_ID = ?",
            arrayOf(bookId.toString())
        )

        val deletedRows = db.delete(
            TABLE_BOOKS,
            "$COLUMN_BOOK_ID = ?",
            arrayOf(bookId.toString())
        )

        return deletedRows > 0
    }

    private fun updateBookAvailability(bookId: Int) {
        val db = writableDatabase
        val availableCopies = getBookCopiesCount(bookId, BookCopyStatus.AVAILABLE)

        val values = ContentValues().apply {
            put(COLUMN_AVAILABLE_COPIES, availableCopies)
            put(COLUMN_BOOK_STATUS,
                when {
                    availableCopies == 0 -> BookStatus.UNAVAILABLE.name
                    availableCopies <= 2 -> BookStatus.LIMITED.name
                    else -> BookStatus.AVAILABLE.name
                })
        }

        db.update(
            TABLE_BOOKS,
            values,
            "$COLUMN_BOOK_ID = ?",
            arrayOf(bookId.toString())
        )
    }

    fun returnBookCopy(copyId: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cursor = db.query(
                TABLE_BOOK_COPIES,
                arrayOf(COLUMN_COPY_BOOK_ID),
                "$COLUMN_COPY_ID = ?",
                arrayOf(copyId.toString()),
                null, null, null
            )

            val bookId = if (cursor.moveToFirst()) {
                cursor.getInt(COLUMN_COPY_BOOK_ID)
            } else {
                -1
            }
            cursor.close()

            if (bookId == -1) return false

            val copyUpdated = updateBookCopyStatus(copyId, BookCopyStatus.AVAILABLE)
            if (!copyUpdated) return false

            updateBookAvailability(bookId)

            db.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }
}