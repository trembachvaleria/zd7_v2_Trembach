package com.example.zd7_v2_trembach

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v2_trembach.data.CinemaDao
import com.example.zd7_v2_trembach.data.Client

class ClientAdapter(
    private val clients: List<Client>,
    private val dao: CinemaDao,
    private val onDelete: (Client) -> Unit,
    private val onEdit: (Client) -> Unit
) : RecyclerView.Adapter<ClientAdapter.ClientViewHolder>() {

    class ClientViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLogin: TextView = view.findViewById(R.id.tvClientLogin)
        val tvAge: TextView = view.findViewById(R.id.tvClientAge)
        val tvTickets: TextView = view.findViewById(R.id.tvClientTickets)
        val btnEdit: Button = view.findViewById(R.id.btnEditClient)
        val btnDelete: Button = view.findViewById(R.id.btnDeleteClient)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_client, parent, false)
        return ClientViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClientViewHolder, position: Int) {
        val client = clients[position]
        holder.tvLogin.text = "Логин: ${client.login}"
        holder.tvAge.text = "Возраст: ${client.age}"

        val tickets = dao.getTicketsByClient(client.id)
        if (tickets.isEmpty()) {
            holder.tvTickets.text = "Билетов нет"
        } else {
            val grouped = tickets.groupBy { it.movieId }
            val text = StringBuilder("Билеты:\n")
            grouped.forEach { (movieId, tks) ->
                val movie = dao.getMovieById(movieId)
                val times = tks.joinToString(", ") { it.time }
                text.append("• ${movie?.title ?: "Фильм удален"}: $times\n")
            }
            holder.tvTickets.text = text.toString()
        }

        holder.btnEdit.setOnClickListener { onEdit(client) }

        holder.btnDelete.setOnClickListener {
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Удаление клиента")
                .setMessage("Вы уверены, что хотите удалить клиента ${client.login}?")
                .setPositiveButton("Да") { _, _ ->
                    onDelete(client)
                }
                .setNegativeButton("Нет", null)
                .show()
        }
    }

    override fun getItemCount() = clients.size
}