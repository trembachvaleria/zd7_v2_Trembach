package com.example.zd7_v2_trembach.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Movie(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val genre: String,
    val imageUrl: String,
    val description: String,
    val ageLimit: Int = 0,
    val duration: Int = 120
)