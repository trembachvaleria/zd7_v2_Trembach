package com.example.zd7_v2_trembach

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.zd7_v2_trembach.data.CinemaRepository
import com.example.zd7_v2_trembach.data.Movie
import com.android.volley.NetworkResponse
import com.android.volley.Response
import com.android.volley.toolbox.HttpHeaderParser
import org.json.JSONObject

class AddMovieFragment(val editMovieId: Int = -1) : Fragment(R.layout.fragment_add_movie) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvHeader = view.findViewById<TextView>(R.id.tvHeader)
        val llApiSearch = view.findViewById<LinearLayout>(R.id.llApiSearch)
        val etApiQuery = view.findViewById<EditText>(R.id.etApiQuery)
        val btnSearchApi = view.findViewById<Button>(R.id.btnSearchApi)

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etGenre = view.findViewById<EditText>(R.id.etGenre)
        val etImageUrl = view.findViewById<EditText>(R.id.etImageUrl)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val etAgeLimit = view.findViewById<EditText>(R.id.etAgeLimit)
        val etDuration = view.findViewById<EditText>(R.id.etDuration)
        val btnSave = view.findViewById<Button>(R.id.btnSaveMovie)

        val dao = CinemaRepository.getDao()

        if (editMovieId != -1) {
            tvHeader.text = "Редактирование фильма"
            llApiSearch.visibility = View.GONE
            val movie = dao.getMovieById(editMovieId)
            if (movie != null) {
                etTitle.setText(movie.title)
                etGenre.setText(movie.genre)
                etImageUrl.setText(movie.imageUrl)
                etDescription.setText(movie.description)
                etAgeLimit.setText(movie.ageLimit.toString())
                etDuration.setText(movie.duration.toString())
            }
        }

        btnSearchApi.setOnClickListener {
            val query = etApiQuery.text.toString().trim()
            if (query.isEmpty()) return@setOnClickListener

            val url = "https://kinopoiskapiunofficial.tech/api/v2.1/films/search-by-keyword?keyword=$query&page=1"

            val request = object : StringRequest(
                Request.Method.GET, url,
                { response ->
                    try {
                        val json = JSONObject(response)
                        val films = json.getJSONArray("films")
                        if (films.length() > 0) {
                            val film = films.getJSONObject(0)
                            etTitle.setText(film.getString("nameRu"))
                            etDescription.setText(film.optString("description", "Описание отсутствует"))
                            etImageUrl.setText(film.getString("posterUrl"))

                            val genres = film.getJSONArray("genres")
                            if (genres.length() > 0) {
                                etGenre.setText(genres.getJSONObject(0).getString("genre"))
                            }

                            val ageLimitStr = film.optString("ratingAgeLimits", "0")
                            val age = ageLimitStr.replace("age", "").replace("+", "").toIntOrNull() ?: 0
                            etAgeLimit.setText(age.toString())

                            val durationFromApi = film.optInt("filmLength", 120)
                            etDuration.setText(durationFromApi.toString())

                            Toast.makeText(context, "Данные загружены!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Фильм не найден", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Ошибка парсинга данных", Toast.LENGTH_SHORT).show()
                    }
                },
                { Toast.makeText(context, "Ошибка сети. Проверьте ключ API.", Toast.LENGTH_SHORT).show() }
            ) {
                override fun getHeaders(): MutableMap<String, String> {
                    return mutableMapOf("X-API-KEY" to "d3754c6c-30b6-4ea9-afef-b920831aa44b")
                }

                override fun parseNetworkResponse(response: NetworkResponse?): Response<String> {
                    val responseString = response?.data?.let { String(it, Charsets.UTF_8) } ?: ""
                    return Response.success(responseString, HttpHeaderParser.parseCacheHeaders(response))
                }
            }
            Volley.newRequestQueue(requireContext()).add(request)
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val genre = etGenre.text.toString().trim()
            val imageUrl = etImageUrl.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val ageLimit = etAgeLimit.text.toString().trim().toIntOrNull() ?: 0
            val duration = etDuration.text.toString().trim().toIntOrNull() ?: 120

            if (title.isEmpty() || genre.isEmpty() || imageUrl.isEmpty() || description.isEmpty()) {
                Toast.makeText(context, "Заполните все поля!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (editMovieId == -1) {
                val newMovie = Movie(title = title, genre = genre, imageUrl = imageUrl, description = description, ageLimit = ageLimit, duration = duration)
                dao.insertMovie(newMovie)
                Toast.makeText(context, "Фильм добавлен!", Toast.LENGTH_SHORT).show()
            } else {
                val updatedMovie = Movie(id = editMovieId, title = title, genre = genre, imageUrl = imageUrl, description = description, ageLimit = ageLimit, duration = duration)
                dao.updateMovie(updatedMovie)
                Toast.makeText(context, "Фильм обновлен!", Toast.LENGTH_SHORT).show()
            }
            (activity as? MainActivity)?.goToMain()
        }
    }
}