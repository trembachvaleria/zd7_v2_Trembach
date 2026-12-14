package com.example.zd7_v2_trembach

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.zd7_v2_trembach.data.CinemaRepository

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        CinemaRepository.init(this)

        if (savedInstanceState == null) {
            goToLogin()
        }
    }

    fun goToLogin() = replaceFragment(LoginFragment())

    fun goToMain() = replaceFragment(MainFragment())

    fun goToTickets() = replaceFragment(TicketsFragment())

    fun goToDetail(movieId: Int) = replaceFragment(MovieDetailFragment(movieId))

    fun goToAddMovie() = replaceFragment(AddMovieFragment())

    fun goToEditMovie(movieId: Int) = replaceFragment(AddMovieFragment(movieId))

    fun goToClients() = replaceFragment(ClientsFragment())

    fun goToSoldTickets() = replaceFragment(SoldTicketsFragment())

    fun goToEditClient(clientId: Int) = replaceFragment(EditClientFragment(clientId))


    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}