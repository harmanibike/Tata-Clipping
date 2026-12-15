# Tata Clipping

Portrait-first Android video editor with manual editing and Smart Clipping.

## Implemented in 0.2.0
- Dark portrait-first Compose interface
- Import a video from the Android picker
- Preview video with AndroidX Media3 ExoPlayer
- Read source duration
- Choose trim start and end points
- Export the selected range to MP4 with Media3 Transformer
- Export status and error feedback

Export files are written to the app-specific Movies directory:
`Android/data/com.harmanibike.tataclip/files/Movies` (path may vary by device).

## Build
Open this repository in Android Studio, sync Gradle, and run the `:app` configuration.

## Next milestones
1. Timeline thumbnails, playhead and split editing
2. Multi-clip assembly and project persistence
3. Scene-change based Smart Clipping
4. Audio tracks, text/subtitles, effects and export presets

Smart Clipping is not yet implemented. The first version will detect scene changes locally; selecting semantically interesting moments is a later enhancement.

## Technical stack
- Kotlin and Jetpack Compose
- AndroidX Media3 ExoPlayer
- AndroidX Media3 Transformer
