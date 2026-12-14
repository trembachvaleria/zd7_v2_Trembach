package com.example.zd7_v2_trembach.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Client::class, Movie::class, Ticket::class], version = 3)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cinemaDao(): CinemaDao
}