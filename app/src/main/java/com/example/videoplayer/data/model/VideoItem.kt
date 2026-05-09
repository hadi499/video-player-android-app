package com.example.videoplayer.data.model

data class VideoItem(
    val id: Long,
    val title: String,
    val contentUri: String,
    val duration: Long,
    val folderName: String,
    val thumbnailUri: String? = null
)
