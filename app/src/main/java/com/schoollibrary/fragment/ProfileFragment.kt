package com.schoollibrary.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.schoollibrary.R
import com.schoollibrary.adapter.ReservationAdapter
import com.schoollibrary.database.DatabaseHelper
import com.schoollibrary.model.UserRole

class ProfileFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvUserName: TextView
    private lateinit var tvUserInfo: TextView
    private lateinit var tvUserRole: TextView
    private lateinit var tvUserLimits: TextView  // NEW
    private lateinit var recyclerView: RecyclerView
    private lateinit var reservationAdapter: ReservationAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        dbHelper = DatabaseHelper(requireContext())
        tvUserName = view.findViewById(R.id.tvUserName)
        tvUserInfo = view.findViewById(R.id.tvUserInfo)
        tvUserRole = view.findViewById(R.id.tvUserRole)
        tvUserLimits = view.findViewById(R.id.tvUserLimits)  // NEW
        recyclerView = view.findViewById(R.id.rvReservations)

        loadUserInfo()
        setupReservations()

        return view
    }

    private fun loadUserInfo() {
        val sharedPref = requireActivity().getSharedPreferences("app_prefs", 0)
        val userName = sharedPref.getString("user_name", "Пользователь")
        val userGroup = sharedPref.getString("user_group", "Группа не указана")
        val userRole = sharedPref.getString("user_role", UserRole.STUDENT.name)
        val userId = sharedPref.getInt("user_id", -1)

        tvUserName.text = userName
        tvUserInfo.text = "Группа/Кафедра: $userGroup"

        // Отображаем роль пользователя
        val role = try {
            UserRole.valueOf(userRole ?: UserRole.STUDENT.name)
        } catch (e: IllegalArgumentException) {
            UserRole.STUDENT
        }

        val roleText = when (role) {
            UserRole.STUDENT -> getString(R.string.role_student)
            UserRole.TEACHER -> getString(R.string.role_teacher)
            UserRole.LIBRARIAN -> "Библиотекарь"
            UserRole.ADMIN -> getString(R.string.role_admin)
        }
        tvUserRole.text = "Роль: $roleText"

        // Отображаем лимиты пользователя
        if (userId != -1) {
            val user = dbHelper.getUserById(userId)
            val userReservations = dbHelper.getUserReservations(userId)
            val borrowedCount = userReservations.count {
                it.status == com.schoollibrary.model.ReservationStatus.BORROWED
            }
            val reservedCount = userReservations.count {
                it.status == com.schoollibrary.model.ReservationStatus.RESERVED
            }

            val limitsText = when (role) {
                UserRole.STUDENT -> "Лимит: $borrowedCount/${role.maxBorrowedCopies} копий взято, $reservedCount/${role.maxReservations} бронирований"
                UserRole.TEACHER -> "Лимит: $borrowedCount/${role.maxBorrowedCopies} копий взято, $reservedCount/${role.maxReservations} бронирований"
                else -> "Активно: $borrowedCount копий взято, $reservedCount бронирований"
            }
            tvUserLimits.text = limitsText
            tvUserLimits.visibility = View.VISIBLE
        }
    }

    private fun setupReservations() {
        reservationAdapter = ReservationAdapter(emptyList())

        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reservationAdapter
        }

        loadReservations()
    }

    private fun loadReservations() {
        val sharedPref = requireActivity().getSharedPreferences("app_prefs", 0)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId != -1) {
            val reservations = dbHelper.getUserReservations(userId)
            reservationAdapter.updateReservations(reservations)
        }
    }
}