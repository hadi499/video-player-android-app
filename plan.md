# Project Plan: Android Video Player App (Kotlin)

## 1. Project Overview
**Objective:** Create a modern Android local video player application using Kotlin.
**Design Theme:** **Modern Blue** (Clean, minimalist aesthetic, deep/light blue accents, modern typography).
**Key Features:**
1. Folder View: Display folders on the device that contain video files.
2. Video List View: Display videos within a selected folder.
3. Video Player: Play the selected video with perfectly smooth video and audio synchronization.
   **Architecture:** MVVM (Model-View-ViewModel)
   **UI Framework:** Jetpack Compose (Material 3)
   **Media Engine:** AndroidX Media3 (ExoPlayer) - *Crucial for smooth playback.*

---

## 2. Tech Stack & Dependencies
AI Agent must add the following dependencies to `build.gradle.kts` (app level):
* **Language:** Kotlin
* **UI & Theming:** Jetpack Compose (Material 3)
* **Asynchronous:** Kotlin Coroutines & Flow
* **Media Player:** `androidx.media3:media3-exoplayer`, `androidx.media3:media3-ui`
* **Image Loading:** Coil (`io.coil-kt:coil-compose` and `io.coil-kt:coil-video`)
* **Permissions:** Accompanist Permissions (or standard Compose permission handling)

---

## 3. Execution Phases

### Phase 1: Project Setup & Permissions
**Goal:** Initialize the project and handle Android storage permissions gracefully.
* **Tasks:**
    1. Setup the basic Android project with Jetpack Compose.
    2. Declare permissions in `AndroidManifest.xml` (`READ_EXTERNAL_STORAGE` or `READ_MEDIA_VIDEO`).
    3. Create a permission request UI flow on the first launch before loading data.

### Phase 2: Theming (Modern Blue Setup)
**Goal:** Establish the "Modern Blue" aesthetic using Compose Material 3.
* **Tasks:**
    1. Update `Theme.kt` and `Color.kt`.
    2. Define a modern blue palette:
        * **Primary:** A vibrant modern blue (e.g., `#1976D2` or `#2196F3`).
        * **Secondary:** A soft complementary light blue or cyan.
        * **Background:** Clean white/off-white (for Light mode) and deep navy/dark gray-blue (for Dark mode).
        * **Surface/Cards:** Slightly elevated colors to make folders and video items pop.
    3. Apply rounded corners (medium/large shapes) to folder cards and video thumbnails for a modern look.

### Phase 3: Data Layer (Media Retrieval)
**Goal:** Fetch local videos efficiently without blocking the UI thread.
* **Tasks:**
    1. Create a `VideoRepository` utilizing `ContentResolver` to query `MediaStore.Video.Media.EXTERNAL_CONTENT_URI`.
    2. Create a data model `VideoFolder(name, videoCount, firstVideoThumbnailPath)`.
    3. Create a data model `VideoItem(id, title, path, duration)`.

### Phase 4: State Management (ViewModel)
**Goal:** Manage data states for the UI.
* **Tasks:**
    1. Create `VideoViewModel` with `StateFlow` to hold Folder List, Video List, Loading, and Error states.

### Phase 5: UI Implementation (Jetpack Compose)
**Goal:** Build the user interface with the Modern Blue theme.
* **Tasks:**
    1. **Screen 1 (FolderScreen):**
        * Display a `LazyVerticalGrid` of folders.
        * Style folders as modern cards with a subtle blue tint, rounded corners, and a folder icon.
    2. **Screen 2 (VideoListScreen):**
        * Triggered when a folder is tapped.
        * Display a `LazyColumn` of `VideoItem`.
        * Add a Modern Blue Top App Bar with a back button.
    3. **Navigation:** Setup Compose Navigation.

### Phase 6: The Video Player (ExoPlayer Integration)
**Goal:** Ensure 100% smooth video and audio playback.
* **Tasks:**
    1. **Screen 3 (PlayerScreen):**
        * Initialize `ExoPlayer` instance in the ViewModel or via `DisposableEffect`.
        * Use AndroidX Media3 `PlayerView` wrapped inside an `AndroidView`.
        * Customize the player controls to match the Modern Blue theme (e.g., blue progress bar and play/pause buttons).
    2. **Lifecycle Management:** Release ExoPlayer instance on `ON_DESTROY` or when leaving the screen.

---

## 4. Agent Directives & Constraints
* **Design Constraint:** Strictly adhere to the "Modern Blue" aesthetic. Avoid default purple Compose colors. Use smooth transitions and modern card elevations.
* **Performance:** DO NOT use the legacy `VideoView` widget. Strictly use **AndroidX Media3 ExoPlayer** for perfectly smooth A/V sync.
* **Threading:** DO NOT query the MediaStore on the Main Thread. Always use `Dispatchers.IO`.
* Keep the UI responsive and elegant. Show a blue circular loading indicator while fetching videos.

## 5. Definition of Done
1. App uses the custom Modern Blue Material 3 theme across all screens.
2. User sees a beautifully styled grid of video folders.
3. User taps a folder and navigates to a clean list of videos.
4. User taps a video and it plays immediately with smooth frame rates, crackle-free audio, and blue-themed player controls.