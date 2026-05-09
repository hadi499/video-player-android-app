package com.example.videoplayer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videoplayer.data.model.VideoFolder
import com.example.videoplayer.data.model.VideoItem
import com.example.videoplayer.data.repository.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiState(
    val folders: List<VideoFolder> = emptyList(),
    val videos: List<VideoItem> = emptyList(),
    val selectedFolder: String? = null,
    val isLoading: Boolean = false,
    val hasPermission: Boolean = false,
    val error: String? = null
)

class VideoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VideoRepository(application)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun onPermissionGranted() {
        _uiState.value = _uiState.value.copy(hasPermission = true)
        loadFolders()
    }

    fun loadFolders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val folders = repository.getVideoFolders()
                _uiState.value = _uiState.value.copy(folders = folders, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load folders"
                )
            }
        }
    }

    fun loadVideosInFolder(folderName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                selectedFolder = folderName,
                error = null
            )
            try {
                val videos = repository.getVideosInFolder(folderName)
                _uiState.value = _uiState.value.copy(videos = videos, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load videos"
                )
            }
        }
    }

    fun clearSelectedFolder() {
        _uiState.value = _uiState.value.copy(selectedFolder = null, videos = emptyList())
    }
}
