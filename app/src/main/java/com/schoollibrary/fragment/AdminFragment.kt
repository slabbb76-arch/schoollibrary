package com.schoollibrary.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.schoollibrary.R
import com.schoollibrary.database.DatabaseHelper
import com.schoollibrary.databinding.FragmentAdminMenuBinding

class AdminFragment : Fragment() {

    private var _binding: FragmentAdminMenuBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())

        // Администратор имеет доступ ко всем кнопкам управления
        binding.btnManageReservations.setOnClickListener {
            findNavController().navigate(R.id.action_adminFragment_to_reservationsManagementFragment)
        }

        binding.btnManageUsers.setOnClickListener {
            findNavController().navigate(R.id.action_adminFragment_to_userManagementFragment)
        }

        binding.btnManageBooks.setOnClickListener {
            findNavController().navigate(R.id.action_adminFragment_to_booksManagementFragment)
        }

        // НОВАЯ КНОПКА: Архив студентов
        binding.btnArchivedStudents.setOnClickListener {
            // Пока используем тот же фрагмент управления пользователями с фильтром
            findNavController().navigate(R.id.action_adminFragment_to_userManagementFragment)
        }

        // КНОПКА: Новый учебный год
        binding.btnNewAcademicYear.setOnClickListener {
            showNewAcademicYearConfirmation()
        }
    }

    private fun showNewAcademicYearConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Новый учебный год")
            .setMessage("Вы уверены, что хотите начать новый учебный год?\n\n" +
                    "Это действие:\n" +
                    "• Увеличит курс всех активных студентов на 1\n" +
                    "• Максимальный курс: 4 (после этого студент архивируется)\n" +
                    "• Действие нельзя отменить")
            .setPositiveButton("Начать новый год") { dialog, _ ->
                startNewAcademicYear()
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun startNewAcademicYear() {
        val (updatedCount, graduatedCount) = dbHelper.updateStudentsForNewAcademicYear()

        val message = if (updatedCount > 0 || graduatedCount > 0) {
            "Учебный год успешно начат!\n\n" +
                    "Обновлено студентов: $updatedCount\n" +
                    if (graduatedCount > 0) "Выпустилось (архивировано) студентов: $graduatedCount" else ""
        } else {
            "Не удалось обновить курсы студентов. Возможно, нет студентов в системе."
        }

        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}