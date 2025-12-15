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

class StudentLoginFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etStudentId: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnBack: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_student_login, container, false)

        dbHelper = DatabaseHelper(requireContext())
        etStudentId = view.findViewById(R.id.etStudentId)
        etPassword = view.findViewById(R.id.etPassword)
        btnLogin = view.findViewById(R.id.btnLogin)
        btnBack = view.findViewById(R.id.btnBack)

        btnLogin.setOnClickListener {
            val studentId = etStudentId.text.toString()
            val password = etPassword.text.toString()

            if (studentId.isBlank() || password.isBlank()) {
                Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = dbHelper.authenticateUser(studentId, password)
            if (user != null) {
                if (user.role == UserRole.ADMIN) {
                    Toast.makeText(requireContext(), "Для администратора используйте другой вход", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Сохраняем информацию о пользователе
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
                Toast.makeText(requireContext(), "Неверный номер студенческого или пароль", Toast.LENGTH_SHORT).show()
            }
        }

        btnBack.setOnClickListener {
            findNavController().navigate(R.id.action_studentLoginFragment_to_homeFragment)
        }

        return view
    }
}