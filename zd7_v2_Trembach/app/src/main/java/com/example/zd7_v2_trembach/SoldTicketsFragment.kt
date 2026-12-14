package com.example.zd7_v2_trembach

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v2_trembach.data.CinemaRepository

class SoldTicketsFragment : Fragment(R.layout.fragment_sold_tickets) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerSoldTickets)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmptySoldTickets)
        val dao = CinemaRepository.getDao()

        val tickets = dao.getAllTickets()

        if (tickets.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            recycler.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            recycler.visibility = View.VISIBLE
            recycler.layoutManager = LinearLayoutManager(requireContext())
            recycler.adapter = SoldTicketAdapter(tickets, dao)
        }
    }
}
