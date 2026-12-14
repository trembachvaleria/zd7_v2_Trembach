package com.example.zd7_v2_trembach.data

import android.content.Context

class PrefsHelper(context: Context) {
    private val prefs = context.getSharedPreferences("cinema_prefs", Context.MODE_PRIVATE)

    fun saveUser(login: String, password: String, role: String, clientId: Int) {
        prefs.edit()
            .putString("LOGIN", login)
            .putString("PASSWORD", password)
            .putString("ROLE", role)
            .putInt("CLIENT_ID", clientId)
            .apply()
    }

    fun getLogin() = prefs.getString("LOGIN", "") ?: ""
    fun getPassword() = prefs.getString("PASSWORD", "") ?: ""
    fun getRole() = prefs.getString("ROLE", "") ?: ""
    fun getClientId() = prefs.getInt("CLIENT_ID", -1)
}