package com.ghafour.marrakechguide.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ghafour.marrakechguide.data.local.converters.ListConverters
import com.ghafour.marrakechguide.data.local.dao.*
import com.ghafour.marrakechguide.data.model.*

@Database(
    entities = [
        User::class,
        Category::class,
        Place::class,
        Review::class,
        Favorite::class,
        Itinerary::class,
        ItineraryItem::class,
        Experience::class,
        Video::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(ListConverters::class)
abstract class MarrakechDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun placeDao(): PlaceDao
    abstract fun reviewDao(): ReviewDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun itineraryDao(): ItineraryDao
    abstract fun itineraryItemDao(): ItineraryItemDao
    abstract fun experienceDao(): ExperienceDao
    abstract fun videoDao(): VideoDao
}

