package com.schoollibrary.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.schoollibrary.R
import com.schoollibrary.database.DatabaseHelper
import com.schoollibrary.databinding.DialogAddUserBinding
import com.schoollibrary.databinding.FragmentUserManagementBinding
import com.schoollibrary.model.User
import com.schoollibrary.model.UserRole
import com.schoollibrary.model.UserStatus
import com.schoollibrary.adapter.UserAdapter

class UserManagementFragment : Fragment() {

    private var _binding: FragmentUserManagementBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var userAdapter: UserAdapter
    private var isShowingArchived = false
    private var allActiveUsers = mutableListOf<User>()
    private var allArchivedUsers = mutableListOf<User>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())

        // Настройка RecyclerView
        binding.rvUsers.layoutManager = LinearLayoutManager(requireContext())
        userAdapter = UserAdapter(
            onEditClick = { user -> showEditUserDialog(user) },
            onArchiveClick = { user -> archiveUser(user) },
            onRestoreClick = { user -> restoreUser(user) },
            onDeleteClick = { user -> deleteUser(user) },
            isArchivedView = false
        )
        binding.rvUsers.adapter = userAdapter

        // Кнопка возврата
        binding.btnBackToAdmin.setOnClickListener {
            requireActivity().onBackPressed()
        }

        // Переключатель вида
        binding.btnShowActive.setOnClickListener {
            isShowingArchived = false
            userAdapter.setArchivedView(false)
            updateView()
        }

        binding.btnShowArchived.setOnClickListener {
            isShowingArchived = true
            userAdapter.setArchivedView(true)
            updateView()
        }

        // Кнопка добавления пользователя
        binding.btnAddUser.setOnClickListener {
            showAddUserDialog()
        }

        // Поиск (слушатель на изменение текста)
        binding.etSearchUser.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                performSearch()
            }
        }

        // Загрузка данных
        loadUsers()
    }

    private fun loadUsers() {
        allActiveUsers.clear()
        allArchivedUsers.clear()

        // Получаем активных пользователей
        val activeUsers = dbHelper.getActiveUsers()
        allActiveUsers.addAll(activeUsers)

        // Получаем архивированных пользователей
        val archivedUsers = dbHelper.getArchivedUsers()
        allArchivedUsers.addAll(archivedUsers)

        updateView()
    }

    private fun updateView() {
        if (isShowingArchived) {
            binding.tvTitle.text = getString(R.string.archive_management_title)
            binding.btnShowArchived.isEnabled = false
            binding.btnShowActive.isEnabled = true
            binding.btnAddUser.visibility = View.GONE
        } else {
            binding.tvTitle.text = getString(R.string.user_management_title)
            binding.btnShowActive.isEnabled = false
            binding.btnShowArchived.isEnabled = true
            binding.btnAddUser.visibility = View.VISIBLE
        }

        val users = if (isShowingArchived) allArchivedUsers else allActiveUsers
        userAdapter.submitList(users)

        // Показываем сообщение, если список пуст
        if (users.isEmpty()) {
            Toast.makeText(
                requireContext(),
                if (isShowingArchived) getString(R.string.archive_empty)
                else getString(R.string.no_active_users),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun performSearch() {
        val query = binding.etSearchUser.text.toString().trim()

        if (query.isEmpty()) {
            loadUsers()
            return
        }

        val allUsers = if (isShowingArchived) allArchivedUsers else allActiveUsers
        val filteredUsers = allUsers.filter { user ->
            user.fullName.contains(query, ignoreCase = true) ||
                    user.studentId.contains(query, ignoreCase = true) ||
                    user.group.contains(query, ignoreCase = true) ||
                    user.role.name.contains(query, ignoreCase = true)
        }

        userAdapter.submitList(filteredUsers)

        if (filteredUsers.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.users_not_found), Toast.LENGTH_SHORT).show()
        }
    }

    private fun archiveUser(user: User) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.archive_title))
            .setMessage(getString(R.string.archive_message))
            .setPositiveButton(getString(R.string.button_archive)) { dialog, _ ->
                val success = dbHelper.archiveStudent(user.id)
                if (success) {
                    Toast.makeText(requireContext(), getString(R.string.student_archived_success), Toast.LENGTH_SHORT).show()
                    loadUsers()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.operation_error), Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun restoreUser(user: User) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.restore_title))
            .setMessage(getString(R.string.restore_message))
            .setPositiveButton(getString(R.string.button_restore)) { dialog, _ ->
                val success = dbHelper.restoreStudent(user.id)
                if (success) {
                    Toast.makeText(requireContext(), getString(R.string.student_restored_success), Toast.LENGTH_SHORT).show()
                    loadUsers()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.operation_error), Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deleteUser(user: User) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.delete_title))
            .setMessage(getString(R.string.delete_message))
            .setPositiveButton(getString(R.string.button_delete)) { dialog, _ ->
                val success = dbHelper.deleteStudent(user.id)
                if (success) {
                    Toast.makeText(requireContext(), getString(R.string.student_deleted_success), Toast.LENGTH_SHORT).show()
                    loadUsers()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.operation_error), Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showEditUserDialog(user: User) {
        val dialogBinding = DialogAddUserBinding.inflate(layoutInflater)

        // Заполняем поля текущими данными
        dialogBinding.dialogEtStudentId.setText(user.studentId)
        dialogBinding.dialogEtPassword.setText(user.password)
        dialogBinding.dialogEtFullName.setText(user.fullName)
        dialogBinding.dialogEtGroup.setText(user.group)
        dialogBinding.dialogEtCourse.setText(user.course.toString())

        // Настраиваем спиннер ролей
        val roles = UserRole.values().map { it.name }
        val roleAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, roles)
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.dialogSpinnerRole.adapter = roleAdapter
        dialogBinding.dialogSpinnerRole.setSelection(roles.indexOf(user.role.name))

        // Настраиваем спиннер статусов (только активный статус для редактирования)
        val statuses = listOf(UserStatus.ACTIVE.name)
        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statuses)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.dialogSpinnerStatus.adapter = statusAdapter

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Редактировать пользователя")
            .setView(dialogBinding.root)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена") { dialog, _ -> dialog.dismiss() }
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (validateUserInput(dialogBinding)) {
                // TODO: Реализовать обновление пользователя в базе данных
                Toast.makeText(requireContext(), "Функция редактирования в разработке", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
    }

    private fun showAddUserDialog() {
        val dialogBinding = DialogAddUserBinding.inflate(layoutInflater)

        // Настраиваем спиннер ролей
        val roles = UserRole.values().map { it.name }
        val roleAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, roles)
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.dialogSpinnerRole.adapter = roleAdapter

        // Настраиваем спиннер статусов (для добавления только активный)
        val statuses = listOf(UserStatus.ACTIVE.name)
        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statuses)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.dialogSpinnerStatus.adapter = statusAdapter

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Добавить пользователя")
            .setView(dialogBinding.root)
            .setPositiveButton("Добавить", null)
            .setNegativeButton("Отмена") { dialog, _ -> dialog.dismiss() }
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (validateUserInput(dialogBinding)) {
                // TODO: Реализовать добавление пользователя в базу данных
                Toast.makeText(requireContext(), "Функция добавления пользователя в разработке", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
    }

    private fun validateUserInput(binding: DialogAddUserBinding): Boolean {
        val studentId = binding.dialogEtStudentId.text.toString().trim()
        val password = binding.dialogEtPassword.text.toString().trim()
        val fullName = binding.dialogEtFullName.text.toString().trim()
        val group = binding.dialogEtGroup.text.toString().trim()
        val course = binding.dialogEtCourse.text.toString().trim()

        if (studentId.isEmpty()) {
            binding.dialogEtStudentId.error = "Введите ID студента"
            return false
        }

        if (password.isEmpty()) {
            binding.dialogEtPassword.error = "Введите пароль"
            return false
        }

        if (fullName.isEmpty()) {
            binding.dialogEtFullName.error = "Введите ФИО"
            return false
        }

        if (group.isEmpty()) {
            binding.dialogEtGroup.error = "Введите группу"
            return false
        }

        if (course.isEmpty()) {
            binding.dialogEtCourse.error = "Введите курс"
            return false
        }

        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}