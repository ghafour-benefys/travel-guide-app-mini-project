package com.ghafour.marrakechguide.data.local.dao

import androidx.room.*
import com.ghafour.marrakechguide.data.model.ItineraryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ItineraryItemDao {
    @Query("SELECT * FROM itinerary_items WHERE itineraryId = :itineraryId ORDER BY `order` ASC")
    fun getItemsByItinerary(itineraryId: String): Flow<List<ItineraryItem>>

    @Query("SELECT placeId FROM itinerary_items WHERE itineraryId = :itineraryId ORDER BY `order` ASC")
    suspend fun getPlaceIdsByItinerary(itineraryId: String): List<String>

    @Query("SELECT * FROM itinerary_items WHERE itineraryId = :itineraryId AND placeId = :placeId")
    suspend fun getItem(itineraryId: String, placeId: String): ItineraryItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItineraryItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ItineraryItem>)

    @Update
    suspend fun updateItem(item: ItineraryItem)

    @Delete
    suspend fun deleteItem(item: ItineraryItem)

    @Query("DELETE FROM itinerary_items WHERE itineraryId = :itineraryId AND placeId = :placeId")
    suspend fun deleteItem(itineraryId: String, placeId: String)

    @Query("DELETE FROM itinerary_items WHERE itineraryId = :itineraryId")
    suspend fun deleteAllItemsByItinerary(itineraryId: String)

    @Query("UPDATE itinerary_items SET `order` = :newOrder WHERE id = :itemId")
    suspend fun updateItemOrder(itemId: Long, newOrder: Int)
}

