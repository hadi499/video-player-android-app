package com.example.videoplayer.data.model

data class VideoFolder(
    val name: String,
    val videoCount: Int,
    val firstVideoThumbnailPath: String? = null
)
