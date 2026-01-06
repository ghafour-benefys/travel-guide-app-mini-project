package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val passwordHash: String, // In production, use proper hashing
    val country: String? = null,
    val preferredLanguage: String = "en", // "en" or "fr"
    val interests: List<String> = emptyList(), // ["culture", "food", "shopping", "nature"]
    val role: String = "user", // "user" or "admin"
    val emailVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

