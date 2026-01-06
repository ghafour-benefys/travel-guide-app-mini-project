package com.ghafour.marrakechguide.data.local.dao

import androidx.room.*
import com.ghafour.marrakechguide.data.model.Review
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE placeId = :placeId ORDER BY createdAt DESC")
    fun getReviewsByPlace(placeId: String): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE placeId = :placeId ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getReviewsByPlacePaged(placeId: String, limit: Int = 20, offset: Int = 0): List<Review>

    @Query("SELECT * FROM reviews WHERE userId = :userId ORDER BY createdAt DESC")
    fun getReviewsByUser(userId: String): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE id = :reviewId")
    suspend fun getReviewById(reviewId: String): Review?

    @Query("SELECT AVG(rating) FROM reviews WHERE placeId = :placeId")
    suspend fun getAverageRating(placeId: String): Double?

    @Query("SELECT COUNT(*) FROM reviews WHERE placeId = :placeId")
    suspend fun getReviewCount(placeId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review)

    @Update
    suspend fun updateReview(review: Review)

    @Delete
    suspend fun deleteReview(review: Review)

    @Query("DELETE FROM reviews WHERE id = :reviewId")
    suspend fun deleteReviewById(reviewId: String)
}

