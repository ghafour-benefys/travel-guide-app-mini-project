package com.ghafour.marrakechguide.data.repository

import com.ghafour.marrakechguide.data.local.dao.ItineraryDao
import com.ghafour.marrakechguide.data.local.dao.ItineraryItemDao
import com.ghafour.marrakechguide.data.local.dao.PlaceDao
import com.ghafour.marrakechguide.data.model.Itinerary
import com.ghafour.marrakechguide.data.model.ItineraryItem
import com.ghafour.marrakechguide.data.model.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.util.UUID

class ItineraryRepository(
    private val itineraryDao: ItineraryDao,
    private val itineraryItemDao: ItineraryItemDao,
    private val placeDao: PlaceDao
) {
    
    fun getItinerariesByUser(userId: String): Flow<List<Itinerary>> {
        return itineraryDao.getItinerariesByUser(userId)
    }

    suspend fun getItineraryById(itineraryId: String): Itinerary? {
        return itineraryDao.getItineraryById(itineraryId)
    }

    fun getItineraryByIdFlow(itineraryId: String): Flow<Itinerary?> {
        return itineraryDao.getItineraryByIdFlow(itineraryId)
    }

    fun getItineraryPlaces(itineraryId: String): Flow<List<Place>> {
        return itineraryItemDao.getItemsByItinerary(itineraryId).combine(
            itineraryItemDao.getItemsByItinerary(itineraryId)
        ) { items, _ ->
            if (items.isEmpty()) {
                emptyList()
            } else {
                val placeIds = items.sortedBy { it.order }.map { it.placeId }
                placeDao.getPlacesByIds(placeIds)
            }
        }
    }

    suspend fun createItinerary(
        userId: String,
        title: String,
        startDate: Long? = null,
        endDate: Long? = null,
        notes: String? = null
    ): Result<Itinerary> {
        return try {
            val itinerary = Itinerary(
                id = UUID.randomUUID().toString(),
                userId = userId,
                title = title,
                startDate = startDate,
                endDate = endDate,
                notes = notes
            )
            itineraryDao.insertItinerary(itinerary)
            Result.success(itinerary)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateItinerary(itinerary: Itinerary): Result<Unit> {
        return try {
            itineraryDao.updateItinerary(itinerary)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteItinerary(itineraryId: String): Result<Unit> {
        return try {
            itineraryItemDao.deleteAllItemsByItinerary(itineraryId)
            itineraryDao.deleteItineraryById(itineraryId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addPlaceToItinerary(itineraryId: String, placeId: String): Result<Unit> {
        return try {
            val existing = itineraryItemDao.getItem(itineraryId, placeId)
            if (existing != null) {
                return Result.success(Unit) // Already added
            }

            val maxOrder = itineraryItemDao.getPlaceIdsByItinerary(itineraryId).size
            val item = ItineraryItem(
                itineraryId = itineraryId,
                placeId = placeId,
                order = maxOrder
            )
            itineraryItemDao.insertItem(item)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removePlaceFromItinerary(itineraryId: String, placeId: String): Result<Unit> {
        return try {
            itineraryItemDao.deleteItem(itineraryId, placeId)
            // Reorder remaining items
            val items = itineraryItemDao.getItemsByItinerary(itineraryId).first()
            items.forEachIndexed { index, item ->
                if (item.order != index) {
                    itineraryItemDao.updateItemOrder(item.id, index)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reorderPlaces(itineraryId: String, placeIds: List<String>): Result<Unit> {
        return try {
            val items = itineraryItemDao.getItemsByItinerary(itineraryId).first()
            placeIds.forEachIndexed { newOrder, placeId ->
                val item = items.find { it.placeId == placeId }
                item?.let {
                    if (it.order != newOrder) {
                        itineraryItemDao.updateItemOrder(it.id, newOrder)
                    }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

