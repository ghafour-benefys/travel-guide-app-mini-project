package com.ghafour.marrakechguide.data.repository

import com.ghafour.marrakechguide.data.local.dao.VideoDao
import com.ghafour.marrakechguide.data.model.Video
import kotlinx.coroutines.flow.Flow

class VideoRepository(
    private val videoDao: VideoDao
) {
    fun getVideosByCategory(categoryId: String): Flow<List<Video>> {
        return videoDao.getVideosByCategory(categoryId)
    }

    suspend fun getVideoById(videoId: String): Video? {
        return videoDao.getVideoById(videoId)
    }

    suspend fun insertVideo(video: Video) {
        videoDao.insertVideo(video)
    }

    suspend fun insertVideos(videos: List<Video>) {
        videoDao.insertVideos(videos)
    }
}

