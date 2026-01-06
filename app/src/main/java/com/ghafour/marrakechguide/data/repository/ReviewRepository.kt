package com.ghafour.marrakechguide.data.repository

import com.ghafour.marrakechguide.data.local.dao.PlaceDao
import com.ghafour.marrakechguide.data.local.dao.ReviewDao
import com.ghafour.marrakechguide.data.model.Review
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ReviewRepository(
    private val reviewDao: ReviewDao,
    private val placeDao: PlaceDao
) {
    
    fun getReviewsByPlace(placeId: String): Flow<List<Review>> {
        return reviewDao.getReviewsByPlace(placeId)
    }

    suspend fun getReviewsByPlacePaged(placeId: String, limit: Int = 20, offset: Int = 0): List<Review> {
        return reviewDao.getReviewsByPlacePaged(placeId, limit, offset)
    }

    fun getReviewsByUser(userId: String): Flow<List<Review>> {
        return reviewDao.getReviewsByUser(userId)
    }

    suspend fun getReviewById(reviewId: String): Review? {
        return reviewDao.getReviewById(reviewId)
    }

    suspend fun createReview(
        placeId: String,
        userId: String,
        userName: String,
        rating: Int,
        text: String
    ): Result<Review> {
        return try {
            if (rating < 1 || rating > 5) {
                return Result.failure(Exception("Rating must be between 1 and 5"))
            }

            val review = Review(
                id = UUID.randomUUID().toString(),
                placeId = placeId,
                userId = userId,
                userName = userName,
                rating = rating,
                text = text
            )
            reviewDao.insertReview(review)
            
            // Update place rating
            updatePlaceRating(placeId)
            
            Result.success(review)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateReview(review: Review): Result<Unit> {
        return try {
            reviewDao.updateReview(review.copy(updatedAt = System.currentTimeMillis()))
            updatePlaceRating(review.placeId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteReview(reviewId: String, placeId: String): Result<Unit> {
        return try {
            reviewDao.deleteReviewById(reviewId)
            updatePlaceRating(placeId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun updatePlaceRating(placeId: String) {
        val avgRating = reviewDao.getAverageRating(placeId) ?: 0.0
        val ratingCount = reviewDao.getReviewCount(placeId)
        
        val place = placeDao.getPlaceById(placeId)
        place?.let {
            placeDao.updatePlace(it.copy(
                ratingAvg = avgRating,
                ratingCount = ratingCount,
                updatedAt = System.currentTimeMillis()
            ))
        }
    }
}

