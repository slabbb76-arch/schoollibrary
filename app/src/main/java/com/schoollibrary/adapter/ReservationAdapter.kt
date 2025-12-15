package com.schoollibrary.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.schoollibrary.R
import com.schoollibrary.model.Reservation
import com.schoollibrary.model.ReservationStatus
import java.text.SimpleDateFormat
import java.util.Locale

class ReservationAdapter(private var reservations: List<Reservation>) :
    RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder>() {

    class ReservationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val bookTitle: TextView = itemView.findViewById(R.id.tvReservationBookTitle)
        val reservationDate: TextView = itemView.findViewById(R.id.tvReservationDate)
        val status: TextView = itemView.findViewById(R.id.tvReservationStatus)
        val copyNumber: TextView = itemView.findViewById(R.id.tvCopyNumber)  // NEW
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reservation, parent, false)
        return ReservationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReservationViewHolder, position: Int) {
        val reservation = reservations[position]
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

        holder.bookTitle.text = reservation.bookTitle
        holder.reservationDate.text = "Дата брони: ${dateFormat.format(reservation.reservationDate)}"
        holder.status.text = when (reservation.status) {
            ReservationStatus.RESERVED -> "Забронирована"
            ReservationStatus.READY_FOR_PICKUP -> "Готова к выдаче"
            ReservationStatus.BORROWED -> "Выдана"
            ReservationStatus.RETURNED -> "Возвращена"
            ReservationStatus.EXPIRED -> "Просрочена"
            ReservationStatus.CANCELLED -> "Отменена"
            else -> "Неизвестно"
        }

        // Отображаем номер копии
        holder.copyNumber.text = if (reservation.copyNumber != null) {
            "Копия: ${reservation.copyNumber}"
        } else {
            "Копия: не указана"
        }
    }

    override fun getItemCount(): Int = reservations.size

    fun updateReservations(newReservations: List<Reservation>) {
        reservations = newReservations
        notifyDataSetChanged()
    }
}