package com.schoollibrary.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.schoollibrary.R
import com.schoollibrary.adapter.AdminReservationAdapter
import com.schoollibrary.database.DatabaseHelper
import com.schoollibrary.databinding.FragmentReservationsManagementBinding
import com.schoollibrary.model.ReservationStatus

class ReservationsManagementFragment : Fragment() {

    private var _binding: FragmentReservationsManagementBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adminAdapter: AdminReservationAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReservationsManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())

        binding.btnBackToAdmin.setOnClickListener {
            requireActivity().onBackPressed()
        }

        setupRecyclerView()
        loadAllReservations()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupRecyclerView() {
        adminAdapter = AdminReservationAdapter(
            emptyList(),
            onStatusChange = { reservation, newStatus ->
                updateReservationStatus(reservation.id, newStatus)
            },
            onDelete = { reservation ->
                deleteReservation(reservation.id)
            }
        )

        binding.rvAdminReservations.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = adminAdapter
        }
    }

    private fun loadAllReservations() {
        val reservations = dbHelper.getAllReservations()
        adminAdapter.updateReservations(reservations)
    }

    private fun updateReservationStatus(reservationId: Int, newStatus: ReservationStatus) {
        val success = dbHelper.updateReservationStatus(reservationId, newStatus)
        if (success) {
            Toast.makeText(requireContext(), "Статус обновлен", Toast.LENGTH_SHORT).show()
            loadAllReservations()
        } else {
            Toast.makeText(requireContext(), "Ошибка обновления", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteReservation(reservationId: Int) {
        val success = dbHelper.deleteReservation(reservationId)
        if (success) {
            Toast.makeText(requireContext(), "Бронирование удалено", Toast.LENGTH_SHORT).show()
            loadAllReservations()
        } else {
            Toast.makeText(requireContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show()
        }
    }
}