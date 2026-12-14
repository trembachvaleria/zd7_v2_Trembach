package com.example.zd7_v2_trembach

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.zd7_v2_trembach.data.CinemaRepository
import com.example.zd7_v2_trembach.data.PrefsHelper
import com.example.zd7_v2_trembach.data.Ticket
import com.squareup.picasso.Picasso

class MovieDetailFragment(val movieId: Int) : Fragment(R.layout.fragment_movie_detail) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val imgPoster = view.findViewById<ImageView>(R.id.imgDetailPoster)
        val tvTitle = view.findViewById<TextView>(R.id.tvDetailTitle)
        val tvGenre = view.findViewById<TextView>(R.id.tvDetailGenre)
        val tvDesc = view.findViewById<TextView>(R.id.tvDetailDesc)
        val llBuyTicket = view.findViewById<LinearLayout>(R.id.llBuyTicket)
        val llAdminActions = view.findViewById<LinearLayout>(R.id.llAdminActions)

        val tvPriceInfo = view.findViewById<TextView>(R.id.tvPriceInfo)
        val spinnerTime = view.findViewById<Spinner>(R.id.spinnerTime)
        val btnBuy = view.findViewById<Button>(R.id.btnBuy)

        val btnEdit = view.findViewById<Button>(R.id.btnEdit)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        val dao = CinemaRepository.getDao()
        val prefs = PrefsHelper(requireContext())
        val role = prefs.getRole()

        val movie = dao.getMovieById(movieId)
        if (movie != null) {
            tvTitle.text = movie.title
            tvGenre.text = movie.genre
            tvDesc.text = movie.description

            if (movie.ageLimit > 0) {
                tvDesc.text = "${movie.description}\n\nВозрастное ограничение: ${movie.ageLimit}+"
            }

            Picasso.get()
                .load(movie.imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .into(imgPoster)
        }

        if (role == "client") {
            llBuyTicket.visibility = View.VISIBLE
            llAdminActions.visibility = View.GONE

            val clientId = prefs.getClientId()
            val client = dao.getClient(prefs.getLogin(), prefs.getPassword())
            var finalPrice = 350

            if (client != null && (client.age < 18 || client.age > 60)) {
                finalPrice = (finalPrice * 0.5).toInt()
                tvPriceInfo.text = "Цена: $finalPrice руб. (Скидка 50% применена!)"
            } else {
                tvPriceInfo.text = "Цена: $finalPrice руб."
            }

            val times = mutableListOf<String>()
            for (hour in 9..23) {
                times.add(String.format("%02d:00", hour))
                times.add(String.format("%02d:30", hour))
            }

            //val times = listOf("10:00", "12:00", "14:00", "16:00", "18:00", "20:00", "22:00")
            val adapterSpinner = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, times)
            adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerTime.adapter = adapterSpinner

            btnBuy.setOnClickListener {
                val selectedTime = spinnerTime.selectedItem.toString()
                val movieDuration = movie?.duration ?: 120

                if (client == null) {
                    Toast.makeText(context, "Ошибка: клиент не найден. Войдите заново.", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                if (movie != null && movie.ageLimit > 0 && client.age < movie.ageLimit) {
                    Toast.makeText(context, "Вам нет ${movie.ageLimit} лет для просмотра этого фильма!", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                val allClientTickets = dao.getTicketsByClient(clientId)

                fun timeToMinutes(time: String): Int {
                    val parts = time.split(":")
                    return parts[0].toInt() * 60 + parts[1].toInt()
                }

                val newStart = timeToMinutes(selectedTime)
                val newEnd = newStart + movieDuration

                var hasOverlap = false
                for (ticket in allClientTickets) {
                    val existingMovie = dao.getMovieById(ticket.movieId)
                    val existingDuration = existingMovie?.duration ?: 120

                    val existingStart = timeToMinutes(ticket.time)
                    val existingEnd = existingStart + existingDuration

                    if (newStart < existingEnd && existingStart < newEnd) {
                        hasOverlap = true
                        Toast.makeText(context, "Пересечение с сеансом фильма: ${existingMovie?.title} (${ticket.time})", Toast.LENGTH_LONG).show()
                        break
                    }
                }

                if (hasOverlap) {
                    return@setOnClickListener
                }

                val ticket = Ticket(
                    movieId = movieId,
                    clientId = clientId,
                    time = selectedTime,
                    price = finalPrice
                )
                dao.insertTicket(ticket)
                Toast.makeText(context, "Билет куплен на $selectedTime!", Toast.LENGTH_SHORT).show()
                (activity as? MainActivity)?.goToMain()
            }

        } else if (role == "worker") {
            llBuyTicket.visibility = View.GONE
            llAdminActions.visibility = View.VISIBLE

            btnDelete.setOnClickListener {
                dao.deleteMovie(movieId)
                Toast.makeText(context, "Фильм удален", Toast.LENGTH_SHORT).show()
                (activity as? MainActivity)?.goToMain()
            }

            btnEdit.setOnClickListener {
                (activity as? MainActivity)?.goToEditMovie(movieId)
            }
        }
    }
}