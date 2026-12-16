# Tata Clipping

Portrait-first Android video editor with manual editing and Smart Clipping.

## Implemented in 0.3.0
- Dark portrait-first Compose interface
- Import a video from the Android picker
- Preview video with AndroidX Media3 ExoPlayer
- Read source duration
- Choose trim start and end points
- Timeline playhead that can be positioned within the selected range
- Split the selected range into logical segments
- Select a segment and export that segment as MP4 with Media3 Transformer
- Export status and error feedback

Export files are written to the app-specific Movies directory:
`Android/data/com.harmanibike.tataclip/files/Movies` (path may vary by device).

## Build
Open this repository in Android Studio, sync Gradle, and run the `:app` configuration.

## Next milestones
1. Timeline thumbnail strip and more precise frame seeking
2. Join multiple segments into one output video
3. Scene-change based Smart Clipping
4. Project save/load
5. Audio tracks, text/subtitles, effects and export presets

Smart Clipping is not yet implemented. The first version will detect scene changes locally; selecting semantically interesting moments is a later enhancement.

## Technical stack
- Kotlin and Jetpack Compose
- AndroidX Media3 ExoPlayer
- AndroidX Media3 Transformer
