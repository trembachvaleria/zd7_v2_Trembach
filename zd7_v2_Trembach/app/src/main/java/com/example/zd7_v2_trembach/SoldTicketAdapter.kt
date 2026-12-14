package com.example.zd7_v2_trembach

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v2_trembach.data.CinemaDao
import com.example.zd7_v2_trembach.data.Ticket

class SoldTicketAdapter(
    private val tickets: List<Ticket>,
    private val dao: CinemaDao
) : RecyclerView.Adapter<SoldTicketAdapter.SoldTicketViewHolder>() {

    class SoldTicketViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMovie: TextView = view.findViewById(R.id.tvSoldMovie)
        val tvClient: TextView = view.findViewById(R.id.tvSoldClient)
        val tvTime: TextView = view.findViewById(R.id.tvSoldTime)
        val tvPrice: TextView = view.findViewById(R.id.tvSoldPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SoldTicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_sold_ticket, parent, false)
        return SoldTicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: SoldTicketViewHolder, position: Int) {
        val ticket = tickets[position]
        val movie = dao.getMovieById(ticket.movieId)
        val client = dao.getAllClients().find { it.id == ticket.clientId }

        holder.tvMovie.text = "Фильм: ${movie?.title ?: "Удален"}"
        holder.tvClient.text = "Клиент: ${client?.login ?: "Неизвестен"}"
        holder.tvTime.text = "Время: ${ticket.time}"
        holder.tvPrice.text = "Цена: ${ticket.price} руб."
    }

    override fun getItemCount() = tickets.size
}