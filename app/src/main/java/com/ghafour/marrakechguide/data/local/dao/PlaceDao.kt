package com.ghafour.marrakechguide.data.local.dao

import androidx.room.*
import com.ghafour.marrakechguide.data.model.Place
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {
    @Query("SELECT * FROM places ORDER BY ratingAvg DESC, ratingCount DESC LIMIT :limit")
    fun getTrendingPlaces(limit: Int = 10): Flow<List<Place>>

    @Query("SELECT * FROM places WHERE categoryId = :categoryId ORDER BY ratingAvg DESC")
    fun getPlacesByCategory(categoryId: String): Flow<List<Place>>

    @Query("SELECT * FROM places WHERE id = :placeId")
    suspend fun getPlaceById(placeId: String): Place?

    @Query("SELECT * FROM places WHERE id = :placeId")
    fun getPlaceByIdFlow(placeId: String): Flow<Place?>

    @Query("""
        SELECT * FROM places 
        WHERE name LIKE '%' || :query || '%' 
           OR descriptionShort LIKE '%' || :query || '%'
           OR tags LIKE '%' || :query || '%'
        ORDER BY ratingAvg DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun searchPlaces(query: String, limit: Int = 20, offset: Int = 0): List<Place>

    @Query("""
        SELECT * FROM places 
        WHERE categoryId = :categoryId 
          AND priceLevel <= :maxPrice
          AND ratingAvg >= :minRating
        ORDER BY ratingAvg DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getFilteredPlaces(
        categoryId: String?,
        maxPrice: Int = 4,
        minRating: Double = 0.0,
        limit: Int = 20,
        offset: Int = 0
    ): List<Place>

    @Query("SELECT * FROM places WHERE id IN (:placeIds)")
    suspend fun getPlacesByIds(placeIds: List<String>): List<Place>

    @Query("SELECT * FROM places ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllPlaces(limit: Int = 20, offset: Int = 0): List<Place>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlace(place: Place)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaces(places: List<Place>)

    @Update
    suspend fun updatePlace(place: Place)

    @Delete
    suspend fun deletePlace(place: Place)

    @Query("DELETE FROM places WHERE id = :placeId")
    suspend fun deletePlaceById(placeId: String)
}

