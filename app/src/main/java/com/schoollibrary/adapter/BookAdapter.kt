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

class BookAdapter(
    private var books: List<Book>,
    private val onReserveClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvBookTitle)
        val author: TextView = itemView.findViewById(R.id.tvBookAuthor)
        val year: TextView = itemView.findViewById(R.id.tvBookYear)
        val status: TextView = itemView.findViewById(R.id.tvBookStatus)
        val copiesInfo: TextView = itemView.findViewById(R.id.tvBookCopies)  // NEW
        val reserveButton: Button = itemView.findViewById(R.id.btnReserve)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]

        holder.title.text = book.title
        holder.author.text = "Автор: ${book.author}"
        holder.year.text = "Год: ${book.year}"

        // Отображаем статус с учетом копий
        holder.status.text = when (book.status) {
            BookStatus.AVAILABLE -> "Доступна"
            BookStatus.LIMITED -> "Осталось мало копий"
            BookStatus.UNAVAILABLE -> "Нет в наличии"
            BookStatus.IN_READING_ROOM -> "В читальном зале"
            else -> "Неизвестно"
        }

        // Отображаем информацию о копиях
        holder.copiesInfo.text = "Копий: ${book.availableCopies}/${book.totalCopies} доступно"

        // Проверяем, можно ли бронировать
        val canReserve = when {
            book.status == BookStatus.UNAVAILABLE -> false
            book.status == BookStatus.IN_READING_ROOM -> false
            book.availableCopies <= 0 -> false
            else -> true
        }

        holder.reserveButton.isEnabled = canReserve
        holder.reserveButton.text = if (canReserve) "Забронировать" else "Недоступно"
        holder.reserveButton.setOnClickListener {
            if (canReserve) {
                onReserveClick(book)
            }
        }
    }

    override fun getItemCount(): Int = books.size

    fun updateBooks(newBooks: List<Book>) {
        books = newBooks
        notifyDataSetChanged()
    }
}