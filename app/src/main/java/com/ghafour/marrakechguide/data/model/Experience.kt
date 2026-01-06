package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.ghafour.marrakechguide.data.local.converters.ListConverters

@Entity(tableName = "experiences")
@TypeConverters(ListConverters::class)
data class Experience(
    @PrimaryKey
    val id: String,
    val title: String,
    val titleFr: String? = null,
    val description: String,
    val descriptionFr: String? = null,
    val image: String, // URL or resource path
    val duration: String, // e.g., "2 hours", "Half day", "Full day"
    val price: String, // e.g., "150 MAD", "€25"
    val ratingAvg: Double = 0.0,
    val ratingCount: Int = 0,
    val tags: List<String> = emptyList(), // ["adventure", "culture", "photography"]
    val categoryId: String = "cat_experiences",
    val createdAt: Long = System.currentTimeMillis()
)

