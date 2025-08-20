# ExoPlayer Video Feed with PiP and Snap-to-Play

This is a Kotlin Android project demonstrating a vertical video feed using **ExoPlayer** with the following features:

- Play a list of videos in a `RecyclerView`.
- Snap-to-play functionality: only the video fully in view plays.
- Picture-in-Picture (PiP) mode support.
- Efficient `ExoPlayer` instance management for multiple videos.

---

## Features

1. **Vertical Video Feed**  
   Videos are displayed in a vertical `RecyclerView`. Only one video plays at a time, determined by snapping to the center using `PagerSnapHelper`.

2. **Picture-in-Picture Mode**  
   When the user leaves the app, the currently playing video automatically enters PiP mode (Android O+).

3. **Efficient Video Playback**  
   - Each video has its own `ExoPlayer` instance.
   - Players are released when the activity is stopped/destroyed (unless in PiP mode).
   - Only the currently snapped video plays; all others are paused.

---

## Project Structure

### `MainActivity.kt`

- Initializes the `RecyclerView` with `VideoAdapter`.
- Handles snapping to play a single video using `PagerSnapHelper`.
- Enters PiP mode when the user leaves the app.
- Releases all players on stop/destroy if not in PiP mode.

### `VideoAdapter.kt`

- Holds a map of `ExoPlayer` instances (`playersMap`) keyed by video URL.
- Provides methods:
  - `playOnly(url: String)` — plays only the specified video.
  - `pauseAll()` — pauses all videos.
  - `releaseAllPlayers()` — releases all player instances.
- ViewHolder binds a video URL to `PlayerView` and handles play/pause operations.

---

## Dependencies

Add the following dependencies in your `build.gradle`:

```gradle
implementation 'androidx.recyclerview:recyclerview:1.3.1'
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.9.0'
implementation 'androidx.media3:media3-exoplayer:1.1.0'
implementation 'androidx.media3:media3-ui:1.1.0'


<androidx.recyclerview.widget.RecyclerView
    android:id="@+id/recyclerView"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />

<com.google.android.exoplayer2.ui.PlayerView
    android:id="@+id/playerView"
    android:layout_width="match_parent"
    android:layout_height="400dp"
    app:use_controller="false" />
