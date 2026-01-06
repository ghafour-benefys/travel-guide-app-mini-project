package com.ghafour.marrakechguide.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    private var database: MarrakechDatabase? = null

    fun getDatabase(context: Context): MarrakechDatabase {
        if (database == null) {
            database = Room.databaseBuilder(
                context.applicationContext,
                MarrakechDatabase::class.java,
                "marrakech_database"
            )
                .fallbackToDestructiveMigration() // For development - drops and recreates DB on version change
                .build()
        }
        return database!!
    }
}

