package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "itinerary_items",
    indices = [Index(value = ["itineraryId"]), Index(value = ["placeId"])]
)
data class ItineraryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val itineraryId: String,
    val placeId: String,
    val order: Int = 0, // For sorting/reordering
    val addedAt: Long = System.currentTimeMillis()
)

