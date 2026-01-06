package com.ghafour.marrakechguide.data.local.dao

import androidx.room.*
import com.ghafour.marrakechguide.data.model.Experience
import kotlinx.coroutines.flow.Flow

@Dao
interface ExperienceDao {
    @Query("SELECT * FROM experiences ORDER BY ratingAvg DESC, ratingCount DESC LIMIT :limit")
    fun getTrendingExperiences(limit: Int = 10): Flow<List<Experience>>

    @Query("SELECT * FROM experiences WHERE id = :experienceId")
    suspend fun getExperienceById(experienceId: String): Experience?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperience(experience: Experience)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperiences(experiences: List<Experience>)

    @Update
    suspend fun updateExperience(experience: Experience)

    @Delete
    suspend fun deleteExperience(experience: Experience)
}

