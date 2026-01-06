package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "itineraries",
    indices = [Index(value = ["userId"])]
)
data class Itinerary(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

