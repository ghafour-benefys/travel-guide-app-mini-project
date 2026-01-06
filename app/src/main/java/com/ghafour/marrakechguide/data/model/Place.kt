package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.ghafour.marrakechguide.data.local.converters.ListConverters

@Entity(tableName = "places")
@TypeConverters(ListConverters::class)
data class Place(
    @PrimaryKey
    val id: String,
    val name: String,
    val nameFr: String? = null,
    val categoryId: String,
    val descriptionShort: String,
    val descriptionShortFr: String? = null,
    val descriptionLong: String,
    val descriptionLongFr: String? = null,
    val photos: List<String> = emptyList(), // URLs or resource paths
    val lat: Double,
    val lng: Double,
    val address: String,
    val addressFr: String? = null,
    val openingHours: String? = null, // JSON string or formatted text
    val priceLevel: Int = 0, // 0 = free, 1 = $, 2 = $$, 3 = $$$, 4 = $$$$
    val entryFee: String? = null, // e.g., "50 MAD" or "Free"
    val tags: List<String> = emptyList(), // ["historic", "photography", "family-friendly"]
    val phone: String? = null,
    val website: String? = null,
    val ratingAvg: Double = 0.0,
    val ratingCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

