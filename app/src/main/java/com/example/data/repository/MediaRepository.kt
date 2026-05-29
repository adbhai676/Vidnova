package com.example.data.repository

import com.example.data.local.DownloadDao
import com.example.data.model.DownloadItem
import com.example.data.model.MediaInfo
import com.example.data.model.QualityOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

class MediaRepository(private val downloadDao: DownloadDao) {
    
    val allDownloads: Flow<List<DownloadItem>> = downloadDao.getAllDownloads()

    suspend fun insertDownload(item: DownloadItem) {
        downloadDao.insertDownload(item)
    }
    
    suspend fun updateDownload(item: DownloadItem) {
        downloadDao.updateDownload(item)
    }

    suspend fun deleteDownload(id: Int) {
        downloadDao.deleteDownloadById(id)
    }

    // Mocks the link analysis api call
    suspend fun analyzeUrl(url: String): MediaInfo {
        delay(1500) // Simulate network delay
        
        return MediaInfo(
            url = url,
            title = "Cyberpunk Neo-Tokyo Cinematic 4K",
            uploader = "Neon Dreams Studio",
            duration = "04:23",
            thumbnailUrl = "https://images.unsplash.com/photo-1605810230434-7631ac76ec81?q=80&w=1000",
            videoOptions = listOf(
                QualityOption("v1", "4K (2160p)", "450 MB", "MP4", false, "VIDEO"),
                QualityOption("v2", "1080p HD", "120 MB", "MP4", true, "VIDEO"),
                QualityOption("v3", "720p", "65 MB", "MP4", true, "VIDEO"),
                QualityOption("v4", "480p", "35 MB", "MP4", true, "VIDEO")
            ),
            audioOptions = listOf(
                QualityOption("a1", "320kbps", "12 MB", "MP3", false, "AUDIO"),
                QualityOption("a2", "128kbps", "5 MB", "M4A", false, "AUDIO")
            )
        )
    }
}
