package com.schoollibrary.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.schoollibrary.R

class HomeFragment : Fragment() {

    private lateinit var btnStudentLogin: Button
    private lateinit var btnTeacherLogin: Button
    private lateinit var btnAdminLogin: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        btnStudentLogin = view.findViewById(R.id.btnStudentLogin)
        btnTeacherLogin = view.findViewById(R.id.btnTeacherLogin)
        btnAdminLogin = view.findViewById(R.id.btnAdminLogin)

        btnStudentLogin.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_studentLoginFragment)
        }

        btnTeacherLogin.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_teacherLoginFragment)
        }

        btnAdminLogin.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_adminLoginFragment)
        }

        return view
    }
}