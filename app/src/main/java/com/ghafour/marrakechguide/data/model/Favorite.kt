package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "favorites",
    indices = [Index(value = ["userId"]), Index(value = ["placeId"])]
)
data class Favorite(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val placeId: String,
    val createdAt: Long = System.currentTimeMillis()
)

