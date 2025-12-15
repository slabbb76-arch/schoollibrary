package com.schoollibrary

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.schoollibrary.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.schoollibrary.model.UserRole

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        navView.setupWithNavController(navController)

        // Инициализируем навигацию
        updateNavigationVisibility()

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val sharedPref = getSharedPreferences("app_prefs", 0)
            val userRole = sharedPref.getString("user_role", UserRole.STUDENT.name)

            when (destination.id) {
                R.id.homeFragment -> {
                    navView.visibility = View.GONE
                    supportActionBar?.hide()
                }
                R.id.studentLoginFragment,
                R.id.adminLoginFragment,
                R.id.teacherLoginFragment -> {
                    navView.visibility = View.GONE
                    supportActionBar?.show()
                    supportActionBar?.title = when (destination.id) {
                        R.id.studentLoginFragment -> "Вход студента"
                        R.id.adminLoginFragment -> "Вход администратора"
                        R.id.teacherLoginFragment -> "Вход учителя"
                        else -> ""
                    }
                    supportActionBar?.setDisplayHomeAsUpEnabled(true)
                }
                R.id.navigation_admin -> {
                    // Проверяем, является ли пользователь администратором
                    if (userRole != UserRole.ADMIN.name) {
                        // Если не админ - перенаправляем на каталог
                        Toast.makeText(this, "Доступ запрещен. Только для администраторов.", Toast.LENGTH_SHORT).show()
                        navController.navigate(R.id.navigation_catalog)
                        return@addOnDestinationChangedListener
                    }

                    navView.visibility = View.VISIBLE
                    supportActionBar?.show()
                    supportActionBar?.title = "Администрирование"
                    supportActionBar?.setDisplayHomeAsUpEnabled(false)
                }
                R.id.userManagementFragment,
                R.id.reservationsManagementFragment,
                R.id.booksManagementFragment -> {
                    // Проверяем доступ к конкретным админским фрагментам
                    if (userRole != UserRole.ADMIN.name) {
                        Toast.makeText(this, "Доступ запрещен. Только для администраторов.", Toast.LENGTH_SHORT).show()
                        navController.navigate(R.id.navigation_catalog)
                        return@addOnDestinationChangedListener
                    }

                    navView.visibility = View.VISIBLE
                    supportActionBar?.show()
                    supportActionBar?.title = when (destination.id) {
                        R.id.userManagementFragment -> "Управление пользователями"
                        R.id.reservationsManagementFragment -> "Управление бронированиями"
                        R.id.booksManagementFragment -> "Управление книгами"
                        else -> ""
                    }
                    supportActionBar?.setDisplayHomeAsUpEnabled(true)
                }
                else -> {
                    // Для других фрагментов обновляем видимость кнопок
                    updateNavigationVisibility()
                    navView.visibility = View.VISIBLE
                    supportActionBar?.show()
                    supportActionBar?.title = when (destination.id) {
                        R.id.navigation_catalog -> "Каталог"
                        R.id.navigation_search -> "Поиск"
                        R.id.navigation_profile -> "Профиль"
                        else -> ""
                    }
                    supportActionBar?.setDisplayHomeAsUpEnabled(false)
                }
            }
        }
    }

    private fun updateNavigationVisibility() {
        val sharedPref = getSharedPreferences("app_prefs", 0)
        val userRole = sharedPref.getString("user_role", UserRole.STUDENT.name)

        // Скрываем кнопку администрирования для не-админов
        binding.navView.menu.findItem(R.id.navigation_admin)?.isVisible =
            userRole == UserRole.ADMIN.name
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            R.id.action_logout -> {
                logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun logout() {
        val sharedPref = getSharedPreferences("app_prefs", 0)
        with(sharedPref.edit()) {
            clear()
            apply()
        }

        // Обновляем навигацию
        updateNavigationVisibility()

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        navController.navigate(R.id.homeFragment)
    }
}