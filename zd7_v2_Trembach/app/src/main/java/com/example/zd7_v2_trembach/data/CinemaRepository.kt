package com.example.zd7_v2_trembach.data

import android.content.Context
import androidx.room.Room

object CinemaRepository {
    private var db: AppDatabase? = null

    fun init(context: Context) {
        if (db == null) {
            db = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "cinema_db"
            ).allowMainThreadQueries().fallbackToDestructiveMigration().build()
        }
    }
    fun getDao(): CinemaDao = db!!.cinemaDao()
}