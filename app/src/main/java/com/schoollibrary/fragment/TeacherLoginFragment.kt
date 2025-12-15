package com.schoollibrary.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.schoollibrary.R
import com.schoollibrary.database.DatabaseHelper
import com.schoollibrary.model.UserRole

class TeacherLoginFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etLogin: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnBack: Button
    private lateinit var btnDebug: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_teacher_login, container, false)

        dbHelper = DatabaseHelper(requireContext())
        etLogin = view.findViewById(R.id.etLogin)
        etPassword = view.findViewById(R.id.etPassword)
        btnLogin = view.findViewById(R.id.btnLogin)
        btnBack = view.findViewById(R.id.btnBack)

        // Добавляем кнопку для отладки
        btnDebug = Button(requireContext()).apply {
            text = "Отладка"
            visibility = View.VISIBLE
        }

        btnLogin.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Отладочная информация
            val allUsers = dbHelper.getAllUsers()
            println("DEBUG: Всего пользователей в БД: ${allUsers.size}")
            allUsers.forEach { user ->
                println("DEBUG: Пользователь - Логин: '${user.studentId}', Пароль: '${user.password}', Роль: ${user.role}")
            }

            val user = dbHelper.authenticateUser(login, password)

            if (user != null) {
                println("DEBUG: Пользователь найден - ID: ${user.id}, Логин: '${user.studentId}', Роль: ${user.role}")
                println("DEBUG: Ожидаемая роль TEACHER = ${UserRole.TEACHER}")
                println("DEBUG: Фактическая роль пользователя = ${user.role}")
                println("DEBUG: Сравнение: ${user.role == UserRole.TEACHER}")

                if (user.role == UserRole.TEACHER) {
                    // Сохраняем информацию о учителе
                    val sharedPref = requireActivity().getSharedPreferences("app_prefs", 0)
                    with(sharedPref.edit()) {
                        putInt("user_id", user.id)
                        putString("user_name", user.fullName)
                        putString("user_role", user.role.name)
                        putString("user_group", user.group)
                        apply()
                    }

                    Toast.makeText(requireContext(), "Добро пожаловать, ${user.fullName}!", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.navigation_catalog)
                } else {
                    // Пользователь найден, но это не учитель
                    val roleName = when (user.role) {
                        UserRole.STUDENT -> "студента"
                        UserRole.ADMIN -> "администратора"
                        else -> "другого типа"
                    }
                    Toast.makeText(requireContext(),
                        "Этот аккаунт предназначен для $roleName. Используйте соответствующий вход.",
                        Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Неверный логин или пароль", Toast.LENGTH_SHORT).show()

                // Показываем доступные тестовые данные
                val teachers = allUsers.filter { it.role == UserRole.TEACHER }
                if (teachers.isNotEmpty()) {
                    val teacherInfo = teachers.joinToString("\n") {
                        "Логин: '${it.studentId}', Пароль: '${it.password}'"
                    }
                    println("DEBUG: Доступные учителя:\n$teacherInfo")
                    Toast.makeText(requireContext(),
                        "Доступные тестовые аккаунты учителей:\n$teacherInfo",
                        Toast.LENGTH_LONG).show()
                }
            }
        }

        btnBack.setOnClickListener {
            findNavController().navigate(R.id.action_teacherLoginFragment_to_homeFragment)
        }

        // Кнопка для отладки (опционально можно добавить в layout)
        btnDebug.setOnClickListener {
            val allUsers = dbHelper.getAllUsers()
            val teachers = allUsers.filter { it.role == UserRole.TEACHER }

            var message = "Всего пользователей: ${allUsers.size}\n"
            message += "Учителей: ${teachers.size}\n\n"

            teachers.forEachIndexed { index, teacher ->
                message += "Учитель ${index + 1}:\n"
                message += "Логин: ${teacher.studentId}\n"
                message += "Пароль: ${teacher.password}\n"
                message += "Имя: ${teacher.fullName}\n\n"
            }

            if (teachers.isEmpty()) {
                message += "Учителей не найдено в БД!\n"
                message += "Текущие пользователи:\n"
                allUsers.forEach { user ->
                    message += "${user.studentId} (${user.role})\n"
                }
            }

            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        }

        // Добавляем кнопку отладки в layout программно (или можно добавить в XML)
        (view as? ViewGroup)?.addView(btnDebug)

        return view
    }

    override fun onResume() {
        super.onResume()

        // Автозаполнение для тестирования
        etLogin.setText("teacher")
        etPassword.setText("teacher")

        // Показываем информацию о доступных учителях
        val allUsers = dbHelper.getAllUsers()
        val teachers = allUsers.filter { it.role == UserRole.TEACHER }

        if (teachers.isNotEmpty()) {
            println("INFO: Найдено ${teachers.size} учителей в БД")
            teachers.forEach { teacher ->
                println("INFO: Учитель - Логин: '${teacher.studentId}', Пароль: '${teacher.password}'")
            }

            // Автоматически заполняем первым доступным учителем
            val firstTeacher = teachers.first()
            etLogin.setText(firstTeacher.studentId)
            etPassword.setText(firstTeacher.password)

            Toast.makeText(requireContext(),
                "Автозаполнено: ${firstTeacher.studentId}/${firstTeacher.password}",
                Toast.LENGTH_SHORT).show()
        }
    }
}