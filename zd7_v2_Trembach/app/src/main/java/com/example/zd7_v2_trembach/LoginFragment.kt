package com.example.zd7_v2_trembach

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.zd7_v2_trembach.data.Client
import com.example.zd7_v2_trembach.data.CinemaRepository
import com.example.zd7_v2_trembach.data.PrefsHelper

class LoginFragment : Fragment(R.layout.fragment_login) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etLogin = view.findViewById<EditText>(R.id.etLogin)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etAge = view.findViewById<EditText>(R.id.etAge)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)
        val btnRegister = view.findViewById<Button>(R.id.btnRegister)

        val prefs = PrefsHelper(requireContext())
        val dao = CinemaRepository.getDao()

        btnLogin.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Введите логин и пароль!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (login == "admin" && password == "admin") {
                prefs.saveUser("admin", "admin", "worker", -1)
                (activity as? MainActivity)?.goToMain()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                Toast.makeText(context, "Клиенты должны ввести Email!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(context, "Неверный формат Email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val client = dao.getClientByEmail(login, password, email)

            if (client != null) {
                prefs.saveUser(client.login, client.password, "client", client.id)
                (activity as? MainActivity)?.goToMain()
            } else {
                Toast.makeText(context, "Неверный логин, пароль или Email", Toast.LENGTH_SHORT).show()
            }
        }

        btnRegister.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val ageStr = etAge.text.toString().trim()

            if (login.isEmpty() || password.isEmpty() || email.isEmpty() || ageStr.isEmpty()) {
                Toast.makeText(context, "Заполните все поля для регистрации!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(context, "Неверный формат Email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val age = ageStr.toIntOrNull()
            if (age == null || age < 0 || age > 120) {
                Toast.makeText(context, "Введите корректный возраст (0-120)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (login == "admin" || dao.getClientByLogin(login) != null) {
                Toast.makeText(context, "Этот логин уже занят!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (dao.getClientByEmailOnly(email) != null) {
                Toast.makeText(context, "Этот Email уже зарегистрирован!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dao.insertClient(Client(login = login, password = password, email = email, age = age))
            Toast.makeText(context, "Регистрация успешна! Теперь войдите.", Toast.LENGTH_LONG).show()
        }
    }
}