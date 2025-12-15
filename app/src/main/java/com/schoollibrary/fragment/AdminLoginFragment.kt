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

class AdminLoginFragment : Fragment() {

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
        val view = inflater.inflate(R.layout.fragment_admin_login, container, false)

        dbHelper = DatabaseHelper(requireContext())
        etLogin = view.findViewById(R.id.etLogin)
        etPassword = view.findViewById(R.id.etPassword)
        btnLogin = view.findViewById(R.id.btnLogin)
        btnBack = view.findViewById(R.id.btnBack)
        btnDebug = view.findViewById(R.id.btnDebug)

        btnLogin.setOnClickListener {
            val login = etLogin.text.toString()
            val password = etPassword.text.toString()

            if (login.isBlank() || password.isBlank()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = dbHelper.authenticateUser(login, password)
            if (user != null && user.role == UserRole.ADMIN) {
                // Сохраняем информацию об администраторе
                val sharedPref = requireActivity().getSharedPreferences("app_prefs", 0)
                with(sharedPref.edit()) {
                    putInt("user_id", user.id)
                    putString("user_name", user.fullName)
                    putString("user_role", user.role.name)
                    apply()
                }

                Toast.makeText(requireContext(), "Добро пожаловать, администратор!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.navigation_admin)
            } else {
                Toast.makeText(requireContext(), "Неверный логин или пароль администратора", Toast.LENGTH_SHORT).show()
                // Отладочная информация
                val allUsers = dbHelper.getAllUsers()
                Toast.makeText(requireContext(), "Всего пользователей: ${allUsers.size}", Toast.LENGTH_LONG).show()
                for (u in allUsers) {
                    println("User: ${u.studentId}, Role: ${u.role}")
                }
            }
        }

        btnDebug.setOnClickListener {
            // Отладочная информация
            val allUsers = dbHelper.getAllUsers()
            var message = "Пользователи в БД:\n"
            for (u in allUsers) {
                message += "${u.studentId} (${u.role})\n"
            }
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        }

        btnBack.setOnClickListener {
            findNavController().navigate(R.id.action_adminLoginFragment_to_homeFragment)
        }

        return view
    }
}