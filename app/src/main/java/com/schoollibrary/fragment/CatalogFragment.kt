package com.schoollibrary.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.schoollibrary.R
import com.schoollibrary.adapter.BookAdapter
import com.schoollibrary.database.DatabaseHelper
import com.schoollibrary.model.Book
import com.schoollibrary.model.UserRole

class CatalogFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etSearchCatalog: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var bookAdapter: BookAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_catalog, container, false)

        dbHelper = DatabaseHelper(requireContext())
        etSearchCatalog = view.findViewById(R.id.etSearchCatalog)
        recyclerView = view.findViewById(R.id.rvBooks)

        setupRecyclerView()
        loadBooks()

        etSearchCatalog.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = etSearchCatalog.text.toString()
                if (query.isNotEmpty()) {
                    val results = dbHelper.searchBooksAdvanced(query)
                    bookAdapter.updateBooks(results)
                } else {
                    loadBooks()
                }
            }
        })

        return view
    }

    private fun setupRecyclerView() {
        bookAdapter = BookAdapter(emptyList()) { book ->
            reserveBook(book)
        }

        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = bookAdapter
        }
    }

    private fun loadBooks() {
        val books = dbHelper.getAllBooks()
        bookAdapter.updateBooks(books)
    }

    private fun reserveBook(book: Book) {
        val sharedPref = requireActivity().getSharedPreferences("app_prefs", 0)
        val userId = sharedPref.getInt("user_id", -1)
        val userRoleStr = sharedPref.getString("user_role", UserRole.STUDENT.name)
        val userRole = UserRole.valueOf(userRoleStr ?: UserRole.STUDENT.name)

        if (userId != -1) {
            // Проверяем лимиты для студентов
            if (userRole == UserRole.STUDENT) {
                val userReservations = dbHelper.getUserReservations(userId)
                val borrowedCount = userReservations.count {
                    it.status == com.schoollibrary.model.ReservationStatus.BORROWED
                }

                if (borrowedCount >= userRole.maxBorrowedCopies) {
                    Toast.makeText(
                        requireContext(),
                        "Студент может брать только ${userRole.maxBorrowedCopies} копию одновременно",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
            }

            // Проверяем доступность копий
            if (book.availableCopies <= 0) {
                Toast.makeText(
                    requireContext(),
                    "Нет доступных копий. Все ${book.totalCopies} копий заняты",
                    Toast.LENGTH_LONG
                ).show()
                return
            }

            // Создаем бронирование
            val success = dbHelper.createReservation(userId, book.id)
            if (success) {
                Toast.makeText(requireContext(), "Книга успешно забронирована!", Toast.LENGTH_SHORT).show()
                // Обновляем список с учетом текущего поиска
                val query = etSearchCatalog.text.toString()
                if (query.isNotEmpty()) {
                    val results = dbHelper.searchBooksAdvanced(query)
                    bookAdapter.updateBooks(results)
                } else {
                    loadBooks()
                }
            } else {
                // Проверяем причину ошибки
                val user = dbHelper.getUserById(userId)
                if (user != null) {
                    val userReservations = dbHelper.getUserReservations(userId)
                    val activeReservations = userReservations.count {
                        it.status == com.schoollibrary.model.ReservationStatus.RESERVED ||
                                it.status == com.schoollibrary.model.ReservationStatus.BORROWED
                    }

                    if (activeReservations >= user.role.maxReservations) {
                        Toast.makeText(
                            requireContext(),
                            "Достигнут лимит бронирований: ${user.role.maxReservations}",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(requireContext(), "Ошибка при бронировании", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "Ошибка при бронировании", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(requireContext(), "Пользователь не авторизован", Toast.LENGTH_SHORT).show()
        }
    }
}