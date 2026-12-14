package com.example.zd7_v2_trembach

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v2_trembach.data.CinemaRepository

class ClientsFragment : Fragment(R.layout.fragment_clients) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerClients)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmptyClients)
        val dao = CinemaRepository.getDao()

        fun loadClients() {
            val clients = dao.getAllClients()
            if (clients.isEmpty()) {
                tvEmpty.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            } else {
                tvEmpty.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                recycler.layoutManager = LinearLayoutManager(requireContext())
                recycler.adapter = ClientAdapter(
                    clients = clients,
                    dao = dao,
                    onDelete = { client ->
                        dao.deleteClient(client.id)
                        Toast.makeText(context, "Клиент удален", Toast.LENGTH_SHORT).show()
                        loadClients()
                    },
                    onEdit = { client ->
                        (activity as? MainActivity)?.goToEditClient(client.id)
                    }
                )
            }
        }

        loadClients()
    }
}