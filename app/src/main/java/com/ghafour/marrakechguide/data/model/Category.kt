package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val id: String,
    val name: String,
    val nameFr: String? = null, // French translation
    val icon: String? = null, // Icon resource name or URL
    val createdAt: Long = System.currentTimeMillis()
)

