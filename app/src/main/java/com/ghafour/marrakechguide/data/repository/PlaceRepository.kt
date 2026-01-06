package com.ghafour.marrakechguide.data.repository

import com.ghafour.marrakechguide.data.local.dao.PlaceDao
import com.ghafour.marrakechguide.data.model.Place
import kotlinx.coroutines.flow.Flow

class PlaceRepository(private val placeDao: PlaceDao) {
    
    fun getTrendingPlaces(limit: Int = 10): Flow<List<Place>> {
        return placeDao.getTrendingPlaces(limit)
    }

    fun getPlacesByCategory(categoryId: String): Flow<List<Place>> {
        return placeDao.getPlacesByCategory(categoryId)
    }

    suspend fun getPlaceById(placeId: String): Place? {
        return placeDao.getPlaceById(placeId)
    }

    fun getPlaceByIdFlow(placeId: String): Flow<Place?> {
        return placeDao.getPlaceByIdFlow(placeId)
    }

    suspend fun searchPlaces(query: String, limit: Int = 20, offset: Int = 0): List<Place> {
        return placeDao.searchPlaces(query, limit, offset)
    }

    suspend fun getFilteredPlaces(
        categoryId: String? = null,
        maxPrice: Int = 4,
        minRating: Double = 0.0,
        limit: Int = 20,
        offset: Int = 0
    ): List<Place> {
        return placeDao.getFilteredPlaces(categoryId, maxPrice, minRating, limit, offset)
    }

    suspend fun getPlacesByIds(placeIds: List<String>): List<Place> {
        return placeDao.getPlacesByIds(placeIds)
    }

    suspend fun getAllPlaces(limit: Int = 20, offset: Int = 0): List<Place> {
        return placeDao.getAllPlaces(limit, offset)
    }

    suspend fun insertPlace(place: Place) {
        placeDao.insertPlace(place)
    }

    suspend fun insertPlaces(places: List<Place>) {
        placeDao.insertPlaces(places)
    }

    suspend fun updatePlace(place: Place) {
        placeDao.updatePlace(place)
    }

    suspend fun deletePlace(placeId: String) {
        placeDao.deletePlaceById(placeId)
    }
}

