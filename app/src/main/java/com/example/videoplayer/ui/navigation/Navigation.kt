package com.example.videoplayer.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.videoplayer.ui.screen.FolderScreen
import com.example.videoplayer.ui.screen.PlayerScreen
import com.example.videoplayer.ui.screen.VideoListScreen
import com.example.videoplayer.ui.viewmodel.VideoViewModel
import java.net.URLDecoder
import java.net.URLEncoder

sealed class Screen(val route: String) {
    object FolderList : Screen("folder_list")
    object VideoList : Screen("video_list/{folderName}") {
        fun createRoute(folderName: String): String {
            val encoded = URLEncoder.encode(folderName, "UTF-8")
            return "video_list/$encoded"
        }
    }
    object Player : Screen("player/{videoId}") {
        fun createRoute(videoId: Long): String = "player/$videoId"
    }
}

@Composable
fun VideoPlayerNavigation() {
    val navController = rememberNavController()
    val viewModel: VideoViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onPermissionGranted()
        }
    }

    val requestPermission: () -> Unit = {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_VIDEO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        permissionLauncher.launch(permission)
    }

    LaunchedEffect(Unit) {
        val hasPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
        if (hasPermission) {
            viewModel.onPermissionGranted()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.FolderList.route
    ) {
        composable(Screen.FolderList.route) {
            FolderScreen(
                folders = uiState.folders,
                isLoading = uiState.isLoading,
                hasPermission = uiState.hasPermission,
                onFolderClick = { folderName ->
                    viewModel.loadVideosInFolder(folderName)
                    navController.navigate(Screen.VideoList.createRoute(folderName))
                },
                onRequestPermission = requestPermission
            )
        }

        composable(
            route = Screen.VideoList.route,
            arguments = listOf(
                navArgument("folderName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val folderName = URLDecoder.decode(
                backStackEntry.arguments?.getString("folderName") ?: "",
                "UTF-8"
            )
            VideoListScreen(
                folderName = folderName,
                videos = uiState.videos,
                isLoading = uiState.isLoading,
                onBackClick = {
                    viewModel.clearSelectedFolder()
                    navController.popBackStack()
                },
                onVideoClick = { video ->
                    navController.navigate(Screen.Player.createRoute(video.id))
                }
            )
        }

        composable(
            route = Screen.Player.route,
            arguments = listOf(
                navArgument("videoId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getLong("videoId") ?: return@composable
            val video = uiState.videos.find { it.id == videoId } ?: return@composable
            PlayerScreen(
                video = video,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
