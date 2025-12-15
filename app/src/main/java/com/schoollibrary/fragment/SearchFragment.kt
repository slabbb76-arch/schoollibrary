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
import com.schoollibrary.model.BookStatus

class SearchFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etSearch: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var bookAdapter: BookAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        dbHelper = DatabaseHelper(requireContext())
        etSearch = view.findViewById(R.id.etSearch)
        recyclerView = view.findViewById(R.id.rvSearchResults)

        setupRecyclerView()
        setupSearch()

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

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                performSearch(s.toString())
            }
        })
    }

    private fun performSearch(query: String) {
        if (query.isNotEmpty()) {
            // Используем улучшенный поиск из DatabaseHelper с поддержкой транслитерации
            val results = dbHelper.searchBooksAdvanced(query)
            bookAdapter.updateBooks(results)

            // Показываем сообщение, если результатов нет
            if (results.isEmpty()) {
                showNoResultsMessage(query)
            }
        } else {
            bookAdapter.updateBooks(emptyList())
        }
    }

    private fun showNoResultsMessage(query: String) {
        // Можно добавить TextView для отображения сообщения "Ничего не найдено"
        // Временное решение - Toast
        Toast.makeText(
            requireContext(),
            "По запросу \"$query\" ничего не найдено",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun reserveBook(book: Book) {
        val sharedPref = requireActivity().getSharedPreferences("app_prefs", 0)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId != -1) {
            when (book.status) {
                BookStatus.AVAILABLE -> {
                    val success = dbHelper.createReservation(userId, book.id)
                    if (success) {
                        Toast.makeText(requireContext(), "Книга успешно забронирована!", Toast.LENGTH_SHORT).show()
                        // Обновляем результаты поиска после бронирования
                        performSearch(etSearch.text.toString())
                    } else {
                        Toast.makeText(requireContext(), "Ошибка при бронировании", Toast.LENGTH_SHORT).show()
                    }
                }
                BookStatus.LIMITED -> {
                    val success = dbHelper.createReservation(userId, book.id)
                    if (success) {
                        Toast.makeText(requireContext(), "Книга успешно забронирована! (последние экземпляры)", Toast.LENGTH_SHORT).show()
                        performSearch(etSearch.text.toString())
                    } else {
                        Toast.makeText(requireContext(), "Ошибка при бронировании", Toast.LENGTH_SHORT).show()
                    }
                }
                BookStatus.UNAVAILABLE -> {
                    Toast.makeText(requireContext(), "Нет доступных копий для бронирования", Toast.LENGTH_SHORT).show()
                }
                BookStatus.IN_READING_ROOM -> {
                    Toast.makeText(requireContext(), "Книга доступна только в читальном зале", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(requireContext(), "Пользователь не авторизован", Toast.LENGTH_SHORT).show()
        }
    }

    // Опционально: добавляем метод для очистки поиска при скрытии фрагмента
    override fun onPause() {
        super.onPause()
        etSearch.text.clear()
    }

    // Опционально: фокус на поле поиска при возвращении к фрагменту
    override fun onResume() {
        super.onResume()
        etSearch.requestFocus()
    }
}