package com.schoollibrary.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.schoollibrary.R
import com.schoollibrary.adapter.BookManagementAdapter
import com.schoollibrary.database.DatabaseHelper
import com.schoollibrary.databinding.FragmentBooksManagementBinding
import com.schoollibrary.model.Book
import com.schoollibrary.model.BookStatus
import com.schoollibrary.model.MaterialType

class BooksManagementFragment : Fragment() {

    private var _binding: FragmentBooksManagementBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var bookAdapter: BookManagementAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBooksManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())

        binding.btnBackToAdmin.setOnClickListener {
            requireActivity().onBackPressed()
        }

        setupRecyclerView()
        loadBooks()

        binding.btnAddBook.setOnClickListener {
            showAddBookDialog()
        }

        binding.etSearchBook.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val query = binding.etSearchBook.text.toString()
                searchBooks(query)
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupRecyclerView() {
        bookAdapter = BookManagementAdapter(
            books = emptyList(),
            onEditClick = { book -> showEditBookDialog(book) },
            onDeleteClick = { book -> deleteBook(book) },
            onViewCopiesClick = { book -> showManageCopiesDialog(book) } // ДОБАВЛЕН НОВЫЙ ПАРАМЕТР
        )

        binding.rvBooks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = bookAdapter
        }
    }

    private fun loadBooks() {
        val books = dbHelper.getAllBooks()
        bookAdapter.updateBooks(books)
    }

    private fun searchBooks(query: String) {
        // Используем улучшенный поиск из DatabaseHelper с поддержкой транслитерации
        val filteredBooks = if (query.isNotEmpty()) {
            dbHelper.searchBooksAdvanced(query)
        } else {
            dbHelper.getAllBooks()
        }
        bookAdapter.updateBooks(filteredBooks)
    }

    private fun showAddBookDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_book, null)

        val etTitle: EditText = dialogView.findViewById(R.id.dialogEtTitle)
        val etAuthor: EditText = dialogView.findViewById(R.id.dialogEtAuthor)
        val etYear: EditText = dialogView.findViewById(R.id.dialogEtYear)
        val etPublisher: EditText = dialogView.findViewById(R.id.dialogEtPublisher)
        val etGenre: EditText = dialogView.findViewById(R.id.dialogEtGenre)
        val etDescription: EditText = dialogView.findViewById(R.id.dialogEtDescription)
        val spinnerStatus: Spinner = dialogView.findViewById(R.id.dialogSpinnerStatus)
        val spinnerType: Spinner = dialogView.findViewById(R.id.dialogSpinnerType)

        val statuses = BookStatus.values().map { it.name }
        val types = MaterialType.values().map { it.name }

        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statuses)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStatus.adapter = statusAdapter

        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, types)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerType.adapter = typeAdapter

        AlertDialog.Builder(requireContext())
            .setTitle("Добавить книгу")
            .setView(dialogView)
            .setPositiveButton("Добавить") { dialog, _ ->
                val title = etTitle.text.toString()
                val author = etAuthor.text.toString()
                val year = etYear.text.toString().toIntOrNull() ?: 2023
                val publisher = etPublisher.text.toString()
                val genre = etGenre.text.toString()
                val description = etDescription.text.toString()
                val status = BookStatus.valueOf(spinnerStatus.selectedItem.toString())
                val type = MaterialType.valueOf(spinnerType.selectedItem.toString())

                if (title.isBlank() || author.isBlank() || publisher.isBlank() || genre.isBlank()) {
                    Toast.makeText(requireContext(), "Заполните все обязательные поля", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newBook = Book(
                    id = 0,
                    title = title,
                    author = author,
                    year = year,
                    publisher = publisher,
                    genre = genre,
                    description = description,
                    coverUrl = null,
                    status = status,
                    type = type
                )

                val success = dbHelper.addNewBook(newBook)
                if (success) {
                    Toast.makeText(requireContext(), "Книга добавлена", Toast.LENGTH_SHORT).show()
                    loadBooks()
                } else {
                    Toast.makeText(requireContext(), "Ошибка добавления книги", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showEditBookDialog(book: Book) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_book, null)

        val etTitle: EditText = dialogView.findViewById(R.id.dialogEtTitle)
        val etAuthor: EditText = dialogView.findViewById(R.id.dialogEtAuthor)
        val etYear: EditText = dialogView.findViewById(R.id.dialogEtYear)
        val etPublisher: EditText = dialogView.findViewById(R.id.dialogEtPublisher)
        val etGenre: EditText = dialogView.findViewById(R.id.dialogEtGenre)
        val etDescription: EditText = dialogView.findViewById(R.id.dialogEtDescription)
        val spinnerStatus: Spinner = dialogView.findViewById(R.id.dialogSpinnerStatus)
        val spinnerType: Spinner = dialogView.findViewById(R.id.dialogSpinnerType)

        etTitle.setText(book.title)
        etAuthor.setText(book.author)
        etYear.setText(book.year.toString())
        etPublisher.setText(book.publisher)
        etGenre.setText(book.genre)
        etDescription.setText(book.description)

        val statuses = BookStatus.values().map { it.name }
        val types = MaterialType.values().map { it.name }

        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statuses)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStatus.adapter = statusAdapter
        spinnerStatus.setSelection(statuses.indexOf(book.status.name))

        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, types)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerType.adapter = typeAdapter
        spinnerType.setSelection(types.indexOf(book.type.name))

        AlertDialog.Builder(requireContext())
            .setTitle("Редактировать книгу")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { dialog, _ ->
                val updatedBook = book.copy(
                    title = etTitle.text.toString(),
                    author = etAuthor.text.toString(),
                    year = etYear.text.toString().toIntOrNull() ?: book.year,
                    publisher = etPublisher.text.toString(),
                    genre = etGenre.text.toString(),
                    description = etDescription.text.toString(),
                    status = BookStatus.valueOf(spinnerStatus.selectedItem.toString()),
                    type = MaterialType.valueOf(spinnerType.selectedItem.toString())
                )

                val success = dbHelper.updateBook(updatedBook)
                if (success) {
                    Toast.makeText(requireContext(), "Книга обновлена", Toast.LENGTH_SHORT).show()
                    loadBooks()
                } else {
                    Toast.makeText(requireContext(), "Ошибка обновления", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deleteBook(book: Book) {
        AlertDialog.Builder(requireContext())
            .setTitle("Удаление книги")
            .setMessage("Вы уверены, что хотите удалить книгу \"${book.title}\"?")
            .setPositiveButton("Удалить") { dialog, _ ->
                val success = dbHelper.deleteBook(book.id)
                if (success) {
                    Toast.makeText(requireContext(), "Книга удалена", Toast.LENGTH_SHORT).show()
                    loadBooks()
                } else {
                    Toast.makeText(requireContext(),
                        "Нельзя удалить книгу с активными бронированиями",
                        Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // НОВЫЙ МЕТОД ДЛЯ УПРАВЛЕНИЯ КОПИЯМИ (добавляется в соответствии с параметром адаптера)
    private fun showManageCopiesDialog(book: Book) {
        Toast.makeText(
            requireContext(),
            "Управление копиями книги: ${book.title}",
            Toast.LENGTH_SHORT
        ).show()
        // Здесь можно добавить диалог для управления копиями книги
        // Например, показать список всех копий с возможностью добавления/удаления
    }
}