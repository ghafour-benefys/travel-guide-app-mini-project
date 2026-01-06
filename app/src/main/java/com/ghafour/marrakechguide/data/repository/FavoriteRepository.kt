package com.ghafour.marrakechguide.data.repository

import com.ghafour.marrakechguide.data.local.dao.FavoriteDao
import com.ghafour.marrakechguide.data.local.dao.PlaceDao
import com.ghafour.marrakechguide.data.model.Favorite
import com.ghafour.marrakechguide.data.model.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class FavoriteRepository(
    private val favoriteDao: FavoriteDao,
    private val placeDao: PlaceDao
) {
    
    fun getFavoritePlaces(userId: String): Flow<List<Place>> {
        return favoriteDao.getFavoritePlaceIds(userId).combine(
            favoriteDao.getFavoritesByUser(userId)
        ) { placeIds, favorites ->
            if (placeIds.isEmpty()) {
                emptyList()
            } else {
                val places = placeDao.getPlacesByIds(placeIds)
                // Sort by favorite creation time (most recent first)
                val favoriteMap = favorites.associateBy { it.placeId }
                places.sortedByDescending { favoriteMap[it.id]?.createdAt ?: 0L }
            }
        }
    }

    fun getFavoritePlaceIds(userId: String): Flow<List<String>> {
        return favoriteDao.getFavoritePlaceIds(userId)
    }

    suspend fun isFavorite(userId: String, placeId: String): Boolean {
        return favoriteDao.isFavorite(userId, placeId) > 0
    }

    suspend fun addFavorite(userId: String, placeId: String): Result<Unit> {
        return try {
            val existing = favoriteDao.getFavorite(userId, placeId)
            if (existing != null) {
                return Result.success(Unit) // Already favorited
            }

            val favorite = Favorite(
                userId = userId,
                placeId = placeId
            )
            favoriteDao.insertFavorite(favorite)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFavorite(userId: String, placeId: String): Result<Unit> {
        return try {
            favoriteDao.deleteFavorite(userId, placeId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

