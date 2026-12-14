package com.example.zd7_v2_trembach

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.zd7_v2_trembach.data.CinemaRepository
import com.example.zd7_v2_trembach.data.Client

class EditClientFragment(val clientId: Int) : Fragment(R.layout.fragment_edit_client) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etLogin = view.findViewById<EditText>(R.id.etEditLogin)
        val etPassword = view.findViewById<EditText>(R.id.etEditPassword)
        val etEmail = view.findViewById<EditText>(R.id.etEditEmail)
        val etAge = view.findViewById<EditText>(R.id.etEditAge)
        val btnSave = view.findViewById<Button>(R.id.btnSaveClient)

        val dao = CinemaRepository.getDao()
        val client = dao.getClientById(clientId)

        if (client != null) {
            etLogin.setText(client.login)
            etPassword.setText(client.password)
            etEmail.setText(client.email)
            etAge.setText(client.age.toString())
        }

        btnSave.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val ageStr = etAge.text.toString().trim()

            if (login.isEmpty() || password.isEmpty() || email.isEmpty() || ageStr.isEmpty()) {
                Toast.makeText(context, "Заполните все поля!", Toast.LENGTH_SHORT).show()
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

            if (dao.getClientByLoginExceptId(login, clientId) != null) {
                Toast.makeText(context, "Этот логин уже занят другим клиентом!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (dao.getClientByEmailExceptId(email, clientId) != null) {
                Toast.makeText(context, "Этот Email уже занят другим клиентом!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updatedClient = Client(id = clientId, login = login, password = password, email = email, age = age)
            dao.updateClient(updatedClient)
            Toast.makeText(context, "Данные клиента обновлены!", Toast.LENGTH_SHORT).show()
            (activity as? MainActivity)?.goToClients()
        }
    }
}