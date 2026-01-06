package com.ghafour.marrakechguide.data.local.dao

import androidx.room.*
import com.ghafour.marrakechguide.data.model.Itinerary
import kotlinx.coroutines.flow.Flow

@Dao
interface ItineraryDao {
    @Query("SELECT * FROM itineraries WHERE userId = :userId ORDER BY createdAt DESC")
    fun getItinerariesByUser(userId: String): Flow<List<Itinerary>>

    @Query("SELECT * FROM itineraries WHERE id = :itineraryId")
    suspend fun getItineraryById(itineraryId: String): Itinerary?

    @Query("SELECT * FROM itineraries WHERE id = :itineraryId")
    fun getItineraryByIdFlow(itineraryId: String): Flow<Itinerary?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItinerary(itinerary: Itinerary)

    @Update
    suspend fun updateItinerary(itinerary: Itinerary)

    @Delete
    suspend fun deleteItinerary(itinerary: Itinerary)

    @Query("DELETE FROM itineraries WHERE id = :itineraryId")
    suspend fun deleteItineraryById(itineraryId: String)
}

