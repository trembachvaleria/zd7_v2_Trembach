package com.example.zd7_v2_trembach.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Ticket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val movieId: Int,
    val clientId: Int,
    val time: String,
    val price: Int
)