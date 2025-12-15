package com.schoollibrary.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.schoollibrary.R
import com.schoollibrary.model.Reservation
import com.schoollibrary.model.ReservationStatus
import java.text.SimpleDateFormat
import java.util.*

class AdminReservationAdapter(
    private var reservations: List<Reservation>,
    private val onStatusChange: (Reservation, ReservationStatus) -> Unit,
    private val onDelete: (Reservation) -> Unit
) : RecyclerView.Adapter<AdminReservationAdapter.AdminReservationViewHolder>() {

    class AdminReservationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val bookTitle: TextView = itemView.findViewById(R.id.tvAdminBookTitle)
        val userName: TextView = itemView.findViewById(R.id.tvAdminUserName)
        val reservationDate: TextView = itemView.findViewById(R.id.tvAdminReservationDate)
        val status: TextView = itemView.findViewById(R.id.tvAdminStatus)
        val copyInfo: TextView = itemView.findViewById(R.id.tvCopyInfo)  // NEW
        val spinnerStatus: Spinner = itemView.findViewById(R.id.spinnerStatus)
        val btnApply: Button = itemView.findViewById(R.id.btnApplyStatus)
        val btnDelete: Button = itemView.findViewById(R.id.btnDeleteReservation)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminReservationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_reservation, parent, false)
        return AdminReservationViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminReservationViewHolder, position: Int) {
        val reservation = reservations[position]
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

        holder.bookTitle.text = "Книга: ${reservation.bookTitle}"
        holder.userName.text = "Пользователь: ID ${reservation.userId}"
        holder.reservationDate.text = "Дата: ${dateFormat.format(reservation.reservationDate)}"
        holder.status.text = "Статус: ${getStatusText(reservation.status)}"

        // Отображаем информацию о копии
        val copyInfo = if (reservation.copyNumber != null) {
            "Копия: ${reservation.copyNumber}"
        } else {
            "Копия: не указана"
        }
        holder.copyInfo.text = copyInfo

        // Настройка спиннера для выбора статуса
        val statuses = arrayOf(
            "Забронирована",
            "Готова к выдаче",
            "Выдана",
            "Возвращена",
            "Просрочена",
            "Отменена"
        )

        val adapter = ArrayAdapter(holder.itemView.context,
            android.R.layout.simple_spinner_item, statuses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        holder.spinnerStatus.adapter = adapter

        // Устанавливаем текущий статус
        holder.spinnerStatus.setSelection(when (reservation.status) {
            ReservationStatus.RESERVED -> 0
            ReservationStatus.READY_FOR_PICKUP -> 1
            ReservationStatus.BORROWED -> 2
            ReservationStatus.RETURNED -> 3
            ReservationStatus.EXPIRED -> 4
            ReservationStatus.CANCELLED -> 5
            else -> 0
        })

        holder.btnApply.setOnClickListener {
            val newStatus = when (holder.spinnerStatus.selectedItemPosition) {
                0 -> ReservationStatus.RESERVED
                1 -> ReservationStatus.READY_FOR_PICKUP
                2 -> ReservationStatus.BORROWED
                3 -> ReservationStatus.RETURNED
                4 -> ReservationStatus.EXPIRED
                5 -> ReservationStatus.CANCELLED
                else -> ReservationStatus.RESERVED
            }
            onStatusChange(reservation, newStatus)
        }

        holder.btnDelete.setOnClickListener {
            onDelete(reservation)
        }
    }

    private fun getStatusText(status: ReservationStatus): String {
        return when (status) {
            ReservationStatus.RESERVED -> "Забронирована"
            ReservationStatus.READY_FOR_PICKUP -> "Готова к выдаче"
            ReservationStatus.BORROWED -> "Выдана"
            ReservationStatus.RETURNED -> "Возвращена"
            ReservationStatus.EXPIRED -> "Просрочена"
            ReservationStatus.CANCELLED -> "Отменена"
            else -> "Неизвестно"
        }
    }

    override fun getItemCount(): Int = reservations.size

    fun updateReservations(newReservations: List<Reservation>) {
        reservations = newReservations
        notifyDataSetChanged()
    }
}