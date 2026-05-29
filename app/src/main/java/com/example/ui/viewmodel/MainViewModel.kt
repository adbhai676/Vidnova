package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.DownloadItem
import com.example.data.model.DownloadStatus
import com.example.data.model.MediaInfo
import com.example.data.model.QualityOption
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AnalyzeState {
    object Idle : AnalyzeState()
    object Loading : AnalyzeState()
    data class Success(val mediaInfo: MediaInfo) : AnalyzeState()
    data class Error(val message: String) : AnalyzeState()
}

class MainViewModel(private val repository: MediaRepository) : ViewModel() {

    private val _analyzeState = MutableStateFlow<AnalyzeState>(AnalyzeState.Idle)
    val analyzeState: StateFlow<AnalyzeState> = _analyzeState.asStateFlow()
    
    val allDownloads = repository.allDownloads.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun analyzeUrl(url: String) {
        if (url.isBlank()) {
            _analyzeState.value = AnalyzeState.Error("URL cannot be empty")
            return
        }
        viewModelScope.launch {
            _analyzeState.value = AnalyzeState.Loading
            try {
                val mediaInfo = repository.analyzeUrl(url)
                _analyzeState.value = AnalyzeState.Success(mediaInfo)
            } catch (e: Exception) {
                _analyzeState.value = AnalyzeState.Error(e.message ?: "Failed to analyze link")
            }
        }
    }
    
    fun resetAnalyzeState() {
        _analyzeState.value = AnalyzeState.Idle
    }

    fun startDownload(mediaInfo: MediaInfo, qualityOption: QualityOption) {
        viewModelScope.launch {
            val item = DownloadItem(
                url = mediaInfo.url,
                title = mediaInfo.title,
                thumbnailUrl = mediaInfo.thumbnailUrl,
                format = qualityOption.format,
                quality = qualityOption.quality,
                size = qualityOption.size,
                status = DownloadStatus.DOWNLOADING
            )
            repository.insertDownload(item)
            
            // Mocking download progress
            mockDownloadProgress()
        }
        resetAnalyzeState()
    }
    
    private fun mockDownloadProgress() {
        viewModelScope.launch {
            // Find latest downloading and simulate progress
            // Real app would use WorkManager and update database
            val items = allDownloads.value
            val downloadingItems = items.filter { it.status == DownloadStatus.DOWNLOADING }
            
            downloadingItems.forEach { item ->
                launch {
                    var progress = 0f
                    while (progress < 1f && allDownloads.value.find { it.id == item.id }?.status == DownloadStatus.DOWNLOADING) {
                        delay((800L..2000L).random())
                        progress += (0.05f + kotlin.random.Random.nextFloat() * 0.15f)
                        if (progress >= 1f) {
                            repository.updateDownload(item.copy(progress = 1f, status = DownloadStatus.COMPLETED))
                        } else {
                            repository.updateDownload(item.copy(progress = progress))
                        }
                    }
                }
            }
        }
    }
}

class MainViewModelFactory(private val repository: MediaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
