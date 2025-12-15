package com.schoollibrary.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.schoollibrary.R
import com.schoollibrary.model.User
import com.schoollibrary.model.UserRole
import com.schoollibrary.model.UserStatus

class UserAdapter(
    private val onEditClick: (User) -> Unit,
    private val onArchiveClick: (User) -> Unit,
    private val onRestoreClick: (User) -> Unit,
    private val onDeleteClick: (User) -> Unit,
    private var isArchivedView: Boolean = false
) : ListAdapter<User, UserAdapter.UserViewHolder>(UserDiffCallback()) {

    fun setArchivedView(isArchived: Boolean) {
        isArchivedView = isArchived
        notifyDataSetChanged()
    }

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStudentId: TextView = itemView.findViewById(R.id.tvUserStudentId)
        val tvFullName: TextView = itemView.findViewById(R.id.tvUserFullName)
        val tvGroup: TextView = itemView.findViewById(R.id.tvUserGroup)
        val tvCourse: TextView = itemView.findViewById(R.id.tvUserCourse)
        val tvRole: TextView = itemView.findViewById(R.id.tvUserRole)
        val tvStatus: TextView = itemView.findViewById(R.id.tvUserStatus)
        val tvReservations: TextView = itemView.findViewById(R.id.tvUserReservations)
        val btnEdit: Button = itemView.findViewById(R.id.btnEditUser)
        val btnArchive: Button = itemView.findViewById(R.id.btnArchiveUser)
        val btnRestore: Button = itemView.findViewById(R.id.btnRestoreUser)
        val btnDelete: Button = itemView.findViewById(R.id.btnDeleteUser)
    }

    class UserDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = getItem(position)

        holder.tvStudentId.text = "ID: ${user.studentId}"
        holder.tvFullName.text = "ФИО: ${user.fullName}"
        holder.tvGroup.text = "Группа: ${user.group}"
        holder.tvCourse.text = "Курс: ${user.course}"
        holder.tvRole.text = "Роль: ${getRoleName(user.role)}"

        // Новые поля
        holder.tvStatus.text = "Статус: ${getStatusName(user.status)}"
        holder.tvReservations.text = "Бронирования: ${user.currentReservationsCount}/Взято: ${user.currentBorrowedCount}"

        // Настройка видимости кнопок в зависимости от статуса и вида
        when {
            isArchivedView -> {
                // В архиве показываем кнопки восстановления и удаления
                holder.btnEdit.visibility = View.GONE
                holder.btnArchive.visibility = View.GONE
                holder.btnRestore.visibility = View.VISIBLE
                holder.btnDelete.visibility = View.VISIBLE

                // Показываем дату архивации
                if (user.archivedDate != null) {
                    holder.tvReservations.text = "Архивирован: ${user.archivedDate}"
                }
            }
            user.status == UserStatus.ACTIVE -> {
                // Активные пользователи - редактирование и архивация
                holder.btnEdit.visibility = View.VISIBLE
                holder.btnArchive.visibility = View.VISIBLE
                holder.btnRestore.visibility = View.GONE
                holder.btnDelete.visibility = View.GONE

                // Нельзя архивировать администраторов
                if (user.role == UserRole.ADMIN) {
                    holder.btnArchive.isEnabled = false
                    holder.btnArchive.text = "Нельзя архивировать"
                } else {
                    holder.btnArchive.isEnabled = true
                    holder.btnArchive.text = "Архивировать"
                }
            }
            else -> {
                // Другие статусы - скрываем все кнопки
                holder.btnEdit.visibility = View.GONE
                holder.btnArchive.visibility = View.GONE
                holder.btnRestore.visibility = View.GONE
                holder.btnDelete.visibility = View.GONE
            }
        }

        // Обработчики кликов
        holder.btnEdit.setOnClickListener {
            onEditClick(user)
        }

        holder.btnArchive.setOnClickListener {
            onArchiveClick(user)
        }

        holder.btnRestore.setOnClickListener {
            onRestoreClick(user)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(user)
        }
    }

    private fun getRoleName(role: UserRole): String {
        return when (role) {
            UserRole.STUDENT -> "Студент"
            UserRole.TEACHER -> "Преподаватель"
            UserRole.LIBRARIAN -> "Библиотекарь"
            UserRole.ADMIN -> "Администратор"
        }
    }

    private fun getStatusName(status: UserStatus): String {
        return when (status) {
            UserStatus.ACTIVE -> "Активный"
            UserStatus.ARCHIVED -> "В архиве"
            UserStatus.DELETED -> "Удален"
        }
    }
}