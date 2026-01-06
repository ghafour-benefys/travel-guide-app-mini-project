package com.ghafour.marrakechguide.data.repository

import com.ghafour.marrakechguide.data.local.dao.ExperienceDao
import com.ghafour.marrakechguide.data.model.Experience
import kotlinx.coroutines.flow.Flow

class ExperienceRepository(
    private val experienceDao: ExperienceDao
) {
    fun getTrendingExperiences(limit: Int = 10): Flow<List<Experience>> {
        return experienceDao.getTrendingExperiences(limit)
    }

    suspend fun getExperienceById(experienceId: String): Experience? {
        return experienceDao.getExperienceById(experienceId)
    }

    suspend fun insertExperience(experience: Experience) {
        experienceDao.insertExperience(experience)
    }

    suspend fun insertExperiences(experiences: List<Experience>) {
        experienceDao.insertExperiences(experiences)
    }
}

