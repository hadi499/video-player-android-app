package com.example.videoplayer.data.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.videoplayer.data.model.VideoFolder
import com.example.videoplayer.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VideoRepository(private val context: Context) {

    suspend fun getVideoFolders(): List<VideoFolder> = withContext(Dispatchers.IO) {
        val folders = mutableMapOf<String, Pair<Int, String?>>()
        val contentResolver = context.contentResolver

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME
        )

        val sortOrder = "${MediaStore.Video.Media.BUCKET_DISPLAY_NAME} ASC"

        val cursor = contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )

        cursor?.use { c ->
            val idColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val folderColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

            while (c.moveToNext()) {
                val folderName = c.getString(folderColumn) ?: "Unknown"
                val id = c.getLong(idColumn)
                val thumbnailUri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id
                ).toString()

                val current = folders[folderName]
                if (current == null) {
                    folders[folderName] = Pair(1, thumbnailUri)
                } else {
                    folders[folderName] = Pair(current.first + 1, current.second)
                }
            }
        }

        folders.map { (name, pair) ->
            VideoFolder(
                name = name,
                videoCount = pair.first,
                firstVideoThumbnailPath = pair.second
            )
        }.sortedBy { it.name }
    }

    suspend fun getVideosInFolder(folderName: String): List<VideoItem> = withContext(Dispatchers.IO) {
        val videos = mutableListOf<VideoItem>()
        val contentResolver = context.contentResolver

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME
        )

        val selection = "${MediaStore.Video.Media.BUCKET_DISPLAY_NAME} = ?"
        val selectionArgs = arrayOf(folderName)
        val sortOrder = "${MediaStore.Video.Media.DISPLAY_NAME} ASC"

        val cursor = contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )

        cursor?.use { c ->
            val idColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val durationColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val folderColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

            while (c.moveToNext()) {
                val id = c.getLong(idColumn)
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id
                ).toString()
                videos.add(
                    VideoItem(
                        id = id,
                        title = c.getString(nameColumn) ?: "Unknown",
                        contentUri = contentUri,
                        duration = c.getLong(durationColumn),
                        folderName = c.getString(folderColumn) ?: "",
                        thumbnailUri = contentUri
                    )
                )
            }
        }

        videos
    }
}
