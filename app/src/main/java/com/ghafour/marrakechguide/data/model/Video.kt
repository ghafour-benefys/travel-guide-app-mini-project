package com.ghafour.marrakechguide.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class Video(
    @PrimaryKey
    val id: String,
    val title: String,
    val titleFr: String? = null,
    val caption: String, // Short 1-line description
    val captionFr: String? = null,
    val thumbnailUrl: String, // Video thumbnail/preview image
    val videoUrl: String? = null, // Optional video URL for playback
    val categoryId: String, // Links to category (cat_riads, cat_souks, etc.)
    val rating: Double = 0.0, // Optional rating/popularity
    val viewCount: Int = 0, // Optional view count
    val duration: String? = null, // Optional video duration (e.g., "2:30")
    val createdAt: Long = System.currentTimeMillis()
)

