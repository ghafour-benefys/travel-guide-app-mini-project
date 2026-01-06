package com.ghafour.marrakechguide.data.local.dao

import androidx.room.*
import com.ghafour.marrakechguide.data.model.Favorite
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY createdAt DESC")
    fun getFavoritesByUser(userId: String): Flow<List<Favorite>>

    @Query("SELECT placeId FROM favorites WHERE userId = :userId")
    fun getFavoritePlaceIds(userId: String): Flow<List<String>>

    @Query("SELECT * FROM favorites WHERE userId = :userId AND placeId = :placeId")
    suspend fun getFavorite(userId: String, placeId: String): Favorite?

    @Query("SELECT COUNT(*) FROM favorites WHERE userId = :userId AND placeId = :placeId")
    suspend fun isFavorite(userId: String, placeId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: Favorite)

    @Delete
    suspend fun deleteFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE userId = :userId AND placeId = :placeId")
    suspend fun deleteFavorite(userId: String, placeId: String)
}

