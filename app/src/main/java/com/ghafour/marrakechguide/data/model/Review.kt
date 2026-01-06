package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "reviews",
    indices = [Index(value = ["placeId"]), Index(value = ["userId"])]
)
data class Review(
    @PrimaryKey
    val id: String,
    val placeId: String,
    val userId: String,
    val userName: String, // Denormalized for display
    val rating: Int, // 1-5
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

