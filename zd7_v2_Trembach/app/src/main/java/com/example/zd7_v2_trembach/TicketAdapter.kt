package com.example.zd7_v2_trembach

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v2_trembach.data.CinemaRepository
import com.example.zd7_v2_trembach.data.Ticket

class TicketAdapter(private val tickets: List<Ticket>) : RecyclerView.Adapter<TicketAdapter.TicketViewHolder>() {

    class TicketViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMovieTitle: TextView = view.findViewById(R.id.tvTicketMovieTitle)
        val tvTime: TextView = view.findViewById(R.id.tvTicketTime)
        val tvPrice: TextView = view.findViewById(R.id.tvTicketPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ticket, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        val ticket = tickets[position]
        val movie = CinemaRepository.getDao().getMovieById(ticket.movieId)

        holder.tvMovieTitle.text = movie?.title ?: "Фильм удален"
        holder.tvTime.text = "Сеанс: ${ticket.time}"
        holder.tvPrice.text = "Цена: ${ticket.price} руб."
    }

    override fun getItemCount() = tickets.size
}