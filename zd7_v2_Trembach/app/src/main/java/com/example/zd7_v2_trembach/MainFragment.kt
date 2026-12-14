package com.example.zd7_v2_trembach

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v2_trembach.data.CinemaRepository
import com.example.zd7_v2_trembach.data.Movie
import com.example.zd7_v2_trembach.data.PrefsHelper
import androidx.activity.OnBackPressedCallback
import androidx.constraintlayout.helper.widget.Carousel

class MainFragment : Fragment(R.layout.fragment_main) {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: MovieAdapter
    private var moviesList: List<Movie> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val spinnerGenre = view.findViewById<Spinner>(R.id.spinnerGenre)
        val tvRole = view.findViewById<TextView>(R.id.tvRole)
        val btnAction = view.findViewById<Button>(R.id.btnAction)
        val btnMyTickets = view.findViewById<Button>(R.id.btnMyTickets)

        val motionLayout = view.findViewById<View>(R.id.motionLayout)
        val carousel = view.findViewById<Carousel>(R.id.carousel)

        recycler = view.findViewById(R.id.recyclerView)

        val prefs = PrefsHelper(requireContext())
        val role = prefs.getRole()
        val dao = CinemaRepository.getDao()

        adapter = MovieAdapter(moviesList) { movie ->
            (activity as? MainActivity)?.goToDetail(movie.id)
        }
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        tvRole.text = if (role == "client") "Клиент" else "Сотрудник"

        val genres = listOf("Все жанры", "Фантастика", "Драма", "Комедия", "Боевик")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, genres)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGenre.adapter = spinnerAdapter

        spinnerGenre.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                val selected = genres[position]
                if (selected == "Все жанры") {
                    loadMovies(dao, "")
                } else {
                    val filtered = dao.getMoviesByGenre(selected)
                    adapter.updateData(filtered)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        if (role == "worker") {
            motionLayout.visibility = View.VISIBLE
            btnAction.visibility = View.VISIBLE
            btnMyTickets.visibility = View.GONE

            btnAction.setOnClickListener { (activity as? MainActivity)?.goToAddMovie() }

            carousel.setAdapter(object : Carousel.Adapter {
                override fun count(): Int = 3

                override fun populate(view: View, index: Int) {
                    val textView = view as TextView
                    when (index) {
                        0 -> textView.text = "Фильмы"
                        1 -> textView.text = "Клиенты"
                        2 -> textView.text = "Билеты"
                    }
                }

                override fun onNewItem(index: Int) {
                    when (index) {
                        0 -> { }
                        1 -> (activity as? MainActivity)?.goToClients()
                        2 -> (activity as? MainActivity)?.goToSoldTickets()
                    }
                }
            })
        } else {
            motionLayout.visibility = View.GONE
            btnAction.visibility = View.GONE
            btnMyTickets.visibility = View.VISIBLE
            btnMyTickets.setOnClickListener { (activity as? MainActivity)?.goToTickets() }
        }

        loadMovies(dao, "")

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadMovies(dao, s.toString())
            }
        })

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { requireActivity().finish() }
        })
    }

    private fun loadMovies(dao: com.example.zd7_v2_trembach.data.CinemaDao, query: String) {
        moviesList = if (query.isEmpty()) dao.getAllMovies() else dao.searchMovies(query)
        adapter.updateData(moviesList)
    }
}