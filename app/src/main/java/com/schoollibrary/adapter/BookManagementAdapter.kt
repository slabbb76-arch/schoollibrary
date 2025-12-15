package com.schoollibrary.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.schoollibrary.R
import com.schoollibrary.model.Book
import com.schoollibrary.model.BookStatus

class BookManagementAdapter(
    private var books: List<Book>,
    private val onEditClick: (Book) -> Unit,
    private val onDeleteClick: (Book) -> Unit,
    private val onViewCopiesClick: (Book) -> Unit  // NEW
) : RecyclerView.Adapter<BookManagementAdapter.BookManagementViewHolder>() {

    class BookManagementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvBookTitle)
        val author: TextView = itemView.findViewById(R.id.tvBookAuthor)
        val year: TextView = itemView.findViewById(R.id.tvBookYear)
        val status: TextView = itemView.findViewById(R.id.tvBookStatus)
        val copiesInfo: TextView = itemView.findViewById(R.id.tvBookCopies)  // NEW
        val btnEdit: Button = itemView.findViewById(R.id.btnEditBook)
        val btnDelete: Button = itemView.findViewById(R.id.btnDeleteBook)
        val btnViewCopies: Button = itemView.findViewById(R.id.btnViewCopies)  // NEW
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookManagementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book_management, parent, false)
        return BookManagementViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookManagementViewHolder, position: Int) {
        val book = books[position]

        holder.title.text = book.title
        holder.author.text = "Автор: ${book.author}"
        holder.year.text = "Год: ${book.year}"

        holder.status.text = when (book.status) {
            BookStatus.AVAILABLE -> "Доступна"
            BookStatus.LIMITED -> "Осталось мало копий"
            BookStatus.UNAVAILABLE -> "Нет в наличии"
            BookStatus.IN_READING_ROOM -> "В читальном зале"
            else -> "Неизвестно"
        }

        // Отображаем информацию о копиях
        holder.copiesInfo.text = "Копий: ${book.availableCopies}/${book.totalCopies} доступно"

        holder.btnEdit.setOnClickListener {
            onEditClick(book)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(book)
        }

        holder.btnViewCopies.setOnClickListener {
            onViewCopiesClick(book)
        }
    }

    override fun getItemCount(): Int = books.size

    fun updateBooks(newBooks: List<Book>) {
        books = newBooks
        notifyDataSetChanged()
    }
}