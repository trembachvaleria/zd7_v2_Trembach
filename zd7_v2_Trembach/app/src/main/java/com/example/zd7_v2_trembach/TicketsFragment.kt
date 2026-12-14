package com.example.zd7_v2_trembach

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v2_trembach.data.CinemaRepository
import com.example.zd7_v2_trembach.data.PrefsHelper

class TicketsFragment : Fragment(R.layout.fragment_tickets) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerTickets)
        val dao = CinemaRepository.getDao()
        val prefs = PrefsHelper(requireContext())

        val tickets = dao.getTicketsByClient(prefs.getClientId())

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = TicketAdapter(tickets)
    }
}